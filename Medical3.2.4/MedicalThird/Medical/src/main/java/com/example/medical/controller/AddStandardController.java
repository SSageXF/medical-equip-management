package com.example.medical.controller;

import com.example.medical.service.AddStandardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class AddStandardController {

    @Autowired
    private AddStandardService addStandardService;

    @PostMapping("/addStandard")
    public Map<String, Object> addStandard(@RequestBody Map<String, Object> request) {
        return addStandardService.addStandard(request);
    }
}