package com.hoanganh.baitap3.controller;

import com.hoanganh.baitap3.entity.Category;
import com.hoanganh.baitap3.service.ICategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class FeaturePlaceholderController {

    private final ICategoryService categoryService;

    @RequestMapping({"/products", "/category/products", "/product/list"})
    public String productPlaceholder(
            @RequestParam(value = "id", required = false) Integer id,
            @RequestParam(value = "name", required = false) String name,
            Model model) {
        String categoryName = name;
        if (id != null) {
            Category cate = categoryService.findById(id);
            if (cate != null) {
                categoryName = cate.getCategoryname();
            }
        }
        if (categoryName == null || categoryName.isBlank()) {
            categoryName = "Sản phẩm";
        }
        model.addAttribute("categoryName", categoryName);
        return "under-development";
    }

    @RequestMapping("/admin/dashboard")
    public String adminDashboard(Model model) {
        model.addAttribute("featureTitle", "Dashboard - Bảng điều khiển");
        model.addAttribute("activeMenu", "dashboard");
        return "admin/under-development";
    }

    @RequestMapping("/admin/products")
    public String adminProducts(Model model) {
        model.addAttribute("featureTitle", "Quản lý sản phẩm");
        model.addAttribute("activeMenu", "products");
        return "admin/under-development";
    }
}
