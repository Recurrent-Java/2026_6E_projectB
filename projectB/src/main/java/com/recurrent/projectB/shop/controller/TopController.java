package com.recurrent.projectB.shop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.recurrent.projectB.service.AreaService;
import com.recurrent.projectB.service.TopService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class TopController {

    private final TopService topService;
    private final AreaService areaService;

    /** トップページ */
    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("regionCounts", areaService.countByRegion());
        model.addAttribute("ranking", topService.findRanking());
        model.addAttribute("newArrivals", topService.findNewArrivals());
        model.addAttribute("recommended", topService.findRecommended());
        return "shop/top/index";
    }
}
