package com.suvastra.ecommerce.cms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsPageResponse {
    private Long id;
    private String slug;
    private String title;
    private String content;
    private String metaTitle;
    private String metaDescription;
    private boolean published;
}
