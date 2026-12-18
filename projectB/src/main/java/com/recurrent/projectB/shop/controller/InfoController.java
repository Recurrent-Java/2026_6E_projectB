package com.recurrent.projectB.shop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InfoController {

    // ご利用ガイドを表示する
    @GetMapping("/guide")
    public String showGuide() {

        return "shop/info/guide";
    }

    // よくあるお問い合わせを表示する
    @GetMapping("/faq")
    public String showFaq() {

        return "shop/info/faq";
    }

    // 利用規約を表示する
    @GetMapping("/terms")
    public String showTerms() {

        return "shop/info/terms";
    }

    // プライバシーポリシーを表示する
    @GetMapping("/privacy")
    public String showPrivacy() {

        return "shop/info/privacy";
    }

    // 特定商取引法に基づく表記を表示する
    @GetMapping("/law")
    public String showLaw() {

        return "shop/info/law";
    }
}