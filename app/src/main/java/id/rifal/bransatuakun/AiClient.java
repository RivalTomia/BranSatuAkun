package id.rifal.bransatuakun;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Klien API gratis: Groq, OpenRouter, Gemini.
 * Mode Hanya gratis menolak model berbayar dan berhenti saat kuota habis.
 * Token diambil persis dari field usage provider bila tersedia.
 */
public final class AiClient {
    public static final class Result {
        public String text = "";
        public long tokIn = 0;
        public long tokOut = 0;
        public boolean usageExact = false;
        /** Model pilihan/cadangan yang benar-benar berhasil dipanggil. */
        public String modelUsed = "";
        /** Model aktual dari respons provider (mis. router OpenRouter). */
        public String actualModel = "";
        /** Provider yang benar-benar menjawab (mode gabungan). */
        public String providerUsed = "";
    }

    /** Lampiran nyata untuk provider multimodal (Gemini/OpenRouter vision). */
    public static final class MediaPart {
        public final String mime;
        public final String base64;
        public final String label;
        public MediaPart(String mime, String base64, String label) {
            this.mime = mime; this.base64 = base64; this.label = label;
        }
    }

    /** Respons kosong: coba model/provider cadangan, jangan langsung gagal. */
    public static final class EmptyException extends Exception {
        EmptyException(String message) { super(message); }
    }

    public static final class HttpException extends Exception {
        public final int code;
        HttpException(int code, String message) {
            super(message);
            this.code = code;
        }
    }

    public static boolean isFreeModel(String provider, String model) {
        return Logic.isFreeModel(provider, model);
    }

    public static Result call(String provider, String model, String apiKey,
                              String system, String prompt, boolean freeOnly) throws Exception {
        return call(provider, model, apiKey, system, prompt, freeOnly,
                null, 450);
    }

    public static Result call(String provider, String model, String apiKey,
                              String system, String prompt, boolean freeOnly,
                              java.util.List<MediaPart> media,
                              int maxTokens) throws Exception {
        String prov = Logic.normalizeProvider(provider);
        if (prov.equals("manual"))
            throw new Exception("Provider manual tidak bisa membalas otomatis.");
        if (apiKey == null || apiKey.trim().isEmpty())
            throw new Exception("API key " + prov + " belum diisi. Buat key gratis sendiri lalu masukkan langsung di HP ini.");
        String migrated = Logic.migrateModel(prov, model);
        if (freeOnly && !isFreeModel(prov, migrated))
            throw new Exception("Mode Hanya gratis menolak model \"" + migrated + "\". Pakai model gratis provider itu.");
        String[] candidates = Logic.fallbackModels(prov, migrated);
        HttpException last404 = null;
        for (String candidate : candidates) {
            if (freeOnly && !isFreeModel(prov, candidate)) continue;
            try {
                Result r;
                switch (prov) {
                    case "groq":
                        r = openAiLike("https://api.groq.com/openai/v1/chat/completions",
                                candidate, apiKey, system, prompt, false,
                                null, maxTokens);
                        break;
                    case "openrouter":
                        r = openAiLike("https://openrouter.ai/api/v1/chat/completions",
                                candidate, apiKey, system, prompt, false,
                                media, maxTokens);
                        break;
                    case "gemini":
                        r = gemini(candidate, apiKey, system, prompt, media, maxTokens);
                        break;
                    default:
                        throw new Exception("Provider tidak dikenal: " + provider);
                }
                r.modelUsed = candidate;
                r.providerUsed = prov;
                if (r.actualModel.isEmpty()) r.actualModel = candidate;
                return r;
            } catch (EmptyException e) {
                // Respons kosong (mis. reasoning menghabiskan output):
                // coba model cadangan provider yang sama.
                last404 = new HttpException(404, e.getMessage());
            } catch (HttpException e) {
                if (!Logic.shouldTryNextModel(e.code)) throw e;
                last404 = e;
                // HTTP 404: model bisa pensiun/dihapus. Coba cadangan
                // provider yang sama sebelum menampilkan error ke grup.
            }
        }
        if (last404 != null)
            throw new HttpException(404, "Model/endpoint tidak ditemukan (HTTP 404). "
                    + "Sudah mencoba model cadangan " + prov + ": "
                    + String.join(", ", candidates) + ". Ketuk Perbaiki Model.");
        throw new Exception("Tidak ada model gratis yang bisa dicoba untuk " + prov + ".");
    }

    private static Result openAiLike(String endpoint, String model, String apiKey,
                                     String system, String prompt, boolean googleKeyHeader,
                                     java.util.List<MediaPart> media,
                                     int maxTokens) throws Exception {
        JSONObject body = new JSONObject();
        body.put("model", model);
        JSONArray msgs = new JSONArray();
        msgs.put(new JSONObject().put("role", "system").put("content", system));
        boolean vision = media != null && !media.isEmpty()
                && endpoint.contains("openrouter");
        if (vision) {
            JSONArray content = new JSONArray();
            content.put(new JSONObject().put("type", "text")
                    .put("text", prompt));
            for (MediaPart part : media) {
                if (part.mime != null && part.mime.startsWith("image/")) {
                    content.put(new JSONObject().put("type", "image_url")
                            .put("image_url", new JSONObject().put("url",
                                    "data:" + part.mime + ";base64,"
                                            + part.base64)));
                }
            }
            msgs.put(new JSONObject().put("role", "user")
                    .put("content", content));
        } else {
            msgs.put(new JSONObject().put("role", "user")
                    .put("content", prompt));
        }
        body.put("messages", msgs);
        body.put("max_tokens", Math.max(64, maxTokens));
        JSONObject resp = post(endpoint, body, apiKey, googleKeyHeader);
        Result r = new Result();
        JSONArray choices = resp.optJSONArray("choices");
        if (choices != null && choices.length() > 0) {
            JSONObject msg = choices.getJSONObject(0).optJSONObject("message");
            if (msg != null) {
                Object content = msg.opt("content");
                if (content instanceof JSONArray) {
                    JSONArray parts = (JSONArray) content;
                    StringBuilder text = new StringBuilder();
                    for (int i = 0; i < parts.length(); i++) {
                        JSONObject part = parts.optJSONObject(i);
                        if (part != null) text.append(part.optString("text", ""));
                    }
                    r.text = text.toString();
                } else if (content != null) {
                    r.text = String.valueOf(content);
                }
            }
        }
        r.actualModel = resp.optString("model", model);
        JSONObject usage = resp.optJSONObject("usage");
        if (usage != null) {
            r.tokIn = usage.optLong("prompt_tokens", 0);
            r.tokOut = usage.optLong("completion_tokens", 0);
            r.usageExact = true;
        }
        if (r.text.trim().isEmpty()) throw new EmptyException("Respons provider kosong/tidak dikenal.");
        return r;
    }

    private static Result gemini(String model, String apiKey, String system,
                                 String prompt,
                                 java.util.List<MediaPart> media,
                                 int maxTokens) throws Exception {
        String endpoint = "https://generativelanguage.googleapis.com/v1beta/models/"
                + model + ":generateContent";
        JSONObject body = new JSONObject();
        body.put("systemInstruction", new JSONObject()
                .put("parts", new JSONArray().put(new JSONObject().put("text", system))));
        JSONArray parts = new JSONArray();
        parts.put(new JSONObject().put("text", prompt));
        if (media != null) for (MediaPart part : media) {
            parts.put(new JSONObject().put("inline_data", new JSONObject()
                    .put("mime_type", part.mime)
                    .put("data", part.base64)));
        }
        body.put("contents", new JSONArray().put(new JSONObject()
                .put("role", "user").put("parts", parts)));
        body.put("generationConfig", new JSONObject()
                .put("maxOutputTokens", Math.max(64, maxTokens)));
        JSONObject resp = post(endpoint, body, apiKey, true);
        Result r = new Result();
        JSONArray cand = resp.optJSONArray("candidates");
        if (cand != null && cand.length() > 0) {
            JSONObject content = cand.getJSONObject(0).optJSONObject("content");
            if (content != null) {
                JSONArray respParts = content.optJSONArray("parts");
                if (respParts != null) {
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < respParts.length(); i++)
                        sb.append(respParts.getJSONObject(i).optString("text", ""));
                    r.text = sb.toString();
                }
            }
        }
        r.actualModel = resp.optString("modelVersion", model);
        JSONObject usage = resp.optJSONObject("usageMetadata");
        if (usage != null) {
            r.tokIn = usage.optLong("promptTokenCount", 0);
            r.tokOut = usage.optLong("candidatesTokenCount", 0);
            r.usageExact = true;
        }
        if (r.text.trim().isEmpty()) throw new EmptyException("Respons Gemini kosong (mungkin terblokir filter/kuota).");
        return r;
    }

    private static JSONObject post(String endpoint, JSONObject body, String apiKey, boolean googleKeyHeader) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(endpoint).openConnection();
        c.setRequestMethod("POST");
        c.setConnectTimeout(30000);
        c.setReadTimeout(120000);
        c.setDoOutput(true);
        c.setRequestProperty("Content-Type", "application/json");
        if (googleKeyHeader) c.setRequestProperty("x-goog-api-key", apiKey.trim());
        else c.setRequestProperty("Authorization", "Bearer " + apiKey.trim());
        try (OutputStream out = c.getOutputStream()) {
            out.write(body.toString().getBytes(StandardCharsets.UTF_8));
        }
        int code = c.getResponseCode();
        InputStream in = code >= 200 && code < 300 ? c.getInputStream() : c.getErrorStream();
        StringBuilder sb = new StringBuilder();
        if (in != null) {
            try (BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
            }
        }
        if (code == 429)
            throw new HttpException(code, "Kuota gratis habis/terlalu cepat (HTTP 429). Aplikasi berhenti dan TIDAK beralih ke model berbayar.");
        if (code == 401 || code == 403)
            throw new HttpException(code, "API key ditolak (HTTP " + code + "). Periksa key di pengaturan provider.");
        if (code == 404)
            throw new HttpException(code, "Model/endpoint tidak ditemukan (HTTP 404). Model gratis bisa berubah/dihapus provider.");
        if (code < 200 || code >= 300)
            throw new HttpException(code, "Provider menjawab HTTP " + code + ".");
        return new JSONObject(sb.toString());
    }

    public static long estimateTokens(String text) {
        if (text == null) return 0;
        return Math.max(1, Math.round(text.length() / 4.0));
    }
}
