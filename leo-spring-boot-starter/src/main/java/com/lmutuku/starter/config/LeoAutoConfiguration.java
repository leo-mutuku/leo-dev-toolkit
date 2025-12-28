package com.lmutuku.starter.config;

import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.util.Optional;

/**
 * Auto-configuration for Leo Dev Toolkit.
 * Enables JPA auditing and configures ModelMapper.
 */
@AutoConfiguration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
@ComponentScan(basePackages = "com.lmutuku.starter")
public class LeoAutoConfiguration {

    /**
     * Configure ModelMapper bean for entity-DTO conversion
     */
    @Bean
    public ModelMapper modelMapper() {
        ModelMapper mapper = new ModelMapper();
        mapper.getConfiguration()
                .setMatchingStrategy(MatchingStrategies.STRICT)
                .setSkipNullEnabled(true) // Useful for partial updates
                .setAmbiguityIgnored(false);
        return mapper;
    }

    /**
     * Default auditor provider - returns "system" as the auditor.
     * Users can override this bean to integrate with Spring Security.
     */
    @Bean
    public AuditorAware<String> auditorProvider() {
        return () -> Optional.of("system");
    }
}
