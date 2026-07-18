package com.suvastra.ecommerce.banner;

import com.suvastra.ecommerce.banner.dto.BannerRequest;
import com.suvastra.ecommerce.banner.dto.BannerResponse;
import com.suvastra.ecommerce.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BannerService {

    private final BannerRepository bannerRepository;
    private final BannerMapper bannerMapper;

    @Transactional(readOnly = true)
    public List<BannerResponse> listActiveByPosition(BannerPosition position) {
        LocalDateTime now = LocalDateTime.now();
        return bannerRepository.findByPositionAndActiveTrueOrderByDisplayOrderAsc(position).stream()
                .filter(b -> (b.getStartDate() == null || !b.getStartDate().isAfter(now))
                        && (b.getEndDate() == null || !b.getEndDate().isBefore(now)))
                .map(bannerMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BannerResponse> listAllForAdmin() {
        return bannerRepository.findAllByOrderByPositionAscDisplayOrderAsc().stream()
                .map(bannerMapper::toResponse)
                .toList();
    }

    @Transactional
    public BannerResponse create(BannerRequest request) {
        Banner banner = Banner.builder()
                .title(request.getTitle())
                .subtitle(request.getSubtitle())
                .imageUrl(request.getImageUrl())
                .linkUrl(request.getLinkUrl())
                .position(request.getPosition())
                .displayOrder(request.getDisplayOrder())
                .active(request.isActive())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .build();
        return bannerMapper.toResponse(bannerRepository.save(banner));
    }

    @Transactional
    public BannerResponse update(Long id, BannerRequest request) {
        Banner banner = findById(id);
        banner.setTitle(request.getTitle());
        banner.setSubtitle(request.getSubtitle());
        banner.setImageUrl(request.getImageUrl());
        banner.setLinkUrl(request.getLinkUrl());
        banner.setPosition(request.getPosition());
        banner.setDisplayOrder(request.getDisplayOrder());
        banner.setActive(request.isActive());
        banner.setStartDate(request.getStartDate());
        banner.setEndDate(request.getEndDate());
        return bannerMapper.toResponse(bannerRepository.save(banner));
    }

    @Transactional
    public void delete(Long id) {
        bannerRepository.delete(findById(id));
    }

    private Banner findById(Long id) {
        return bannerRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Banner", "id", id));
    }
}
