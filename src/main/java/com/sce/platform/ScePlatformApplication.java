package com.sce.platform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import com.sce.platform.users.config.BootstrapAdminProperties;

@EnableJpaAuditing
@SpringBootApplication
@EnableConfigurationProperties(BootstrapAdminProperties.class)
public class ScePlatformApplication {
    public static void main(String[] args) {
        SpringApplication.run(ScePlatformApplication.class, args);
    }


}
