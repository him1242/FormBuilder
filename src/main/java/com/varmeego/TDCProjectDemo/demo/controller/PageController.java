package com.varmeego.TDCProjectDemo.demo.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.varmeego.TDCProjectDemo.demo.DataModel.JSONForm;
import com.varmeego.TDCProjectDemo.demo.DataModel.UserForm;
import com.varmeego.TDCProjectDemo.demo.Service.FormFieldFilter;
import com.varmeego.TDCProjectDemo.demo.Service.JsonDataService;
import com.varmeego.TDCProjectDemo.demo.Service.UserDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;

import java.util.List;

@Controller
public class PageController {
    @Autowired
    private UserDataService userDataService;
    @Autowired
    private JsonDataService jsonDataService;
    @GetMapping("/companyInformationReviewer")
    public String companyInformationReviewer(Model model) {

        List<String> formList = jsonDataService.getNamesByFormType("CompanyInformation");

        model.addAttribute("formList", formList);

        addProductionFormName(model);

        return "adminFormBuilderReviewer";
    }
    @GetMapping("/companyInformationAdmin")
    public String companyInformationAdmin(Model model) {

        List<String> formList = jsonDataService.getNamesByFormType("CompanyInformation");

        model.addAttribute("formList", formList);

        addProductionFormName(model);

        return "adminFormBuilder";
    }


    @GetMapping("/companyInformation")
    public String companyInformation(Model model) {
        addFilteredApplicationForm(model, "Exhibitor", "Exibitor");
        return "applicationForm";
    }

    @GetMapping("/companyInformationAgent")
    public String companyInformationAgent(Model model) {
        addFilteredApplicationForm(model, "Agent", "Agent");
        return "applicationForm";
    }


    @GetMapping("/viewUserForm")
    public String viewUserForm(Model model, @RequestParam String formName) {

        List<UserForm> formList =userDataService.findByName(formName);
        if(formList.size()>0) {
            model.addAttribute("formString", formList.get(0).getData());
        } else {
            model.addAttribute("formString", "{}");
        }


        model.addAttribute("imageType", "TDCStaff");

        return "applicationForm";
    }

    @GetMapping("/getAllUserForms")
    public String getAllUserForms(Model model) {

        List<String> formNames =userDataService.getNamesByFormType("CompanyInformation");

        model.addAttribute("formNames", formNames);

        return "userForms";
    }

    @PostMapping("/previewForm")
    public String previewForm(Model model, @RequestBody String jsonData) {

        model.addAttribute("formString", jsonData != null && !jsonData.isBlank() ? jsonData : "{}");

        return "previewForm";
    }

    private void addProductionFormName(Model model) {
        List<JSONForm> deployed = jsonDataService.findDeployedFormByFormType("CompanyInformation");

        ObjectMapper objectMapper = new ObjectMapper();
        try {
            if(deployed.size()>0) {

                JsonNode jsonNode = objectMapper.readTree(deployed.get(0).getData());
                String name = jsonNode.get("name").asText();

                System.out.println("Name: " + name);
                model.addAttribute("productionFormName", name );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void addFilteredApplicationForm(Model model, String role, String imageType) {
        List<JSONForm> formList = jsonDataService.findDeployedFormByFormType("CompanyInformation");
        if (formList.size() > 0) {
            String updatedJsonString = FormFieldFilter.filterByRole(formList.get(0).getData(), role);
            formList.get(0).setData(updatedJsonString);
            model.addAttribute("formString", updatedJsonString);
        } else {
            model.addAttribute("formString", "{}");
        }
        model.addAttribute("imageType", imageType);
    }

}
