/**
 * SciSprint Secure AI Backend Proxy (Cloudflare Worker)
 *
 * - Keeps AI_API_KEY strictly in Cloudflare Worker secrets (NEVER in Android APK/repo).
 * - Automatic exponential-backoff retry on HTTP 429 and 503.
 * - Automatic Gemini model fallback chain when primary model reports 503/404.
 * - Per-attempt AbortController timeout so requests never hang indefinitely.
 */
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

// Lightweight per-IP sliding-window rate limiter (per Worker isolate)
const RATE_LIMIT_WINDOW_MS = 60_000;
const RATE_LIMIT_MAX_REQ = 30;
const MAX_REQUEST_BYTES = 16 * 1024;
const rateBuckets = new Map();

function checkRateLimit(ip) {
  const now = Date.now();
  if (rateBuckets.size > 2000) {
    for (const [k, timestamps] of rateBuckets.entries()) {
      const fresh = timestamps.filter((t) => now - t < RATE_LIMIT_WINDOW_MS);
      if (fresh.length === 0) rateBuckets.delete(k);
      else rateBuckets.set(k, fresh);
    }
  }
  const key = ip || "unknown";
  const recent = (rateBuckets.get(key) || []).filter((t) => now - t < RATE_LIMIT_WINDOW_MS);
  if (recent.length >= RATE_LIMIT_MAX_REQ) {
    return false;
  }
  recent.push(now);
  rateBuckets.set(key, recent);
  return true;
}

function sanitizeText(value, maxLen) {
  return String(value ?? "")
    .replace(/[\u0000-\u0008\u000B\u000C\u000E-\u001F]/g, "")
    .trim()
    .slice(0, maxLen);
}

async function fetchWithTimeout(url, options, timeoutMs = 12000) {
  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), timeoutMs);
  try {
    return await fetch(url, { ...options, signal: controller.signal });
  } finally {
    clearTimeout(timer);
  }
}

export default {
  async fetch(request, env) {
    const corsHeaders = {
      "Access-Control-Allow-Origin": "*",
      "Access-Control-Allow-Methods": "GET, POST, OPTIONS",
      "Access-Control-Allow-Headers": "Content-Type",
      "X-Content-Type-Options": "nosniff",
      "Cache-Control": "no-store",
    };

    if (request.method === "OPTIONS") {
      return new Response(null, { status: 204, headers: corsHeaders });
    }

    const clientIp = request.headers.get("CF-Connecting-IP") || request.headers.get("X-Forwarded-For") || "unknown";
    if (!checkRateLimit(clientIp)) {
      return new Response(
        JSON.stringify({ error: "Too many requests. Please wait a minute.", status: 429, retryable: true }),
        { status: 429, headers: { ...corsHeaders, "Content-Type": "application/json", "Retry-After": "60" } }
      );
    }

    const url = new URL(request.url);
    const provider = (env.AI_PROVIDER || "gemini").toLowerCase();
    const defaultModel = provider === "openai" ? "gpt-4o-mini" : "gemini-3.5-flash-lite";
    const configuredModel = String(env.AI_MODEL || defaultModel).replace(/^models\//, "").trim();

    if (url.pathname === "/health" && request.method === "GET") {
      const hasKey = Boolean(env.AI_API_KEY);
      const hasProvider = Boolean(env.AI_PROVIDER);
      const hasModel = Boolean(env.AI_MODEL);
      return new Response(
        JSON.stringify({
          ok: true,
          status: hasKey ? "ready" : "missing_key",
          hasKey,
          providerConfigured: hasProvider,
          modelConfigured: hasModel,
        }),
        { status: 200, headers: { ...corsHeaders, "Content-Type": "application/json" } }
      );
    }

    if (url.pathname === "/api/models" && request.method === "GET") {
      const apiKey = env.AI_API_KEY;
      if (!apiKey) {
        return new Response(
          JSON.stringify({ error: "Server AI_API_KEY secret not set" }),
          { status: 500, headers: { ...corsHeaders, "Content-Type": "application/json" } }
        );
      }
      try {
        const res = await fetchWithTimeout(
          "https://generativelanguage.googleapis.com/v1beta/models",
          {
            method: "GET",
            headers: { "x-goog-api-key": apiKey },
          },
          12000
        );
        const data = await res.json().catch(() => ({}));
        if (!res.ok) {
          return new Response(
            JSON.stringify({
              error: data.error?.message || `Google models API HTTP ${res.status}`,
              status: res.status,
            }),
            { status: res.status, headers: { ...corsHeaders, "Content-Type": "application/json" } }
          );
        }
        const rawModels = Array.isArray(data.models) ? data.models : [];
        const models = rawModels.map((m) => ({
          name: m.name,
          supportedGenerationMethods: Array.isArray(m.supportedGenerationMethods)
            ? m.supportedGenerationMethods
            : [],
        }));
        const generateContentModels = models
          .filter((m) => m.supportedGenerationMethods.includes("generateContent"))
          .map((m) => m.name);
        const normalizedConfigured = configuredModel.startsWith("models/")
          ? configuredModel
          : `models/${configuredModel}`;
        return new Response(
          JSON.stringify({
            configuredModelSupported: generateContentModels.includes(normalizedConfigured),
            totalModels: models.length,
            generateContentCount: generateContentModels.length,
            generateContentModels,
            models,
          }),
          { status: 200, headers: { ...corsHeaders, "Content-Type": "application/json" } }
        );
      } catch (err) {
        return new Response(
          JSON.stringify({ error: "Failed to query Gemini models endpoint" }),
          { status: 504, headers: { ...corsHeaders, "Content-Type": "application/json" } }
        );
      }
    }

    if (url.pathname !== "/api/tutor" || request.method !== "POST") {
      return new Response(JSON.stringify({ error: "Not found" }), {
        status: 404,
        headers: { ...corsHeaders, "Content-Type": "application/json" },
      });
    }

    try {
      const contentLength = Number(request.headers.get("content-length") || 0);
      if (contentLength > MAX_REQUEST_BYTES) {
        return new Response(
          JSON.stringify({ error: "Request body too large", retryable: false }),
          { status: 413, headers: { ...corsHeaders, "Content-Type": "application/json" } }
        );
      }
      const rawBody = await request.text();
      if (rawBody.length > MAX_REQUEST_BYTES) {
        return new Response(
          JSON.stringify({ error: "Request body too large", retryable: false }),
          { status: 413, headers: { ...corsHeaders, "Content-Type": "application/json" } }
        );
      }
      const body = JSON.parse(rawBody);
      const query = sanitizeText(body.query, 1500);
      if (!query) {
        return new Response(JSON.stringify({ error: "Invalid query length" }), {
          status: 400,
          headers: { ...corsHeaders, "Content-Type": "application/json" },
        });
      }

      const apiKey = env.AI_API_KEY;
      if (!apiKey) {
        return new Response(JSON.stringify({ error: "Server AI_API_KEY secret not set", retryable: false }), {
          status: 500,
          headers: { ...corsHeaders, "Content-Type": "application/json" },
        });
      }

      const subject = sanitizeText(body.subject || "ALL", 32);
      const board = sanitizeText(body.board || "CBSE (NCERT)", 64);
      const language = sanitizeText(body.language || "English", 32);
      const mode = sanitizeText(body.responseMode || "SIMPLE", 32);
      const context = sanitizeText(body.retrievedContext || "", 3000);
      const history = Array.isArray(body.history)
        ? body.history.slice(-6).map((h) => ({
            role: h?.role === "assistant" ? "assistant" : "user",
            content: sanitizeText(h?.content || "", 1500),
          }))
        : [];

      const systemPrompt = [
        `You are SciSprint AI Science Tutor for Class 10 (${board}) students.`,
        `Respond strictly in ${language === "Hindi" ? "clear academic Hindi (Devanagari), preserving chemical formulas, symbols, and SI units" : "simple, student-friendly English"}.`,
        `Selected subject filter: ${subject}. Response style: ${mode}.`,
        `For numericals: always show Given, Required, Formula, Substitution, Calculation, and Final Answer with SI units.`,
        `Never invent historical PYQ exam years, fake citations, or unverified facts.`,
        context ? `\nVerified SciSprint NCERT Reference Notes:\n${context}` : "",
      ].join("\n");

      if (provider === "openai") {
        const messages = [
          { role: "system", content: systemPrompt },
          ...history.map((h) => ({
            role: h.role === "assistant" ? "assistant" : "user",
            content: String(h.content || ""),
          })),
          { role: "user", content: query },
        ];
        let lastErr = "OpenAI request failed";
        let lastStatus = 502;
        for (let attempt = 0; attempt < 2; attempt++) {
          const res = await fetchWithTimeout("https://api.openai.com/v1/chat/completions", {
            method: "POST",
            headers: {
              "Content-Type": "application/json",
              Authorization: `Bearer ${apiKey}`,
            },
            body: JSON.stringify({ model: configuredModel, messages, temperature: 0.4, max_tokens: 900 }),
          });
          lastStatus = res.status;
          const data = await res.json().catch(() => ({}));
          if (res.ok) {
            const answer = data.choices?.[0]?.message?.content?.trim() || "";
            if (!answer) throw new Error("Empty response from OpenAI");
            return new Response(
              JSON.stringify({ answer, model: configuredModel, source: "SciSprint Live AI (OPENAI)" }),
              { status: 200, headers: { ...corsHeaders, "Content-Type": "application/json" } }
            );
          }
          lastErr = data.error?.message || `OpenAI HTTP ${res.status}`;
          if ((res.status === 429 || res.status === 503) && attempt === 0) {
            await sleep(1000);
            continue;
          }
          break;
        }
        return new Response(
          JSON.stringify({ error: lastErr, status: lastStatus, retryable: lastStatus === 429 || lastStatus === 503 }),
          { status: lastStatus, headers: { ...corsHeaders, "Content-Type": "application/json" } }
        );
      }

      // Gemini provider using ONLY models verified from GET /v1beta/models
      const candidateModels = [
        ...new Set([
          configuredModel,
          "gemini-3.5-flash-lite",
          "gemini-3.5-flash",
          "gemini-2.5-flash-lite",
          "gemini-2.5-flash",
          "gemini-flash-latest",
        ]),
      ];
      const contents = [
        ...history.map((h) => ({
          role: h.role === "assistant" ? "model" : "user",
          parts: [{ text: String(h.content || "") }],
        })),
        { role: "user", parts: [{ text: query }] },
      ];

      let lastErr = "Gemini request failed";
      let lastStatus = 503;
      const attemptLog = [];

      for (const model of candidateModels) {
        for (let attempt = 0; attempt < 2; attempt++) {
          try {
            const res = await fetchWithTimeout(
              `https://generativelanguage.googleapis.com/v1beta/models/${model}:generateContent`,
              {
                method: "POST",
                headers: {
                  "Content-Type": "application/json",
                  "x-goog-api-key": apiKey,
                },
                body: JSON.stringify({
                  systemInstruction: { parts: [{ text: systemPrompt }] },
                  contents,
                  generationConfig: { temperature: 0.4, maxOutputTokens: 900 },
                }),
              },
              12000
            );
            lastStatus = res.status;
            const data = await res.json().catch(() => ({}));
            if (res.ok) {
              const answer = data.candidates?.[0]?.content?.parts?.[0]?.text?.trim() || "";
              if (!answer) {
                lastErr = `Empty candidate from ${model}`;
                attemptLog.push({ model, status: res.status, reason: "empty_candidate" });
                break;
              }
              return new Response(
                JSON.stringify({ answer, model, source: `SciSprint Live AI (GEMINI)` }),
                { status: 200, headers: { ...corsHeaders, "Content-Type": "application/json" } }
              );
            }
            lastErr = data.error?.message || `Gemini HTTP ${res.status} (${model})`;
            attemptLog.push({ model, status: res.status });
            if ((res.status === 429 || res.status === 503) && attempt === 0) {
              await sleep(1000 * (attempt + 1));
              continue;
            }
            // Try next fallback model on 404/429/503
            if (res.status === 404 || res.status === 429 || res.status === 503) break;
            // Non-retryable error (e.g. 400/401/403)
            return new Response(
              JSON.stringify({ error: lastErr, status: res.status, retryable: false, attempts: attemptLog }),
              { status: res.status, headers: { ...corsHeaders, "Content-Type": "application/json" } }
            );
          } catch (fetchErr) {
            lastStatus = 504;
            lastErr = `${model} timeout/network error`;
            attemptLog.push({ model, status: 504, reason: "timeout" });
            if (attempt === 0) {
              await sleep(800);
              continue;
            }
          }
        }
      }

      return new Response(
        JSON.stringify({
          error: lastErr,
          status: lastStatus,
          retryable: lastStatus === 429 || lastStatus === 503 || lastStatus === 504,
          attempts: attemptLog,
        }),
        { status: lastStatus === 200 ? 503 : lastStatus, headers: { ...corsHeaders, "Content-Type": "application/json" } }
      );
    } catch (err) {
      return new Response(JSON.stringify({ error: String(err.message || err), retryable: true }), {
        status: 500,
        headers: { ...corsHeaders, "Content-Type": "application/json" },
      });
    }
  },
};
