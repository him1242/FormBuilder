package com.varmeego.TDCProjectDemo.demo.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.varmeego.TDCProjectDemo.demo.DataModel.JSONForm;
import com.varmeego.TDCProjectDemo.demo.Service.JsonDataService;
import com.varmeego.TDCProjectDemo.demo.Service.UserDataService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class FormBuilderControllerTest {

    private JsonDataService jsonDataService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        jsonDataService = mock(JsonDataService.class);
        FormBuilderController controller = new FormBuilderController();
        ReflectionTestUtils.setField(controller, "jsonDataService", jsonDataService);
        ReflectionTestUtils.setField(controller, "userDataService", mock(UserDataService.class));
        ReflectionTestUtils.setField(controller, "objectMapper", new ObjectMapper());
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void findByNameReturnsNotFoundWhenMissing() throws Exception {
        when(jsonDataService.findByName("missing")).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/findByName").param("name", "missing"))
                .andExpect(status().isNotFound());
    }

    @Test
    void findByNameReturnsStoredJson() throws Exception {
        JSONForm form = new JSONForm();
        form.setData("{\"name\":\"v1\",\"formData\":[]}");
        when(jsonDataService.findByName("v1")).thenReturn(List.of(form));

        mockMvc.perform(get("/api/findByName").param("name", "v1"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("{\"name\":\"v1\",\"formData\":[]}"));
    }

    @Test
    void deployUsesTransactionalService() throws Exception {
        mockMvc.perform(post("/api/deployJSONForm")
                        .param("name", "v1")
                        .param("formType", "CompanyInformation"))
                .andExpect(status().isOk())
                .andExpect(content().string("Success"));

        verify(jsonDataService).deployForm("CompanyInformation", "v1");
    }
}
