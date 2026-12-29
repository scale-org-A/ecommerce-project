package com.ecommerce.backend.application.service.impl;

import com.ecommerce.backend.application.dto.response.CategoryDTO;
import com.ecommerce.backend.application.exception.BadRequestException;
import com.ecommerce.backend.application.exception.ResourceNotFoundException;
import com.ecommerce.backend.application.service.CategoryService;
import com.ecommerce.backend.application.service.MapperService;
import com.ecommerce.backend.domain.entity.Category;
import com.ecommerce.backend.infrastructure.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final MapperService mapperService;

    @Override
    public List<CategoryDTO> getAllCategories() {
        return categoryRepository.findAll()
                .stream()
                .map(mapperService::toCategoryDTO)
                .collect(Collectors.toList());
    }

    @Override
    public CategoryDTO getCategoryById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kategori bulunamadı: " + id));
        return mapperService.toCategoryDTO(category);
    }

    @Override
    public CategoryDTO createCategory(String name, String slug, Long parentId) {
        if (categoryRepository.existsBySlug(slug)) {
            throw new BadRequestException("Bu slug zaten kullanımda: " + slug);
        }
        Category category = new Category();
        category.setName(name);
        category.setSlug(slug);
        if (parentId != null) {
            Category parent = categoryRepository.findById(parentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Üst kategori bulunamadı: " + parentId));
            category.setParent(parent);
        }
        return mapperService.toCategoryDTO(categoryRepository.save(category));
    }

    @Override
    public CategoryDTO updateCategory(Long id, String name, String slug, Long parentId) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kategori bulunamadı: " + id));
        category.setName(name);
        category.setSlug(slug);
        if (parentId != null) {
            Category parent = categoryRepository.findById(parentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Üst kategori bulunamadı: " + parentId));
            category.setParent(parent);
        } else {
            category.setParent(null);
        }
        return mapperService.toCategoryDTO(categoryRepository.save(category));
    }

    @Override
    public void deleteCategory(Long id) {
        categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kategori bulunamadı: " + id));
        categoryRepository.deleteById(id);
    }
}