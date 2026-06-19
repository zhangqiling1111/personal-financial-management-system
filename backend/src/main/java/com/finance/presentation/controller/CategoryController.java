package com.finance.presentation.controller;

import com.finance.application.service.CategoryService;
import com.finance.domain.model.Category;
import com.finance.infrastructure.util.AuthUtil;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 分类控制器
 */
@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService categoryService;
    private final AuthUtil authUtil;

    @PostMapping
    public ResponseEntity<?> createCategory(@RequestBody CreateCategoryRequest request) {
        try {
            // 验证用户权限
            if (!authUtil.hasAccessToUser(request.getUserId())) {
                return ResponseEntity.status(403).body("无权限为其他用户创建分类");
            }
            Category category = categoryService.createCategory(
                    request.getUserId(),
                    request.getName(),
                    Category.CategoryType.valueOf(request.getType()),
                    request.getParentId(),
                    request.getIcon(),
                    request.getRemark()
            );
            return ResponseEntity.ok(category);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getUserCategories(@PathVariable Long userId) {
        // 验证用户权限
        if (!authUtil.hasAccessToUser(userId)) {
            return ResponseEntity.status(403).body("无权限查看其他用户的分类");
        }
        return ResponseEntity.ok(categoryService.getUserCategories(userId));
    }

    @GetMapping("/user/{userId}/type/{type}")
    public ResponseEntity<?> getUserCategoriesByType(@PathVariable Long userId, @PathVariable String type) {
        // 验证用户权限
        if (!authUtil.hasAccessToUser(userId)) {
            return ResponseEntity.status(403).body("无权限查看其他用户的分类");
        }
        try {
            return ResponseEntity.ok(categoryService.getUserCategoriesByType(userId, 
                    Category.CategoryType.valueOf(type)));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/user/{userId}/parent/{parentId}")
    public ResponseEntity<?> getUserSubCategories(@PathVariable Long userId, @PathVariable Long parentId) {
        // 验证用户权限
        if (!authUtil.hasAccessToUser(userId)) {
            return ResponseEntity.status(403).body("无权限查看其他用户的分类");
        }
        return ResponseEntity.ok(categoryService.getUserSubCategories(userId, parentId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getCategory(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(categoryService.getCategory(id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateCategory(@PathVariable Long id, @RequestBody UpdateCategoryRequest request) {
        try {
            Category category = categoryService.updateCategory(id, request.getName(), 
                    request.getIcon(), request.getRemark());
            return ResponseEntity.ok(category);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCategory(@PathVariable Long id) {
        try {
            categoryService.deleteCategory(id);
            return ResponseEntity.ok().body("删除成功");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Data
    static class CreateCategoryRequest {
        private Long userId;
        private String name;
        private String type;
        private Long parentId;
        private String icon;
        private String remark;
    }

    @Data
    static class UpdateCategoryRequest {
        private String name;
        private String icon;
        private String remark;
    }
}
