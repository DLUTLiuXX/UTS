package com.crsc.uts.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;

/**
 * @author chenliangming
 * @description
 */
@RestController
@RequestMapping("/version")
public class VersionController {
    @GetMapping
    public Object getVersion(){
        HashMap<String, String> result = new HashMap<>();
        result.put("version","1.0.3");
        return result;
    }
}
