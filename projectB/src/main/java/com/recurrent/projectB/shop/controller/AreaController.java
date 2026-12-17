package com.recurrent.projectB.shop.controller;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

import com.recurrent.projectB.service.AreaService;
import com.recurrent.projectB.service.AreaService.RegionItem;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class AreaController {

    private final AreaService areaService;

    /** 地方の指定がないときは、トップページの日本地図へ */
    @GetMapping("/area")
    public String index() {
        return "redirect:/#top-map";
    }

    /** 地域ページ（地方を選んだあと、都道府県を選ぶ） */
    @GetMapping("/area/{regionId}")
    public String region(@PathVariable Integer regionId, Model model) {
        RegionItem region = areaService.findRegion(regionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        model.addAttribute("region", region);
        model.addAttribute("prefectures", areaService.findPrefectures(regionId));
        model.addAttribute("regions", areaService.findRegions());
        model.addAttribute("regionCounts", areaService.countByRegion());
        return "shop/area/region";
    }
}
