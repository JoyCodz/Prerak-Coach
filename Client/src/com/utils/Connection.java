package com.utils;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import java.io.IOException;
import java.net.URI;
import okhttp3.*;

public final class Connection {

    private Connection() {
    } // prevent instantiation

    // Single OkHttpClient instance for whole app
    private static final OkHttpClient client = new OkHttpClient();

    // OkHttp 3.x MediaType
    private static final MediaType JSON
            = MediaType.parse("application/json; charset=utf-8");

    // Your API base
    public static String baseUrl = "https://prerak-coach-server.vercel.app";

    // 👉 store JWT token here after login
    public static String token = "";

    // ------------- GET -------------
    public static JsonObject sendGet(String urlString) {
        try {
            String finalUrl = new URI(urlString).toString();

            Request.Builder builder = new Request.Builder()
                    .url(finalUrl)
                    .get()
                    .addHeader("Accept", "application/json");

            // add Authorization header if we have a token
            if (token != null && !token.isEmpty()) {
                builder.addHeader("Authorization", "Bearer " + token);
            }

            Request request = builder.build();

            try (Response response = client.newCall(request).execute()) {
                return handleResponse(response);
            }

        } catch (Exception e) {
            JsonObject error = new JsonObject();
            error.addProperty("message", "Network error: " + e.getMessage());
            error.addProperty("status_code", -1);
            return error;
        }
    }

    // ------------- POST (JSON body) -------------
    public static JsonObject sendPost(String urlString, String jsonInput) {
        try {
            String finalUrl = new URI(urlString).toString();

            RequestBody body = RequestBody.create(JSON, jsonInput);

            Request.Builder builder = new Request.Builder()
                    .url(finalUrl)
                    .post(body)
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Accept", "application/json");

            // add Authorization header if we have a token
            if (token != null && !token.isEmpty()) {
                builder.addHeader("Authorization", "Bearer " + token);
            }

            Request request = builder.build();

            try (Response response = client.newCall(request).execute()) {
                return handleResponse(response);
            }

        } catch (Exception e) {
            JsonObject error = new JsonObject();
            error.addProperty("message", "Network error: " + e.getMessage());
            error.addProperty("status_code", -1);
            return error;
        }
    }

    // ------------- Common response handler -------------
    private static JsonObject handleResponse(Response response) throws IOException {
        String bodyString = response.body() != null ? response.body().string() : "";

        JsonObject json;

        if (!bodyString.isEmpty()) {
            try {
                JsonElement el = JsonParser.parseString(bodyString);
                if (el.isJsonObject()) {
                    json = el.getAsJsonObject();
                } else {
                    json = new JsonObject();
                    json.add("raw_body", el);  // could be array, string, etc.
                }
            } catch (JsonSyntaxException ex) {
                json = new JsonObject();
                json.addProperty("raw_body", bodyString); // not JSON
            }
        } else {
            json = new JsonObject();
        }

        // Always ensure status_code
        if (!json.has("status_code")) {
            json.addProperty("status_code", response.code());
        }

        // Always ensure message
        if (!json.has("message")) {
            // 👉 If FastAPI sent {"detail": "..."} (HTTPException), prefer that as message
            if (json.has("detail")) {
                json.addProperty("message", json.get("detail").getAsString());
            } else if (response.isSuccessful()) {
                json.addProperty("message", "Request successful");
            } else {
                json.addProperty("message",
                        "HTTP " + response.code() + " - " + response.message());
            }
        }

        return json;
    }

    // ------------- Helpers to get status + detail/message -------------
    public static int getStatus(JsonObject response) {
        if (response != null && response.has("status_code")) {
            return response.get("status_code").getAsInt();
        }
        return 0;
    }

    public static String getDetail(JsonObject response) {
        if (response == null) {
            return "No response from server!";
        }
        // If FastAPI error: {"detail": "Incorrect credentials!"}
        if (response.has("detail")) {
            return response.get("detail").getAsString();
        }
        // Normal success: {"message": "Login successful", ...}
        if (response.has("message")) {
            return response.get("message").getAsString();
        }
        if (response.has("raw_body")) {
            return response.get("raw_body").getAsString();
        }
        return "Unexpected server response!";
    }
}
