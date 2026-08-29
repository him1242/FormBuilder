package com.varmeego.TDCProjectDemo.demo.controller;

import com.varmeego.TDCProjectDemo.demo.DataModel.JSONForm;
import com.varmeego.TDCProjectDemo.demo.Service.JsonDataService;
import com.varmeego.TDCProjectDemo.demo.Service.UserDataService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

class PageControllerTest {

    private JsonDataService jsonDataService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        jsonDataService = mock(JsonDataService.class);
        PageController controller = new PageController();
        ReflectionTestUtils.setField(controller, "jsonDataService", jsonDataService);
        ReflectionTestUtils.setField(controller, "userDataService", mock(UserDataService.class));

        InternalResourceViewResolver viewResolver = new InternalResourceViewResolver();
        viewResolver.setPrefix("/templates/");
        viewResolver.setSuffix(".html");
        mockMvc = MockMvcBuilders.standaloneSetup(controller).setViewResolvers(viewResolver).build();
    }

    @Test
    void exhibitorPageFiltersAgentOnlyFields() throws Exception {
        JSONForm form = new JSONForm();
        form.setData("""
                {
                  "name": "v1",
                  "formData": [
                    {"type": "text", "name": "shared"},
                    {"type": "text", "name": "agentOnly", "role": "Agent"},
                    {"type": "text", "name": "exhibitorOnly", "role": "Exhibitor"}
                  ]
                }
                """);
        when(jsonDataService.findDeployedFormByFormType("CompanyInformation")).thenReturn(List.of(form));

        mockMvc.perform(get("/companyInformation"))
                .andExpect(status().isOk())
                .andExpect(view().name("applicationForm"))
                .andExpect(model().attribute("imageType", "Exibitor"))
                .andExpect(model().attribute("formString", containsString("exhibitorOnly")))
                .andExpect(model().attribute("formString", containsString("shared")))
                .andExpect(model().attribute("formString", org.hamcrest.Matchers.not(containsString("agentOnly"))));
    }

    @Test
    void missingDeployedFormStillRendersEmptyPayload() throws Exception {
        when(jsonDataService.findDeployedFormByFormType("CompanyInformation")).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/companyInformationAgent"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("formString", "{}"))
                .andExpect(model().attribute("imageType", "Agent"));
    }
}
