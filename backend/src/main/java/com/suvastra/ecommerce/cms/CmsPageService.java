package com.suvastra.ecommerce.cms;

import com.suvastra.ecommerce.cms.dto.CmsPageRequest;
import com.suvastra.ecommerce.cms.dto.CmsPageResponse;
import com.suvastra.ecommerce.common.exception.ConflictException;
import com.suvastra.ecommerce.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CmsPageService {

    private final CmsPageRepository cmsPageRepository;
    private final CmsMapper cmsMapper;

    @Transactional(readOnly = true)
    public CmsPageResponse getPublishedBySlug(String slug) {
        CmsPage page = cmsPageRepository.findBySlugAndPublishedTrue(slug)
                .orElseThrow(() -> ResourceNotFoundException.of("Page", "slug", slug));
        return cmsMapper.toResponse(page);
    }

    @Transactional(readOnly = true)
    public List<CmsPageResponse> listAllForAdmin() {
        return cmsPageRepository.findAll().stream().map(cmsMapper::toResponse).toList();
    }

    @Transactional
    public CmsPageResponse create(CmsPageRequest request) {
        if (cmsPageRepository.existsBySlug(request.getSlug())) {
            throw new ConflictException("A page with this slug already exists");
        }
        CmsPage page = CmsPage.builder()
                .slug(request.getSlug())
                .title(request.getTitle())
                .content(request.getContent())
                .metaTitle(request.getMetaTitle())
                .metaDescription(request.getMetaDescription())
                .published(request.isPublished())
                .build();
        return cmsMapper.toResponse(cmsPageRepository.save(page));
    }

    @Transactional
    public CmsPageResponse update(Long id, CmsPageRequest request) {
        CmsPage page = findById(id);
        if (!page.getSlug().equals(request.getSlug()) && cmsPageRepository.existsBySlug(request.getSlug())) {
            throw new ConflictException("A page with this slug already exists");
        }
        page.setSlug(request.getSlug());
        page.setTitle(request.getTitle());
        page.setContent(request.getContent());
        page.setMetaTitle(request.getMetaTitle());
        page.setMetaDescription(request.getMetaDescription());
        page.setPublished(request.isPublished());
        return cmsMapper.toResponse(cmsPageRepository.save(page));
    }

    @Transactional
    public void delete(Long id) {
        cmsPageRepository.delete(findById(id));
    }

    private CmsPage findById(Long id) {
        return cmsPageRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Page", "id", id));
    }
}
