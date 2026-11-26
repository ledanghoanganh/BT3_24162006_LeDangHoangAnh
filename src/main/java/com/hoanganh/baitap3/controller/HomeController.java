package com.hoanganh.baitap3.controller;

import java.util.List;

import com.hoanganh.baitap3.entity.Category;
import com.hoanganh.baitap3.service.ICategoryService;
import com.hoanganh.baitap3.service.IVideoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final ICategoryService categoryService;
    private final IVideoService videoService;

    @RequestMapping(value = {"/", "/home"}, method = {RequestMethod.GET, RequestMethod.POST})
    public String home(@RequestParam(value = "search", required = false) String search, Model model) {
        List<Category> list = (search != null && !search.isBlank())
                ? categoryService.searchByName(search.trim())
                : categoryService.findAll();

        model.addAttribute("listcate", list);
        model.addAttribute("searchKeyword", search);
        model.addAttribute("latestVideos", videoService.findTop10Latest());
        return "home";
    }

    @RequestMapping(value = {"/admin/home", "/manager/home"}, method = {RequestMethod.GET, RequestMethod.POST})
    public String adminHome() {
        return "redirect:/admin/categories";
    }
}