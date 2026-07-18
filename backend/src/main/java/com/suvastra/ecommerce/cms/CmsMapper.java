package com.suvastra.ecommerce.cms;

import com.suvastra.ecommerce.cms.dto.CmsPageResponse;
import com.suvastra.ecommerce.cms.dto.EmailTemplateResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CmsMapper {
    CmsPageResponse toResponse(CmsPage page);

    EmailTemplateResponse toResponse(EmailTemplate template);
}
