package com.varmeego.TDCProjectDemo.demo.Service;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FormFieldFilterTest {

    @Test
    void keepsUnrestrictedAndMatchingFields() {
        String formJson = """
                {
                  "name": "v1",
                  "formType": "CompanyInformation",
                  "formData": [
                    {"type": "text", "name": "company"},
                    {"type": "text", "name": "agentOnly", "role": "Agent"},
                    {"type": "text", "name": "exhibitorOnly", "role": "Exhibitor"},
                    {"type": "text", "name": "both", "role": "Agent,Exhibitor"}
                  ]
                }
                """;

        JsonArray exhibitorFields = JsonParser.parseString(FormFieldFilter.filterByRole(formJson, "Exhibitor"))
                .getAsJsonObject()
                .getAsJsonArray("formData");
        assertEquals(3, exhibitorFields.size());
        assertEquals("company", exhibitorFields.get(0).getAsJsonObject().get("name").getAsString());
        assertEquals("exhibitorOnly", exhibitorFields.get(1).getAsJsonObject().get("name").getAsString());
        assertEquals("both", exhibitorFields.get(2).getAsJsonObject().get("name").getAsString());

        JsonArray agentFields = JsonParser.parseString(FormFieldFilter.filterByRole(formJson, "Agent"))
                .getAsJsonObject()
                .getAsJsonArray("formData");
        assertEquals(3, agentFields.size());
        assertEquals("company", agentFields.get(0).getAsJsonObject().get("name").getAsString());
        assertEquals("agentOnly", agentFields.get(1).getAsJsonObject().get("name").getAsString());
        assertEquals("both", agentFields.get(2).getAsJsonObject().get("name").getAsString());
    }

    @Test
    void acceptsLegacyExibitorSpelling() {
        JsonObject form = new JsonObject();
        JsonArray fields = new JsonArray();
        JsonObject field = new JsonObject();
        field.addProperty("name", "legacy");
        field.addProperty("role", "Exibitor");
        fields.add(field);
        form.add("formData", fields);

        JsonArray filtered = JsonParser.parseString(FormFieldFilter.filterByRole(form.toString(), "Exhibitor"))
                .getAsJsonObject()
                .getAsJsonArray("formData");
        assertEquals(1, filtered.size());
    }

    @Test
    void returnsEmptyObjectForBlankPayload() {
        assertEquals("{}", FormFieldFilter.filterByRole(null, "Agent"));
        assertEquals("{}", FormFieldFilter.filterByRole("  ", "Agent"));
    }

    @Test
    void roleMatchingIsCaseInsensitiveAndSupportsCsv() {
        assertTrue(FormFieldFilter.roleMatches("Agent,Exhibitor", "exhibitor"));
        assertTrue(FormFieldFilter.roleMatches("Exibitor", "Exhibitor"));
        assertFalse(FormFieldFilter.roleMatches("Agent", "Exhibitor"));
    }
}
