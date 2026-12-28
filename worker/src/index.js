export default {
  async fetch(request, env) {
    const origin = request.headers.get("Origin") || "";
    const allowed = env.ALLOWED_ORIGIN || "";
    const cors = {
      "Access-Control-Allow-Origin": allowed && origin === allowed ? origin : "null",
      "Access-Control-Allow-Methods": "POST, OPTIONS",
      "Access-Control-Allow-Headers": "Content-Type",
      "Vary": "Origin"
    };

    if (request.method === "OPTIONS") {
      return new Response(null, { status: 204, headers: cors });
    }
    if (request.method !== "POST" || new URL(request.url).pathname !== "/identify") {
      return Response.json({ error: "Not found" }, { status: 404, headers: cors });
    }
    if (!allowed || origin !== allowed) {
      return Response.json({ error: "Origin not allowed" }, { status: 403, headers: cors });
    }
    if (!env.ACR_HOST || !env.ACR_ACCESS_KEY || !env.ACR_ACCESS_SECRET) {
      return Response.json({ error: "Recognition service is not configured yet." }, { status: 503, headers: cors });
    }

    const declaredLength = Number(request.headers.get("Content-Length") || 0);
    if (declaredLength > 5 * 1024 * 1024) {
      return Response.json({ error: "Audio sample is too large." }, { status: 413, headers: cors });
    }

    try {
      const incoming = await request.formData();
      const audio = incoming.get("audio");
      if (!(audio instanceof File) || audio.size === 0 || audio.size > 5 * 1024 * 1024) {
        return Response.json({ error: "A valid audio sample under 5 MB is required." }, { status: 400, headers: cors });
      }

      const timestamp = String(Math.floor(Date.now() / 1000));
      const dataType = "audio";
      const signatureVersion = "1";
      const stringToSign = ["POST", "/v1/identify", env.ACR_ACCESS_KEY, dataType, signatureVersion, timestamp].join("\n");
      const key = await crypto.subtle.importKey(
        "raw", new TextEncoder().encode(env.ACR_ACCESS_SECRET),
        { name: "HMAC", hash: "SHA-1" }, false, ["sign"]
      );
      const digest = await crypto.subtle.sign("HMAC", key, new TextEncoder().encode(stringToSign));
      const signature = btoa(String.fromCharCode(...new Uint8Array(digest)));

      const payload = new FormData();
      payload.append("sample", audio, audio.name || "ambient-audio.webm");
      payload.append("sample_bytes", String(audio.size));
      payload.append("access_key", env.ACR_ACCESS_KEY);
      payload.append("timestamp", timestamp);
      payload.append("signature", signature);
      payload.append("data_type", dataType);
      payload.append("signature_version", signatureVersion);

      const host = new URL(env.ACR_HOST.includes("://") ? env.ACR_HOST : `https://${env.ACR_HOST}`).host;
      const upstream = await fetch(`https://${host}/v1/identify`, {
        method: "POST",
        body: payload,
        signal: AbortSignal.timeout(12000)
      });
      if (!upstream.ok) {
        return Response.json({ error: "Recognition provider request failed." }, { status: 502, headers: cors });
      }

      const result = await upstream.json();
      const music = result?.metadata?.music?.[0];
      if (result?.status?.code !== 0 || !music) {
        return Response.json({ match: false, message: "No confident song match found." }, { status: 404, headers: cors });
      }

      return Response.json({
        match: true,
        title: music.title || "Unknown title",
        artist: (music.artists || []).map(item => item.name).filter(Boolean).join(", ") || "Unknown artist",
        album: music.album?.name || null,
        releaseDate: music.release_date || null,
        isrc: music.external_ids?.isrc?.[0] || null
      }, { headers: { ...cors, "Cache-Control": "no-store" } });
    } catch {
      return Response.json({ error: "Could not process the audio sample. Please try again." }, { status: 500, headers: cors });
    }
  }
};
