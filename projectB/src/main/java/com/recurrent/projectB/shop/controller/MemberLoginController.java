package com.recurrent.projectB.shop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MemberLoginController {

    @GetMapping("/login")
    public String login() {
        return "shop/login"; 
    }
}