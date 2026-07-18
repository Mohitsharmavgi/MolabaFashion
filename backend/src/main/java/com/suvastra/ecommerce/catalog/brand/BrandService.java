package com.suvastra.ecommerce.catalog.brand;

import com.suvastra.ecommerce.catalog.brand.dto.BrandRequest;
import com.suvastra.ecommerce.catalog.brand.dto.BrandResponse;
import com.suvastra.ecommerce.common.dto.PageResponse;
import com.suvastra.ecommerce.common.exception.ResourceNotFoundException;
import com.suvastra.ecommerce.common.util.SlugUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BrandService {

    private final BrandRepository brandRepository;
    private final BrandMapper brandMapper;

    @Transactional(readOnly = true)
    public PageResponse<BrandResponse> search(String keyword, boolean activeOnly, Pageable pageable) {
        String term = keyword == null ? "" : keyword;
        Page<Brand> page = activeOnly
                ? brandRepository.findByActiveTrueAndNameContainingIgnoreCase(term, pageable)
                : brandRepository.findByNameContainingIgnoreCase(term, pageable);
        return PageResponse.from(page, page.getContent().stream().map(brandMapper::toResponse).toList());
    }

    @Transactional(readOnly = true)
    public BrandResponse getBySlug(String slug) {
        return brandMapper.toResponse(findBySlug(slug));
    }

    @Transactional
    public BrandResponse create(BrandRequest request) {
        Brand brand = Brand.builder()
                .name(request.getName())
                .slug(generateUniqueSlug(request.getName()))
                .logoUrl(request.getLogoUrl())
                .description(request.getDescription())
                .active(request.isActive())
                .build();
        return brandMapper.toResponse(brandRepository.save(brand));
    }

    @Transactional
    public BrandResponse update(Long id, BrandRequest request) {
        Brand brand = findById(id);
        if (!brand.getName().equalsIgnoreCase(request.getName())) {
            brand.setSlug(generateUniqueSlug(request.getName()));
        }
        brand.setName(request.getName());
        brand.setLogoUrl(request.getLogoUrl());
        brand.setDescription(request.getDescription());
        brand.setActive(request.isActive());
        return brandMapper.toResponse(brandRepository.save(brand));
    }

    @Transactional
    public void delete(Long id) {
        Brand brand = findById(id);
        brandRepository.delete(brand);
    }

    private String generateUniqueSlug(String name) {
        String baseSlug = SlugUtil.toSlug(name);
        String candidate = baseSlug;
        int suffix = 1;
        while (brandRepository.existsBySlug(candidate)) {
            candidate = SlugUtil.withSuffix(baseSlug, suffix++);
        }
        return candidate;
    }

    private Brand findById(Long id) {
        return brandRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Brand", "id", id));
    }

    private Brand findBySlug(String slug) {
        return brandRepository.findBySlug(slug)
                .orElseThrow(() -> ResourceNotFoundException.of("Brand", "slug", slug));
    }
}
