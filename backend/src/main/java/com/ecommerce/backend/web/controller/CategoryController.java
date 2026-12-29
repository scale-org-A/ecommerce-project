package com.ecommerce.backend.web.controller;

import com.ecommerce.backend.application.dto.response.CategoryDTO;
import com.ecommerce.backend.application.service.CategoryService;
import com.ecommerce.backend.application.service.MapperService;
import com.ecommerce.backend.domain.entity.Category;
import com.ecommerce.backend.infrastructure.repository.CategoryRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Individual", description = "Herkese açık ve Individual endpointler")
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;
    private final CategoryRepository categoryRepository;
    private final MapperService mapperService;

    @Operation(summary = "Tüm kategorileri listele")
    @GetMapping
    public ResponseEntity<List<CategoryDTO>> getAllCategories() {
        return ResponseEntity.ok(categoryService.getAllCategories());
    }

    @Operation(summary = "Kategori ağacını getir (hierarchical)")
    @GetMapping("/tree")
    public ResponseEntity<List<CategoryDTO>> getCategoryTree() {
        List<Category> roots = categoryRepository.findAllRootCategories();
        List<CategoryDTO> tree = roots.stream().map(root -> {
            CategoryDTO dto = mapperService.toCategoryDTO(root);
            List<CategoryDTO> children = categoryRepository.findByParentId(root.getId())
                    .stream().map(mapperService::toCategoryDTO).collect(java.util.stream.Collectors.toList());
            dto.setChildren(children);
            return dto;
        }).collect(java.util.stream.Collectors.toList());
        return ResponseEntity.ok(tree);
    }

    @Operation(summary = "Kategori detayı getir")
    @GetMapping("/{id}")
    public ResponseEntity<CategoryDTO> getCategory(@PathVariable Long id) {
        return ResponseEntity.ok(categoryService.getCategoryById(id));
    }

    @Operation(summary = "Yeni kategori oluştur", description = "Sadece ADMIN rolü")
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CategoryDTO> createCategory(
            @RequestParam String name,
            @RequestParam String slug,
            @RequestParam(required = false) Long parentId) {
        return ResponseEntity.ok(categoryService.createCategory(name, slug, parentId));
    }

    @Operation(summary = "Kategori güncelle", description = "Sadece ADMIN rolü")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CategoryDTO> updateCategory(
            @PathVariable Long id,
            @RequestParam String name,
            @RequestParam String slug,
            @RequestParam(required = false) Long parentId) {
        return ResponseEntity.ok(categoryService.updateCategory(id, name, slug, parentId));
    }

    @Operation(summary = "Kategori sil", description = "Sadece ADMIN rolü")
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
}