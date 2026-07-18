package com.suvastra.ecommerce.banner.dto;

import com.suvastra.ecommerce.banner.BannerPosition;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class BannerRequest {

    @NotBlank(message = "Title is required")
    private String title;

    private String subtitle;

    @NotBlank(message = "Image URL is required")
    private String imageUrl;

    private String linkUrl;

    @NotNull(message = "Position is required")
    private BannerPosition position;

    private int displayOrder = 0;

    private boolean active = true;

    private LocalDateTime startDate;

    private LocalDateTime endDate;
}
