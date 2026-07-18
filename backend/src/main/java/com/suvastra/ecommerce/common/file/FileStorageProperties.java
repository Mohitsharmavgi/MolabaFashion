package com.suvastra.ecommerce.common.file;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.uploads")
public class FileStorageProperties {
    private String directory;
    private String baseUrl;
}
