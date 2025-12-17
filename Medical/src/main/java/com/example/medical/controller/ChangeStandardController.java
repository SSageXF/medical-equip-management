package com.example.medical.controller;

import com.example.medical.service.ChangeStandardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class ChangeStandardController {

    @Autowired
    private ChangeStandardService changeStandardService;

    @PostMapping("/changeStandard")
    public Map<String, Object> changeStandard(@RequestBody Map<String, Object> request) {
        return changeStandardService.changeStandard(request);
    }
}