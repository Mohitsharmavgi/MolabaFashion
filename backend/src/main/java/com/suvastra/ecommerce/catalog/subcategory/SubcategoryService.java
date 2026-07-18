package com.suvastra.ecommerce.catalog.subcategory;

import com.suvastra.ecommerce.catalog.category.Category;
import com.suvastra.ecommerce.catalog.category.CategoryRepository;
import com.suvastra.ecommerce.catalog.subcategory.dto.SubcategoryRequest;
import com.suvastra.ecommerce.catalog.subcategory.dto.SubcategoryResponse;
import com.suvastra.ecommerce.common.exception.ResourceNotFoundException;
import com.suvastra.ecommerce.common.util.SlugUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SubcategoryService {

    private final SubcategoryRepository subcategoryRepository;
    private final CategoryRepository categoryRepository;
    private final SubcategoryMapper subcategoryMapper;

    @Transactional(readOnly = true)
    public List<SubcategoryResponse> listByCategory(Long categoryId, boolean activeOnly) {
        List<Subcategory> subcategories = activeOnly
                ? subcategoryRepository.findByCategoryIdAndActiveTrueOrderByDisplayOrderAsc(categoryId)
                : subcategoryRepository.findByCategoryIdOrderByDisplayOrderAsc(categoryId);
        return subcategories.stream().map(subcategoryMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public SubcategoryResponse getBySlug(String slug) {
        return subcategoryMapper.toResponse(findBySlug(slug));
    }

    @Transactional
    public SubcategoryResponse create(SubcategoryRequest request) {
        Category category = findCategory(request.getCategoryId());
        Subcategory subcategory = Subcategory.builder()
                .category(category)
                .name(request.getName())
                .slug(generateUniqueSlug(request.getName()))
                .description(request.getDescription())
                .imageUrl(request.getImageUrl())
                .displayOrder(request.getDisplayOrder())
                .active(request.isActive())
                .build();
        return subcategoryMapper.toResponse(subcategoryRepository.save(subcategory));
    }

    @Transactional
    public SubcategoryResponse update(Long id, SubcategoryRequest request) {
        Subcategory subcategory = findById(id);
        Category category = findCategory(request.getCategoryId());

        if (!subcategory.getName().equalsIgnoreCase(request.getName())) {
            subcategory.setSlug(generateUniqueSlug(request.getName()));
        }
        subcategory.setCategory(category);
        subcategory.setName(request.getName());
        subcategory.setDescription(request.getDescription());
        subcategory.setImageUrl(request.getImageUrl());
        subcategory.setDisplayOrder(request.getDisplayOrder());
        subcategory.setActive(request.isActive());
        return subcategoryMapper.toResponse(subcategoryRepository.save(subcategory));
    }

    @Transactional
    public void delete(Long id) {
        subcategoryRepository.delete(findById(id));
    }

    private String generateUniqueSlug(String name) {
        String baseSlug = SlugUtil.toSlug(name);
        String candidate = baseSlug;
        int suffix = 1;
        while (subcategoryRepository.existsBySlug(candidate)) {
            candidate = SlugUtil.withSuffix(baseSlug, suffix++);
        }
        return candidate;
    }

    private Subcategory findById(Long id) {
        return subcategoryRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Subcategory", "id", id));
    }

    private Subcategory findBySlug(String slug) {
        return subcategoryRepository.findBySlug(slug)
                .orElseThrow(() -> ResourceNotFoundException.of("Subcategory", "slug", slug));
    }

    private Category findCategory(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> ResourceNotFoundException.of("Category", "id", categoryId));
    }
}
