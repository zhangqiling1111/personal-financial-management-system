package com.finance.application.service;

import com.finance.domain.model.Category;
import com.finance.domain.model.User;
import com.finance.domain.repository.CategoryRepository;
import com.finance.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 分类服务
 */
@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    /**
     * 创建分类
     */
    @Transactional
    public Category createCategory(Long userId, String name, Category.CategoryType type, 
                                   Long parentId, String icon, String remark) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        Category category = new Category();
        category.setName(name);
        category.setType(type);
        category.setIcon(icon);
        category.setRemark(remark);
        category.setUser(user);

        // 如果指定了父分类，设置父分类
        if (parentId != null) {
            Category parent = categoryRepository.findById(parentId)
                    .orElseThrow(() -> new RuntimeException("父分类不存在"));
            category.setParent(parent);
        }

        return categoryRepository.save(category);
    }

    /**
     * 更新分类
     */
    @Transactional
    public Category updateCategory(Long categoryId, String name, String icon, String remark) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("分类不存在"));

        if (name != null) {
            category.setName(name);
        }
        if (icon != null) {
            category.setIcon(icon);
        }
        if (remark != null) {
            category.setRemark(remark);
        }

        return categoryRepository.save(category);
    }

    /**
     * 删除分类
     */
    @Transactional
    public void deleteCategory(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("分类不存在"));
        categoryRepository.delete(category);
    }

    /**
     * 获取用户的所有分类
     */
    @Transactional(readOnly = true)
    public List<Category> getUserCategories(Long userId) {
        return categoryRepository.findByUserId(userId);
    }

    /**
     * 获取用户指定类型的分类
     */
    @Transactional(readOnly = true)
    public List<Category> getUserCategoriesByType(Long userId, Category.CategoryType type) {
        return categoryRepository.findByUserIdAndType(userId, type);
    }

    /**
     * 获取用户指定父分类下的子分类
     */
    @Transactional(readOnly = true)
    public List<Category> getUserSubCategories(Long userId, Long parentId) {
        return categoryRepository.findByUserIdAndParentId(userId, parentId);
    }

    /**
     * 获取分类详情
     */
    @Transactional(readOnly = true)
    public Category getCategory(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("分类不存在"));
    }
}
