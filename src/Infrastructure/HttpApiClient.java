package Infrastructure;

import config.ApiConfig;
import core.IApiClient;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Iterator;
import java.util.Map;

/**
 * {@link IApiClient}'ın HTTP uygulaması: her kayıt {@link ApiConfig#URL}'ye JSON gövdeli bir POST isteğiyle gider.
 * Anahtar ayarlanmışsa "Authorization: Bearer" başlığı eklenir.
 */
public class HttpApiClient implements IApiClient {

    /**
     * HTTP istemcisi; ilk istekte kurulur ({@link #http()}). Uygulama açılırken kurulmaz: ağ katmanı açılamazsa (ör. güvenlik yazılımı)
     * uygulama yine açılır, yalnızca gönderimler Failed olur.
     */
    private HttpClient http;

    @Override
    public boolean isEnabled() {
        return !ApiConfig.URL.isBlank();
    }

    @Override
    public boolean isReachable() {
        if (!isEnabled()) {
            return false;
        }
        try {
            // HEAD: sunucuya veri göndermeden yalnızca yanıt verip vermediğine bakılır
            exchange(request().method("HEAD", HttpRequest.BodyPublishers.noBody()).build());
            return true;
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
    public int send(String payload) throws Exception {
        return exchange(request()
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(payload)).build());
    }

    /** Adresi, zaman aşımı ve (varsa) anahtarı hazır istek */
    private static HttpRequest.Builder request() {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(ApiConfig.URL)).timeout(ApiConfig.TIMEOUT);
        if (!ApiConfig.TOKEN.isBlank()) {
            request.header("Authorization", "Bearer " + ApiConfig.TOKEN);
        }
        return request;
    }

    /** İsteği gönderir, yanıtın durum kodunu döndürür */
    private int exchange(HttpRequest request) throws Exception {
        return http().send(request, HttpResponse.BodyHandlers.discarding()).statusCode();
    }

    /** İlk kullanımda kurulan istemci; gönderim ve bağlantı denetimi farklı thread'lerden çağırabilir */
    private synchronized HttpClient http() {
        if (http == null) {
            http = HttpClient.newBuilder().connectTimeout(ApiConfig.TIMEOUT).build();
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
