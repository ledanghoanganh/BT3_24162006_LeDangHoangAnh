package com.hoanganh.baitap3.controller;

import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

import com.hoanganh.baitap3.entity.Category;
import com.hoanganh.baitap3.service.FileStorageService;
import com.hoanganh.baitap3.service.ICategoryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class CategoryAdminController {

    private final ICategoryService cateService;
    private final FileStorageService fileStorageService;

    // Hiển thị danh sách có Tìm kiếm & Phân trang
    @RequestMapping({"/categories", "/category/list", "/categories/searchpaginated"})
    public String searchPaginated(
            ModelMap model,
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "page") Optional<Integer> page,
            @RequestParam(name = "size") Optional<Integer> size) {

        int currentPage = Math.max(page.orElse(1), 1);
        int pageSize = Math.max(size.orElse(3), 1);

        Pageable pageable = PageRequest.of(currentPage - 1, pageSize, Sort.by("categoryname"));
        Page<Category> resultPage;

        if (StringUtils.hasText(name)) {
            resultPage = cateService.findByNameContaining(name.trim(), pageable);
            model.addAttribute("name", name.trim());
        } else {
            resultPage = cateService.findAll(pageable);
        }

        int totalPages = resultPage.getTotalPages();
        if (totalPages > 0) {
            int start = Math.max(1, currentPage - 2);
            int end = Math.min(currentPage + 2, totalPages);
            if (totalPages > 5) {
                if (end == totalPages) {
                    start = Math.max(1, end - 4);
                } else if (start == 1) {
                    end = Math.min(totalPages, start + 4);
                }
            }
            List<Integer> pageNumbers = IntStream.rangeClosed(start, end).boxed().toList();
            model.addAttribute("pageNumbers", pageNumbers);
        }

        model.addAttribute("categoryPage", resultPage);
        model.addAttribute("listcate", resultPage.getContent());
        return "admin/category-list";
    }

    @GetMapping({"/category/add", "/categories/add"})
    public String addForm() {
        return "admin/category-add";
    }

    @PostMapping({"/category/insert", "/categories/insert"})
    public String insertCategory(
            @RequestParam(value = "categoryname", defaultValue = "") String categoryname,
            @RequestParam(value = "status", defaultValue = "1") int status,
            @RequestParam(value = "images", required = false) String imagesUrl,
            @RequestParam(value = "images1", required = false) MultipartFile imagesFile,
            ModelMap model,
            RedirectAttributes redirectAttributes) {
        String cleanName = categoryname.trim();
        if (cleanName.length() < 2 || cleanName.length() > 50) {
            model.addAttribute("error", "Tên danh mục phải từ 2 đến 50 ký tự");
            return "admin/category-add";
        }

        Category category = new Category();
        category.setCategoryname(cleanName);
        category.setStatus(status);

        try {
            if (imagesFile != null && !imagesFile.isEmpty()) {
                category.setImages(fileStorageService.storeFile(imagesFile, "", ".png"));
            } else if (StringUtils.hasText(imagesUrl)) {
                category.setImages(imagesUrl.trim());
            } else {
                category.setImages("avatar.png");
            }
        } catch (Exception e) {
            model.addAttribute("error", "Lỗi tải ảnh danh mục: " + e.getMessage());
            return "admin/category-add";
        }

        cateService.insert(category);
        redirectAttributes.addFlashAttribute("message", "Thêm danh mục '" + cleanName + "' thành công!");
        return "redirect:/admin/categories/searchpaginated";
    }

    @GetMapping({"/category/edit", "/categories/edit"})
    public String editByQuery(@RequestParam(value = "id", required = false) Integer id, ModelMap model) {
        if (id != null) {
            model.addAttribute("cate", cateService.findById(id));
        }
        return "admin/category-edit";
    }

    @GetMapping("/categories/edit/{id}")
    public String editByPath(@PathVariable("id") Integer id, ModelMap model) {
        model.addAttribute("cate", cateService.findById(id));
        return "admin/category-edit";
    }

    @PostMapping({"/category/update", "/categories/update"})
    public String updateCategory(
            @RequestParam("categoryid") int categoryid,
            @RequestParam(value = "categoryname", defaultValue = "") String categoryname,
            @RequestParam(value = "status", defaultValue = "1") int status,
            @RequestParam(value = "images", required = false) String imagesUrl,
            @RequestParam(value = "images1", required = false) MultipartFile imagesFile,
            ModelMap model,
            RedirectAttributes redirectAttributes) {
        Category category = cateService.findById(categoryid);
        if (category == null) {
            category = new Category();
            category.setCategoryid(categoryid);
        }
        String fileOld = (category.getImages() != null) ? category.getImages() : "avatar.png";
        String cleanName = categoryname.trim();
        category.setCategoryname(cleanName);
        category.setStatus(status);

        if (cleanName.length() < 2 || cleanName.length() > 50) {
            model.addAttribute("error", "Tên danh mục phải từ 2 đến 50 ký tự");
            model.addAttribute("cate", category);
            return "admin/category-edit";
        }

        try {
            if (imagesFile != null && !imagesFile.isEmpty()) {
                fileStorageService.deleteLocalFile(fileOld);
                category.setImages(fileStorageService.storeFile(imagesFile, "", ".png"));
            } else if (StringUtils.hasText(imagesUrl)) {
                category.setImages(imagesUrl.trim());
            } else {
                category.setImages(fileOld);
            }
        } catch (Exception e) {
            model.addAttribute("error", "Lỗi cập nhật ảnh: " + e.getMessage());
            model.addAttribute("cate", category);
            return "admin/category-edit";
        }

        cateService.update(category);
        redirectAttributes.addFlashAttribute("message", "Cập nhật danh mục thành công!");
        return "redirect:/admin/categories/searchpaginated";
    }

    @GetMapping({"/category/delete", "/categories/delete"})
    public String deleteByQuery(@RequestParam(value = "id", required = false) Integer id,
                                RedirectAttributes redirectAttributes) {
        if (id != null) {
            cateService.delete(id);
            redirectAttributes.addFlashAttribute("message", "Đã xóa danh mục #" + id);
        }
        return "redirect:/admin/categories/searchpaginated";
    }

    @GetMapping("/categories/delete/{id}")
    public String deleteByPath(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        cateService.delete(id);
        redirectAttributes.addFlashAttribute("message", "Đã xóa danh mục #" + id);
        return "redirect:/admin/categories/searchpaginated";
    }
}