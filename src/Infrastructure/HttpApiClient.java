package Infrastructure;

import config.ApiConfig;
import core.IApiClient;
import model.ApiResponse;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Iterator;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * {@link IApiClient}'ın HTTP uygulaması: her kayıt {@link ApiConfig#MESSAGES_PATH}'e JSON gövdeli bir POST isteğiyle gider.
 * Oturumu {@link ApiSession} tutar; ilk gönderimde açılır, sunucu reddederse yenilenip kayıt bir kez daha gönderilir.
 */
public class HttpApiClient implements IApiClient {

    /**
     * HTTP istemcisi; ilk istekte kurulur ({@link #http()}). Uygulama açılırken kurulmaz: ağ katmanı açılamazsa (ör. güvenlik yazılımı)
     * uygulama yine açılır, yalnızca gönderimler Failed olur.
     */
    private HttpClient http;
    private final ApiSession session = new ApiSession(this);

    @Override
    public boolean isEnabled() {
        return !ApiConfig.CLIENT_ID.isEmpty() && !ApiConfig.CLIENT_SECRET.isEmpty();
    }

    @Override
    public boolean isReachable() {
        if (!isEnabled()) {
            return false;
        }
        try {
            // HEAD: sunucuya veri göndermeden yalnızca çalışıp çalışmadığına bakılır
            HttpRequest request = request(ApiConfig.HEALTH_PATH).timeout(ApiConfig.HEALTH_TIMEOUT)
                    .method("HEAD", HttpRequest.BodyPublishers.noBody()).build();
            return http().send(request, HttpResponse.BodyHandlers.discarding()).statusCode() == 200;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public String format(Map<String, Object> fields) {
        StringBuilder json = new StringBuilder();
        appendJson(json, fields);
        return json.toString();
    }

    @Override
    public ApiResponse send(String idempotencyKey, String payload) throws Exception {
        if (!session.isOpen()) {
            HttpResponse<String> login = session.login();
            if (!session.isOpen()) {
                return toResponse(login);
            }
        }
        HttpResponse<String> response = postMessage(idempotencyKey, payload);
        if (response.statusCode() == 401) {
            HttpResponse<String> renewal = session.renew(textField(response.body(), "code"));
            if (renewal.statusCode() != 200) {
                return toResponse(renewal);
            }
            response = postMessage(idempotencyKey, payload);
        }
        return toResponse(response);
    }

    private HttpResponse<String> postMessage(String idempotencyKey, String payload) throws Exception {
        return post(ApiConfig.MESSAGES_PATH, payload,
                "Authorization", "Bearer " + session.accessToken(), "Idempotency-Key", idempotencyKey);
    }

    /**
     * JSON gövdeli POST isteği gönderir.
     *
     * @param headers ek başlıklar: ad, değer, ad, değer...
     */
    HttpResponse<String> post(String path, String json, String... headers) throws Exception {
        HttpRequest.Builder request = request(path).timeout(ApiConfig.TIMEOUT)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json));
        for (int i = 0; i < headers.length; i += 2) {
            request.header(headers[i], headers[i + 1]);
        }
        return http().send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    private static HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create(ApiConfig.URL + path));
    }

    private static ApiResponse toResponse(HttpResponse<String> response) {
        long retryAfter = response.headers().firstValue("Retry-After")
                .filter(value -> value.matches("\\d{1,9}")).map(Long::parseLong).orElse(0L);
        return new ApiResponse(response.statusCode(), textField(response.body(), "code"), retryAfter);
    }

    /** Yanıttaki metin alanının değeri; alan yoksa null. Okunan alanlar (token, hata kodu) kaçış işareti içermez */
    static String textField(String json, String name) {
        Matcher field = Pattern.compile("\"" + name + "\"\\s*:\\s*\"([^\"]*)\"").matcher(json);
        return field.find() ? field.group(1) : null;
    }

    /** İlk kullanımda kurulan istemci; gönderim ve bağlantı denetimi farklı thread'lerden çağırabilir */
    private synchronized HttpClient http() {
        if (http == null) {
            http = HttpClient.newBuilder().connectTimeout(ApiConfig.HEALTH_TIMEOUT).build();
        }
        return http;
    }

    /** Değeri JSON olarak yazar: harita, sayı, true/false, null ve metin */
    private static void appendJson(StringBuilder json, Object value) {
        if (value instanceof Map<?, ?> map) {
            json.append('{');
            Iterator<? extends Map.Entry<?, ?>> entries = map.entrySet().iterator();
            while (entries.hasNext()) {
                Map.Entry<?, ?> entry = entries.next();
                appendJson(json, String.valueOf(entry.getKey()));
                json.append(':');
                appendJson(json, entry.getValue());
                if (entries.hasNext()) {
                    json.append(',');
                }
            }
            json.append('}');
        } else if (value == null || value instanceof Number || value instanceof Boolean) {
            json.append(value);
        } else {
            json.append('"');
            for (char c : value.toString().toCharArray()) {
                switch (c) {
                    case '"' -> json.append("\\\"");
                    case '\\' -> json.append("\\\\");
                    case '\n' -> json.append("\\n");
                    case '\r' -> json.append("\\r");
                    case '\t' -> json.append("\\t");
                    default -> {
                        if (c < 0x20) {
                            json.append(String.format("\\u%04x", (int) c));
                        } else {
                            json.append(c);
                        }
                    }
                }
            }
            json.append('"');
        }
    }
}
