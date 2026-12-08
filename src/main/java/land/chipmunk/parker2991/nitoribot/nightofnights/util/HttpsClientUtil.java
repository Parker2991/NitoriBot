package land.chipmunk.parker2991.nitoribot.nightofnights.util;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public final class HttpsClientUtil {
    private HttpsClientUtil () {
    }

    public static String getRequest (String url) throws IOException, InterruptedException {
        final HttpClient client = HttpClient
            .newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)
            .connectTimeout(Duration.ofSeconds(20))
            .build();

        final HttpRequest request = HttpRequest
            .newBuilder()
            .uri(URI.create(url))
            .timeout(Duration.ofSeconds(20))
            .header(
                "accept",
                "application/json"
            )
            .build();

        final HttpResponse<String> response = client.send(
            request,
            HttpResponse.BodyHandlers.ofString()
        );

        return response.body();
    }
}