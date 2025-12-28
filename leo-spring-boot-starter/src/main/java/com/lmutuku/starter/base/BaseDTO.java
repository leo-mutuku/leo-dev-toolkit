package com.lmutuku.starter.base;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * Base DTO class providing common fields for all DTOs.
 * Includes id and audit fields that are exposed to API consumers.
 */
@Data
public abstract class BaseDTO {

    private Long id;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;
}
