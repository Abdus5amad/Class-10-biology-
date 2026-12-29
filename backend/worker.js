/**
 * BioSprint Secure AI Backend Proxy (Cloudflare Worker)
 *
 * Keeps your OpenAI or Gemini API key strictly on the server — NEVER inside the APK.
 * Deploy in 2 minutes:
 *   1. npx wrangler deploy backend/worker.js --name biosprint-ai
 *   2. npx wrangler secret put AI_API_KEY
 *   3. Optionally set env var AI_PROVIDER = "openai" | "gemini" (default: "gemini")
 *      and AI_MODEL = "gemini-2.0-flash" | "gpt-4o-mini"
 *   4. Add your worker URL (e.g. https://biosprint-ai.<subdomain>.workers.dev)
 *      to GitHub Actions Repository Variable: AI_BACKEND_URL
 */
export default {
  async fetch(request, env) {
    const corsHeaders = {
      "Access-Control-Allow-Origin": "*",
      "Access-Control-Allow-Methods": "POST, OPTIONS",
      "Access-Control-Allow-Headers": "Content-Type",
    };

    if (request.method === "OPTIONS") {
      return new Response(null, { status: 204, headers: corsHeaders });
    }

    const url = new URL(request.url);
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

      const subject = String(body.subject || "ALL");
      const board = String(body.board || "CBSE (NCERT)");
      const language = String(body.language || "English");
      const mode = String(body.responseMode || "SIMPLE");
      const context = String(body.retrievedContext || "").slice(0, 3500);
      const history = Array.isArray(body.history) ? body.history.slice(-6) : [];

      const systemPrompt = [
        `You are BioSprint AI Science Tutor for Class 10 (${board}) students.`,
        `Respond strictly in ${language === "Hindi" ? "clear academic Hindi (Devanagari), preserving chemical formulas, symbols, and SI units" : "simple, student-friendly English"}.`,
        `Selected subject filter: ${subject}. Response style: ${mode}.`,
        `For numericals: always show Given, Required, Formula, Substitution, Calculation, and Final Answer with SI units.`,
        `Never invent historical PYQ exam years, fake citations, or unverified facts.`,
        context ? `\nVerified BioSprint NCERT Reference Notes:\n${context}` : "",
      ].join("\n");

      const provider = (env.AI_PROVIDER || "gemini").toLowerCase();
      const apiKey = env.AI_API_KEY;
      if (!apiKey) {
        return new Response(JSON.stringify({ error: "Server AI_API_KEY secret not set" }), {
          status: 500,
          headers: { ...corsHeaders, "Content-Type": "application/json" },
        });
      }

      let answer = "";
      let model = "";

      if (provider === "openai") {
        model = env.AI_MODEL || "gpt-4o-mini";
        const messages = [
          { role: "system", content: systemPrompt },
          ...history.map((h) => ({ role: h.role === "assistant" ? "assistant" : "user", content: String(h.content || "") })),
          { role: "user", content: query },
        ];
        const res = await fetch("https://api.openai.com/v1/chat/completions", {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${apiKey}`,
          },
          body: JSON.stringify({ model, messages, temperature: 0.4, max_tokens: 900 }),
        });
        const data = await res.json();
        if (!res.ok) throw new Error(data.error?.message || `OpenAI HTTP ${res.status}`);
        answer = data.choices?.[0]?.message?.content?.trim() || "";
      } else {
        model = env.AI_MODEL || "gemini-2.0-flash";
        const contents = [
          ...history.map((h) => ({
            role: h.role === "assistant" ? "model" : "user",
            parts: [{ text: String(h.content || "") }],
          })),
          { role: "user", parts: [{ text: query }] },
        ];
        const res = await fetch(
          `https://generativelanguage.googleapis.com/v1beta/models/${model}:generateContent?key=${encodeURIComponent(apiKey)}`,
          {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({
              systemInstruction: { parts: [{ text: systemPrompt }] },
              contents,
              generationConfig: { temperature: 0.4, maxOutputTokens: 900 },
            }),
          }
        );
        const data = await res.json();
        if (!res.ok) throw new Error(data.error?.message || `Gemini HTTP ${res.status}`);
        answer = data.candidates?.[0]?.content?.parts?.[0]?.text?.trim() || "";
      }

      return new Response(
        JSON.stringify({
          answer,
          model,
          source: `BioSprint Live AI (${provider.toUpperCase()}, grounded in NCERT)`,
        }),
        { status: 200, headers: { ...corsHeaders, "Content-Type": "application/json" } }
      );
    } catch (err) {
      return new Response(JSON.stringify({ error: String(err.message || err) }), {
        status: 500,
        headers: { ...corsHeaders, "Content-Type": "application/json" },
      });
    }
  },
};
