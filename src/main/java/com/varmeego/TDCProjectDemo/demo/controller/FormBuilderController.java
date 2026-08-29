package com.varmeego.TDCProjectDemo.demo.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.varmeego.TDCProjectDemo.demo.DataModel.JSONForm;
import com.varmeego.TDCProjectDemo.demo.DataModel.UserForm;
import com.varmeego.TDCProjectDemo.demo.Service.JsonDataService;
import com.varmeego.TDCProjectDemo.demo.Service.UserDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class FormBuilderController {
    @Autowired
    private JsonDataService jsonDataService;

    @Autowired
    private UserDataService userDataService;

    @Autowired
    private ObjectMapper objectMapper;
    @PostMapping("/JSONForm")
    public ResponseEntity<JSONForm> createJsonData(@RequestBody String jsonData) throws JsonProcessingException {


        JSONForm savedData = jsonDataService.saveJsonData(jsonData);
        return new ResponseEntity<>(savedData, HttpStatus.CREATED);
    }

    @PostMapping("/deployJSONForm")
    public String deployJSONForm(@RequestParam String name, @RequestParam String formType) throws JsonProcessingException {

        jsonDataService.deployForm(formType, name);
        return "Success" ;
    }

    @GetMapping("/findByName")
    public ResponseEntity<String> findByName(@RequestParam String name) {
        List<JSONForm> forms = jsonDataService.findByName(name);
        if (forms == null || forms.isEmpty() || forms.get(0).getData() == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(forms.get(0).getData());
    }

    @PostMapping("/submitUserForm")
    public ResponseEntity<UserForm> submitUserForm(@RequestBody String jsonData) throws JsonProcessingException {


        UserForm savedData = userDataService.saveJsonData(jsonData);
        return new ResponseEntity<>(savedData, HttpStatus.CREATED);
    }



}
