import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import com.google.gson.*;

public class budgetCalculator {
    private double keyPrice;

    public budgetCalculator(double keyPrice) {
        this.keyPrice = keyPrice;
    }
    public double keysToRef(int keys) {
            return keys * this.getKeyPrice();
    }

    public double getKeyPrice() {
        return keyPrice;
    }

    public double pullKeyPrice() {
        String url = "https://pricedb.io/api/item/5021;6";
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();
        HttpClient client = HttpClient.newHttpClient();
        try {
            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );
            if (response.statusCode() != 200) {
                System.out.println("Failed to find price.");
                return 0.0;
            }
            String json = response.body();
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            JsonObject sell = root.getAsJsonObject("sell");
            return sell.get("metal").getAsDouble();



        } catch (IOException e) {
            System.out.println("Unable to connect to the Price API");
            return 0.0;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Pricing API was interrupted.");
            return 0.0;
        } catch (JsonParseException e) {
            System.out.println("Unable to parse Pricing API response.");
            return 0.0;
        }
    }

    public double findApiPrice(Item item) {
        String url = String.format("https://pricedb.io/api/item/%s",item.getSKU());
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();
        HttpClient client = HttpClient.newHttpClient();
        try {
            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );
            if (response.statusCode() != 200) {
                System.out.println("Failed to find price. Falling back on database price.");
                return 0.0;
            }
            String json = response.body();
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            JsonObject sell = root.getAsJsonObject("sell");
            int keyAMT = sell.get("keys").getAsInt();
            double ref = sell.get("metal").getAsDouble();
            double tempKeyPrice = this.pullKeyPrice();
            if (tempKeyPrice < 0.0000001) {
                tempKeyPrice = 71;
            }
            return (keyAMT * tempKeyPrice) + (ref);



        } catch (IOException e) {
            System.out.println("Unable to connect to the Price API");
            return 0.0;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Pricing API was interrupted.");
            return 0.0;
        } catch (JsonParseException e) {
            System.out.println("Unable to parse Pricing API response.");
            return 0.0;
        }
    }

    public void setKeyPrice(double keyPrice) {
        this.keyPrice = keyPrice;
    }
}
