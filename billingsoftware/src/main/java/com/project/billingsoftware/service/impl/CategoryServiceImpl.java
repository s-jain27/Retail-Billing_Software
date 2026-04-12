
package com.project.billingsoftware.service.impl;

import com.project.billingsoftware.entity.CategoryEntity;
import com.project.billingsoftware.io.CategoryRequest;
import com.project.billingsoftware.io.CategoryResponse;
import com.project.billingsoftware.repository.CategoryRepository;
import com.project.billingsoftware.repository.ItemRepository;
import com.project.billingsoftware.service.CategoryService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final ItemRepository itemRepository;

    @Override
    public CategoryResponse add(CategoryRequest request) {
        // 1. Request se entity banao (isme imgUrl bhi set ho jayega)
        CategoryEntity newCategory = convertToEntity(request);

        // 2. Database mein save karo
        CategoryEntity savedCategory = categoryRepository.save(newCategory);

        // 3. Response wapas bhej do
        return convertToResponse(savedCategory);
    }

    @Override
    public List<CategoryResponse> read() {
        return categoryRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void delete(String categoryId) {
        CategoryEntity existingCategory = categoryRepository.findByCategoryId(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found: " + categoryId));

        // Local folder se delete karne ka logic hata diya kyunki photo ab Cloudinary par hai.
        // Direct database se category delete kar do:
        categoryRepository.delete(existingCategory);
    }

    private CategoryResponse convertToResponse(CategoryEntity newCategory) {
        Integer itemsCount = itemRepository.countByCategoryId(newCategory.getId());
        return CategoryResponse.builder()
                .categoryId(newCategory.getCategoryId())
                .name(newCategory.getName())
                .description(newCategory.getDescription())
                .bgColor(newCategory.getBgColor())
                .imgUrl(newCategory.getImgUrl())
                .createdAt(newCategory.getCreatedAt())
                .updatedAt(newCategory.getUpdatedAt())
                .items(itemsCount)
                .build();
    }

    private CategoryEntity convertToEntity(CategoryRequest request) {
        return CategoryEntity.builder()
                .categoryId(UUID.randomUUID().toString())
                .name(request.getName())
                .description(request.getDescription())
                .bgColor(request.getBgColor())
                .imgUrl(request.getImgUrl()) // 👈 Ye sabse important addition hai! Frontend ka URL yahan set hoga
                .build();
    }
}
