package com.railway.analysis.controller;

import com.railway.analysis.service.TestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/test")
public class TestController {
    
    @Autowired
    private TestService testService;
    
    @GetMapping("/line-ids")
    public List<Object[]> getAllLineIds() {
        return testService.getAllLineIds();
    }
    
    @GetMapping("/check-train-data")
    public String checkTrainData() {
        testService.checkTrainData();
        return "Train data check completed. Check console for details.";
    }
}