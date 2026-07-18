package com.suvastra.ecommerce.catalog.category;

import com.suvastra.ecommerce.catalog.category.dto.CategoryRequest;
import com.suvastra.ecommerce.catalog.category.dto.CategoryResponse;
import com.suvastra.ecommerce.catalog.subcategory.Subcategory;
import com.suvastra.ecommerce.catalog.subcategory.SubcategoryMapper;
import com.suvastra.ecommerce.catalog.subcategory.SubcategoryRepository;
import com.suvastra.ecommerce.common.exception.ResourceNotFoundException;
import com.suvastra.ecommerce.common.util.SlugUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final SubcategoryRepository subcategoryRepository;
    private final CategoryMapper categoryMapper;
    private final SubcategoryMapper subcategoryMapper;

    /** Full category + subcategory tree, used by the storefront header mega-menu. */
    @Transactional(readOnly = true)
    public List<CategoryResponse> getMegaMenuTree() {
        return categoryRepository.findByActiveTrueOrderByDisplayOrderAsc().stream()
                .map(category -> {
                    CategoryResponse response = categoryMapper.toResponse(category);
                    List<Subcategory> subcategories =
                            subcategoryRepository.findByCategoryIdAndActiveTrueOrderByDisplayOrderAsc(category.getId());
                    response.setSubcategories(subcategories.stream().map(subcategoryMapper::toResponse).toList());
                    return response;
                })
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> listAllForAdmin() {
        return categoryRepository.findAllByOrderByDisplayOrderAsc().stream()
                .map(categoryMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse getBySlug(String slug) {
        return categoryMapper.toResponse(findBySlug(slug));
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        Category category = Category.builder()
                .name(request.getName())
                .slug(generateUniqueSlug(request.getName()))
                .description(request.getDescription())
                .imageUrl(request.getImageUrl())
                .icon(request.getIcon())
                .displayOrder(request.getDisplayOrder())
                .active(request.isActive())
                .build();
        return categoryMapper.toResponse(categoryRepository.save(category));
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = findById(id);
        if (!category.getName().equalsIgnoreCase(request.getName())) {
            category.setSlug(generateUniqueSlug(request.getName()));
        }
        category.setName(request.getName());
        category.setDescription(request.getDescription());
        category.setImageUrl(request.getImageUrl());
        category.setIcon(request.getIcon());
        category.setDisplayOrder(request.getDisplayOrder());
        category.setActive(request.isActive());
        return categoryMapper.toResponse(categoryRepository.save(category));
    }

    @Transactional
    public void delete(Long id) {
        categoryRepository.delete(findById(id));
    }

    private String generateUniqueSlug(String name) {
        String baseSlug = SlugUtil.toSlug(name);
        String candidate = baseSlug;
        int suffix = 1;
        while (categoryRepository.existsBySlug(candidate)) {
            candidate = SlugUtil.withSuffix(baseSlug, suffix++);
        }
        return candidate;
    }

    private Category findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Category", "id", id));
    }

    private Category findBySlug(String slug) {
        return categoryRepository.findBySlug(slug)
                .orElseThrow(() -> ResourceNotFoundException.of("Category", "slug", slug));
    }
}
