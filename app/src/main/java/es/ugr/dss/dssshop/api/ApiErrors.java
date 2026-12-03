package es.ugr.dss.dssshop.api;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.Map;

import retrofit2.Response;


public final class ApiErrors {

    private ApiErrors() {
    }

    public static String message(Response<?> response) {
        switch (response.code()) {
            case 401: return "usuario o contraseña incorrectos";
            case 403: return "no autorizado";
            default:  break;
        }
        try {
            if (response.errorBody() != null) {
                JsonObject json = JsonParser.parseString(response.errorBody().string()).getAsJsonObject();
                StringBuilder sb = new StringBuilder(
                        json.has("error") ? json.get("error").getAsString() : "Error");

                if (json.has("fields")) {
                    for (Map.Entry<String, com.google.gson.JsonElement> f :
                            json.getAsJsonObject("fields").entrySet()) {
                        sb.append("\n• ").append(f.getValue().getAsString());
                    }
                }
                return sb.toString();
            }
        } catch (Exception ignored) {

        }
        return "Error del servidor (HTTP " + response.code() + ")";
    }
}