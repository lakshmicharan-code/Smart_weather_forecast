package com.smartweather.app;

import java.net.InetAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import util.Config;

public class NetTest {

    public static void main(String[] args) {
        long t0 = System.currentTimeMillis();

        String key = Config.getApiKey();
        System.out.println("1. Key length: " + key.length() + " (should be 32)");

        try {
            InetAddress a = InetAddress.getByName("api.openweathermap.org");
            System.out.println("2. DNS OK: " + a.getHostAddress()
                    + " (" + (System.currentTimeMillis() - t0) + " ms)");
        } catch (Exception e) {
            System.out.println("2. DNS FAILED: " + e);
            return;
        }

        try {
            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(8)).build();
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.openweathermap.org/data/2.5/weather"
                            + "?q=Anantapur&units=metric&appid=" + key))
                    .timeout(Duration.ofSeconds(8))
                    .GET().build();

            HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
            System.out.println("3. HTTP status: " + resp.statusCode()
                    + " (" + (System.currentTimeMillis() - t0) + " ms)");

            String body = resp.body();
            System.out.println("4. Body start: " + body.substring(0, Math.min(120, body.length())));
        } catch (Exception e) {
            System.out.println("3. REQUEST FAILED: " + e);
        }
    }
}