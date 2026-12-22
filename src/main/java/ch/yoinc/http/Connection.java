package ch.yoinc.http;

import ch.yoinc.models.InternalUser;
import ch.yoinc.models.bungie.ResponseData;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

public class Connection {

    public static final String BOT_SECRET_HEADER = "X-Bot-Secret";

    private final Logger logger = LogManager.getLogger(Connection.class);

    public HttpClient client;
    public String bungieUrl;
    public String bungieKey;
    public String carthageUrl;
    protected String botSecret;

    public Connection() {
        client = HttpClient.newHttpClient();
    }

    /**
     * Returns all Destiny users, through carthage's {@code POST /bot/destiny/users}.
     *
     * @param botID the Discord application ID of this bot
     * @return List of InternalUser objects; empty if carthage answers with an error
     */
    public List<InternalUser> getAllDestinyUsers(String botID) {
        JsonObject body = new JsonObject();
        body.addProperty("botID", botID);

        JsonObject response = sendToCarthage("/bot/destiny/users", body);
        if (response == null || !response.has("users") || !response.get("users").isJsonArray()) {
            return new ArrayList<>();
        }
        List<InternalUser> users = new Gson().fromJson(response.get("users"), new TypeToken<List<InternalUser>>() {
        }.getType());
        return users == null ? new ArrayList<>() : users;
    }

    /**
     * Gets a user profile from Bungie.
     *
     * @param bungieID the user's Bungie ID
     * @return ResponseData object containing the user's profile
     */
    public ResponseData getProfile(String bungieID) {
        HttpRequest request;
        request = HttpRequest.newBuilder()
                .uri(URI.create(bungieUrl + "/Destiny2/3/Profile/" + bungieID + "/?components=100,200,204,205,1000"))
                .header("X-API-Key", bungieKey)
                .GET()
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            return new Gson().fromJson(response.body(), ResponseData.class);
        } catch (IOException | InterruptedException ex) {
            logger.error(ex);
        }
        return null;
    }

    /**
     * Checks if a user's power level is higher than the saved one, through carthage's {@code POST /bot/destiny/light}.
     * The power level is stored if it is higher.
     *
     * @param botID    the Discord application ID of this bot
     * @param userID   the user's internal ID
     * @param power    the user's power level
     * @param charType the charType of the user
     * @return true if the user's power level is higher than the saved one, false otherwise or on an error
     */
    public boolean isPowerHigher(String botID, String userID, int power, int charType) {
        int internalUserID;
        try {
            internalUserID = Integer.parseInt(userID);
        } catch (NumberFormatException ex) {
            logger.error("Invalid internal user ID: {}", userID);
            return false;
        }

        JsonObject body = new JsonObject();
        body.addProperty("botID", botID);
        body.addProperty("userID", internalUserID);
        body.addProperty("light", power);
        body.addProperty("charType", charType);

        JsonObject response = sendToCarthage("/bot/destiny/light", body);
        return response != null && response.has("higher") && response.get("higher").getAsBoolean();
    }

    /**
     * POSTs the body to carthage and returns the answer. The bot's secret is sent in the {@value #BOT_SECRET_HEADER}
     * header; without a valid one the dashboard answers with empty results, not an error. Never log the secret.
     *
     * @return the JSON object carthage answered with; null on a non-200 status, carthage's
     * {@code {"hasError": true}}, an unparsable body or a connection problem
     */
    private JsonObject sendToCarthage(String path, JsonObject body) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(carthageUrl + path))
                .header("Content-Type", "application/json")
                .header(BOT_SECRET_HEADER, botSecret)
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                logger.error("Unexpected response from carthage for {}: HTTP {} {}", path, response.statusCode(), response.body());
                return null;
            }
            JsonElement element = JsonParser.parseString(response.body());
            if (!element.isJsonObject()) {
                logger.error("Unexpected response from carthage for {}: {}", path, response.body());
                return null;
            }
            JsonObject json = element.getAsJsonObject();
            if (json.has("hasError") && json.get("hasError").getAsBoolean()) {
                logger.error("Carthage answered {} with an error: {}", path, json.has("error") ? json.get("error").getAsString() : response.body());
                return null;
            }
            return json;
        } catch (IOException | JsonParseException | IllegalStateException | UnsupportedOperationException ex) {
            logger.error("Request to carthage for {} failed: {}", path, ex.getMessage());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            logger.error("Request to carthage for {} was interrupted", path);
        }
        return null;
    }
}
