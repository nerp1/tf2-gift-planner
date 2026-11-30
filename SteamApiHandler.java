import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import com.google.gson.*;

import java.time.Duration;
import java.util.Properties;
import java.io.FileInputStream;

public class SteamApiHandler {

    public String MostPlayedClass(String userId) {
        boolean vanity = false;
        boolean WhiteSpaceExists = false;

        for (char n : userId.toCharArray()) {
            if (Character.isLetter(n)) {
                vanity = true;
            } else if (Character.isWhitespace(n)) {
                System.out.println("Invalid SteamID.");
                WhiteSpaceExists = true;
                break;


            }
        }

        if (WhiteSpaceExists) {
            return null;
        }

        if (vanity) {
            userId = this.resolveVanityUrl(userId);
            if (userId.equals("null")) {
                return "Could not find valid steamID from that input.";
            }
        }

        int[] playtime = new int[9];

        Properties properties = new Properties();

        try (FileInputStream input = new FileInputStream("config/steam.properties")) {
            properties.load(input);
        } catch (IOException e) {
            System.out.println("Failed to load steam.properties");
            return null;
        }

        String apiKey = properties.getProperty("steam.api.key");


        String url = String.format("https://api.steampowered.com/ISteamUserStats/GetUserStatsForGame/v2/?key=%s&steamid=%s&appid=440", apiKey, userId);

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
                System.out.println("Unable to find game stats for this user, likely due to their privacy settings. " +
                        "Please manually choose a class.");
                return null;
            }


            String json = response.body();
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            if (!root.has("playerstats") || root.get("playerstats").isJsonNull()) {
                System.out.println("Steam API response did not contain player statistics.");
                return null;
            }

            JsonObject playerStats = root.getAsJsonObject("playerstats");
            if (!playerStats.has("stats") || playerStats.get("stats").isJsonNull()) {
                System.out.println("Steam API response did not contain player statistics.");
                return null;
            }

            JsonArray stats = playerStats.getAsJsonArray("stats");

            for (JsonElement element : stats) {
                JsonObject stat = element.getAsJsonObject();
                if (stat.get("name").getAsString().equals("Scout.accum.iPlayTime")) {
                    playtime[0] = stat.get("value").getAsInt();
                } else if (stat.get("name").getAsString().equals("Soldier.accum.iPlayTime")) {
                    playtime[1] = stat.get("value").getAsInt();
                } else if (stat.get("name").getAsString().equals("Pyro.accum.iPlayTime")) {
                    playtime[2] = stat.get("value").getAsInt();
                } else if (stat.get("name").getAsString().equals("Demoman.accum.iPlayTime")) {
                    playtime[3] = stat.get("value").getAsInt();
                } else if (stat.get("name").getAsString().equals("Heavy.accum.iPlayTime")) {
                    playtime[4] = stat.get("value").getAsInt();
                } else if (stat.get("name").getAsString().equals("Engineer.accum.iPlayTime")) {
                    playtime[5] = stat.get("value").getAsInt();
                } else if (stat.get("name").getAsString().equals("Medic.accum.iPlayTime")) {
                    playtime[6] = stat.get("value").getAsInt();
                } else if (stat.get("name").getAsString().equals("Sniper.accum.iPlayTime")) {
                    playtime[7] = stat.get("value").getAsInt();
                } else if (stat.get("name").getAsString().equals("Spy.accum.iPlayTime")) {
                    playtime[8] = stat.get("value").getAsInt();
                }
            }

            int largestIndex = 0;
            for (int i = 0; i <playtime.length; i++) {
                if (playtime[i] > playtime[largestIndex]) {
                    largestIndex = i;
                }
            }
            int totalPlaytime = 0;

            for (int time : playtime) {
                totalPlaytime += time;
            }

            if (totalPlaytime == 0) {
                System.out.println("No class playtime statistics found.");
                return null;
            }
            return switch (largestIndex) {
                case (0) -> "scout";
                case (1) -> "soldier";
                case (2) -> "pyro";
                case (3) -> "demoman";
                case (4) -> "heavy";
                case (5) -> "engineer";
                case (6) -> "medic";
                case (7) -> "sniper";
                case (8) -> "spy";
                default -> "errorswitch";
            };



        } catch (IOException e) {
            System.out.println("Unable to connect to the Steam API");
            return null;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Steam API was interrupted.");
            return null;
        } catch (JsonParseException e) {
            System.out.println("Unable to parse Steam API response.");
            return null;
        }
    }

    public String resolveVanityUrl(String userId) {

        Properties p = new Properties(); //Using properties because leaking your steam web api is bad.

        try (FileInputStream input = new FileInputStream("config/steam.properties")) {
            p.load(input);
        } catch (IOException e) {
            System.out.println("Failed to load steam.properties");
        }

        String apiKey = p.getProperty("steam.api.key");


        String url = String.format("http://api.steampowered.com/ISteamUser/ResolveVanityURL/v0001/?key=%s&vanityurl=%s", apiKey, userId);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();
        HttpClient client = HttpClient.newHttpClient();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                System.out.println("Failed to find a valid steamID.");
                return "null";
            }

            String json = response.body();
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            JsonObject res = root.getAsJsonObject("response");
            int resultt = res.get("success").getAsInt();
            if (resultt != 1) {
                return "null";
            }

            return res.get("steamid").getAsString();

        }  catch (IOException e) {
            System.out.println("Unable to connect to the Steam API");
            return "null";

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Steam API was interrupted.");
            return "null";
        } catch (JsonParseException e) {
            System.out.println("Unable to parse Steam API response.");
            return "null";
        }
    }
}
