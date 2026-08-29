package com.varmeego.TDCProjectDemo.demo.Service;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.Iterator;
import java.util.Locale;
import java.util.Set;

/**
 * Filters form-builder field JSON so only fields visible to a given role remain.
 * Fields with no role stay visible to everyone. Form-builder stores multiple
 * selected roles as a comma-separated string.
 */
public final class FormFieldFilter {

    private static final Set<String> EXHIBITOR_ALIASES = Set.of("exhibitor", "exibitor");

    private FormFieldFilter() {
    }

    public static String filterByRole(String formJson, String requiredRole) {
        if (formJson == null || formJson.isBlank()) {
            return "{}";
        }

        JsonElement parsed = JsonParser.parseString(formJson);
        if (!parsed.isJsonObject()) {
            return formJson;
        }

        JsonObject jsonObject = parsed.getAsJsonObject();
        if (!jsonObject.has("formData") || !jsonObject.get("formData").isJsonArray()) {
            return formJson;
        }

        JsonArray jsonArray = jsonObject.getAsJsonArray("formData");
        Iterator<JsonElement> iterator = jsonArray.iterator();
        while (iterator.hasNext()) {
            JsonElement field = iterator.next();
            if (!field.isJsonObject()) {
                continue;
            }
            JsonObject fieldObject = field.getAsJsonObject();
            if (fieldObject.has("role") && !roleMatches(fieldObject.get("role").getAsString(), requiredRole)) {
                iterator.remove();
            }
        }

        return new Gson().toJson(jsonObject);
    }

    static boolean roleMatches(String fieldRole, String requiredRole) {
        if (fieldRole == null || requiredRole == null) {
            return false;
        }
        String expected = normalizeRole(requiredRole);
        for (String part : fieldRole.split(",")) {
            if (normalizeRole(part).equals(expected)) {
                return true;
            }
        }
        return false;
    }

    private static String normalizeRole(String role) {
        String normalized = role.trim().toLowerCase(Locale.ROOT);
        if (EXHIBITOR_ALIASES.contains(normalized)) {
            return "exhibitor";
        }
        return normalized;
    }
}
