package com.demo.secureapi.controllers;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/greeting")
public class GreetController {

    @GetMapping("/public")
    String getGreetings() {
        return "Welcome";
    }

    @GetMapping("/secure")
    String getSecureGreetings() {
        return "Secure Endpoint";
    }

}
