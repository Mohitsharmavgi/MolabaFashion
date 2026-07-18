package com.suvastra.ecommerce.cms;

import com.suvastra.ecommerce.cms.dto.EmailTemplateRequest;
import com.suvastra.ecommerce.cms.dto.EmailTemplateResponse;
import com.suvastra.ecommerce.common.exception.ConflictException;
import com.suvastra.ecommerce.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmailTemplateService {

    private final EmailTemplateRepository emailTemplateRepository;
    private final CmsMapper cmsMapper;

    @Transactional(readOnly = true)
    public List<EmailTemplateResponse> listAll() {
        return emailTemplateRepository.findAll().stream().map(cmsMapper::toResponse).toList();
    }

    @Transactional
    public EmailTemplateResponse create(EmailTemplateRequest request) {
        if (emailTemplateRepository.findByCodeAndActiveTrue(request.getCode()).isPresent()) {
            throw new ConflictException("An active template with this code already exists");
        }
        EmailTemplate template = EmailTemplate.builder()
                .code(request.getCode())
                .subject(request.getSubject())
                .bodyHtml(request.getBodyHtml())
                .active(request.isActive())
                .build();
        return cmsMapper.toResponse(emailTemplateRepository.save(template));
    }

    @Transactional
    public EmailTemplateResponse update(Long id, EmailTemplateRequest request) {
        EmailTemplate template = findById(id);
        template.setCode(request.getCode());
        template.setSubject(request.getSubject());
        template.setBodyHtml(request.getBodyHtml());
        template.setActive(request.isActive());
        return cmsMapper.toResponse(emailTemplateRepository.save(template));
    }

    @Transactional
    public void delete(Long id) {
        emailTemplateRepository.delete(findById(id));
    }

    private EmailTemplate findById(Long id) {
        return emailTemplateRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("EmailTemplate", "id", id));
    }
}
