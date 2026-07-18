package com.suvastra.ecommerce.email;

import com.suvastra.ecommerce.cms.EmailTemplate;
import com.suvastra.ecommerce.cms.EmailTemplateRepository;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Sends transactional emails by rendering a DB-backed {@link EmailTemplate} (see email_templates
 * table / seed.sql for the shipped templates: WELCOME_EMAIL, OTP_VERIFICATION, ORDER_CONFIRMATION,
 * ORDER_SHIPPED, PASSWORD_RESET) and substituting {{placeholder}} tokens.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("\\{\\{(\\w+)}}");

    private final JavaMailSender mailSender;
    private final EmailTemplateRepository emailTemplateRepository;

    @Value("${app.mail.from-address}")
    private String fromAddress;

    @Value("${app.mail.from-name}")
    private String fromName;

    @Async
    public void sendTemplatedEmail(String templateCode, String toAddress, Map<String, String> placeholders) {
        EmailTemplate template = emailTemplateRepository.findByCodeAndActiveTrue(templateCode)
                .orElse(null);
        if (template == null) {
            log.warn("Email template '{}' not found or inactive — skipping email to {}", templateCode, toAddress);
            return;
        }

        String subject = render(template.getSubject(), placeholders);
        String body = render(template.getBodyHtml(), placeholders);

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false, "UTF-8");
            helper.setFrom(fromAddress, fromName);
            helper.setTo(toAddress);
            helper.setSubject(subject);
            helper.setText(body, true);
            mailSender.send(message);
            log.info("Sent '{}' email to {}", templateCode, toAddress);
        } catch (Exception e) {
            log.error("Failed to send '{}' email to {}: {}", templateCode, toAddress, e.getMessage());
        }
    }

    private String render(String content, Map<String, String> placeholders) {
        Matcher matcher = PLACEHOLDER_PATTERN.matcher(content);
        StringBuilder result = new StringBuilder();
        while (matcher.find()) {
            String key = matcher.group(1);
            String value = placeholders.getOrDefault(key, "");
            matcher.appendReplacement(result, Matcher.quoteReplacement(value));
        }
        matcher.appendTail(result);
        return result.toString();
    }
}
