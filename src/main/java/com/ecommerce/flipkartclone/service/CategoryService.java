package com.ecommerce.flipkartclone.service;

import com.ecommerce.flipkartclone.entity.Category;
import java.util.List;

public interface CategoryService {
    Category createCategory(String name, String description);
    Category getCategoryById(Long id);
    List<Category> getAllCategories();
    void deleteCategory(Long id);
}
