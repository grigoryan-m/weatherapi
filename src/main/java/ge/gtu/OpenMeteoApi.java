package ge.gtu;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

public class OpenMeteoApi{
    private static final String BASE = "https://api.open-meteo.com/v1/forecast";
    HttpClient httpClient = HttpClient.newHttpClient();

    public String fetch(double lat, double lon, List<String> params) throws IOException, InterruptedException{
        String joined = String.join(",", params);
        String url = BASE + "?latitude=" + lat + "&longitude=" + lon + "&current=" + joined;

        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        return response.body();
    }
}
