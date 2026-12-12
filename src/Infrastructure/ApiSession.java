package Infrastructure;

import config.ApiConfig;

import java.net.http.HttpResponse;
import java.util.Map;

/**
 * REST API oturumu: kimlik ve anahtarla alınan erişim ve yenileme token'larını yalnızca bellekte tutar.
 * Yenileme token'ı tek kullanımlıktır; her yenilemede gelen yeni çift eskisinin yerine geçer.
 * Yalnızca gönderim thread'inden kullanılır.
 */
class ApiSession {

    private final HttpApiClient client;
    /** Erişim token'ı; oturum açılmadıysa null */
    private String accessToken;
    private String refreshToken;

    ApiSession(HttpApiClient client) {
        this.client = client;
    }

    boolean isOpen() {
        return accessToken != null;
    }

    String accessToken() {
        return accessToken;
    }

    /** Kimlik ve anahtarla yeni oturum açar; başarısızsa sunucunun yanıtı nedenini taşır */
    HttpResponse<String> login() throws Exception {
        return open(ApiConfig.TOKEN_PATH,
                Map.of("clientId", ApiConfig.CLIENT_ID, "clientSecret", ApiConfig.CLIENT_SECRET));
    }

    /**
     * Reddedilen oturumun yerine yenisini alır: süresi dolduysa yeniler, yenilenemiyorsa baştan açar.
     *
     * @param code sunucunun ret nedeni (ör. "TOKEN_EXPIRED")
     */
    HttpResponse<String> renew(String code) throws Exception {
        if ("TOKEN_EXPIRED".equals(code)) {
            HttpResponse<String> response = open(ApiConfig.REFRESH_PATH, Map.of("refreshToken", refreshToken));
            if (response.statusCode() != 401) {
                return response;
            }
        }
        return login();
    }

    /** Oturum isteğini gönderir; yanıt başarılıysa token çiftini hemen saklar */
    private HttpResponse<String> open(String path, Map<String, Object> body) throws Exception {
        HttpResponse<String> response = client.post(path, client.format(body));
        if (response.statusCode() == 200) {
            accessToken = HttpApiClient.textField(response.body(), "accessToken");
            refreshToken = HttpApiClient.textField(response.body(), "refreshToken");
        }
        return response;
    }
}
