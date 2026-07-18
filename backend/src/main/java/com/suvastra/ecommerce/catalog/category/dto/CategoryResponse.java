package com.suvastra.ecommerce.catalog.category.dto;

import com.suvastra.ecommerce.catalog.subcategory.dto.SubcategoryResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoryResponse {
    private Long id;
    private String name;
    private String slug;
    private String description;
    private String imageUrl;
    private String icon;
    private int displayOrder;
    private boolean active;
    /** Populated for the mega-menu / storefront tree endpoint; omitted from flat admin listings. */
    private List<SubcategoryResponse> subcategories;
}
