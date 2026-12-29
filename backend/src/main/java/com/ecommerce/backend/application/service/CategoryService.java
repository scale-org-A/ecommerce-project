package com.ecommerce.backend.application.service;

import com.ecommerce.backend.application.dto.response.CategoryDTO;
import java.util.List;

public interface CategoryService {
    List<CategoryDTO> getAllCategories();
    CategoryDTO getCategoryById(Long id);
    CategoryDTO createCategory(String name, String slug, Long parentId);
    CategoryDTO updateCategory(Long id, String name, String slug, Long parentId);
    void deleteCategory(Long id);
}