/**
 * BioSprint Secure AI Backend Proxy (Cloudflare Worker)
 *
 * - Keeps AI_API_KEY strictly in Cloudflare Worker secrets (NEVER in Android APK/repo).
 * - Automatic exponential-backoff retry on HTTP 429 and 503.
 * - Automatic Gemini model fallback chain when primary model reports 503/404.
 * - Per-attempt AbortController timeout so requests never hang indefinitely.
 */
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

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
    };

    if (request.method === "OPTIONS") {
      return new Response(null, { status: 204, headers: corsHeaders });
    }

    const url = new URL(request.url);
    const provider = (env.AI_PROVIDER || "gemini").toLowerCase();
    const defaultModel = provider === "openai" ? "gpt-4o-mini" : "gemini-2.0-flash";
    const configuredModel = env.AI_MODEL || defaultModel;

    if (url.pathname === "/health" && request.method === "GET") {
      return new Response(
        JSON.stringify({
          ok: true,
          provider,
          model: configuredModel,
          hasKey: Boolean(env.AI_API_KEY),
        }),
        { status: 200, headers: { ...corsHeaders, "Content-Type": "application/json" } }
      );
    }

    if (url.pathname !== "/api/tutor" || request.method !== "POST") {
      return new Response(JSON.stringify({ error: "Not found" }), {
        status: 404,
        headers: { ...corsHeaders, "Content-Type": "application/json" },
      });
    }

    try {
      const body = await request.json();
      const query = String(body.query || "").trim();
      if (!query || query.length > 1500) {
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

      const subject = String(body.subject || "ALL");
      const board = String(body.board || "CBSE (NCERT)");
      const language = String(body.language || "English");
      const mode = String(body.responseMode || "SIMPLE");
      const context = String(body.retrievedContext || "").slice(0, 3000);
      const history = Array.isArray(body.history) ? body.history.slice(-6) : [];

      const systemPrompt = [
        `You are BioSprint AI Science Tutor for Class 10 (${board}) students.`,
        `Respond strictly in ${language === "Hindi" ? "clear academic Hindi (Devanagari), preserving chemical formulas, symbols, and SI units" : "simple, student-friendly English"}.`,
        `Selected subject filter: ${subject}. Response style: ${mode}.`,
        `For numericals: always show Given, Required, Formula, Substitution, Calculation, and Final Answer with SI units.`,
        `Never invent historical PYQ exam years, fake citations, or unverified facts.`,
        context ? `\nVerified BioSprint NCERT Reference Notes:\n${context}` : "",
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
              JSON.stringify({ answer, model: configuredModel, source: "BioSprint Live AI (OPENAI)" }),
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

      // Gemini provider with fallback model chain & exponential backoff on 429/503
      const candidateModels = [...new Set([configuredModel, "gemini-2.0-flash", "gemini-2.5-flash", "gemini-1.5-flash"])];
      const contents = [
        ...history.map((h) => ({
          role: h.role === "assistant" ? "model" : "user",
          parts: [{ text: String(h.content || "") }],
        })),
        { role: "user", parts: [{ text: query }] },
      ];

      let lastErr = "Gemini request failed";
      let lastStatus = 503;

      for (const model of candidateModels) {
        for (let attempt = 0; attempt < 2; attempt++) {
          try {
            const res = await fetchWithTimeout(
              `https://generativelanguage.googleapis.com/v1beta/models/${model}:generateContent?key=${encodeURIComponent(apiKey)}`,
              {
                method: "POST",
                headers: { "Content-Type": "application/json" },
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
                break;
              }
              return new Response(
                JSON.stringify({ answer, model, source: `BioSprint Live AI (GEMINI)` }),
                { status: 200, headers: { ...corsHeaders, "Content-Type": "application/json" } }
              );
            }
            lastErr = data.error?.message || `Gemini HTTP ${res.status} (${model})`;
            if ((res.status === 429 || res.status === 503) && attempt === 0) {
              await sleep(1000 * (attempt + 1));
              continue;
            }
            // Try next fallback model on 404/429/503
            if (res.status === 404 || res.status === 429 || res.status === 503) break;
            // Non-retryable error (e.g. 400/401/403)
            return new Response(
              JSON.stringify({ error: lastErr, status: res.status, retryable: false }),
              { status: res.status, headers: { ...corsHeaders, "Content-Type": "application/json" } }
            );
          } catch (fetchErr) {
            lastStatus = 504;
            lastErr = `${model} timeout/network error`;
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
