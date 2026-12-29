package com.ecommerce.backend.application.dto.response;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class StoreDTO {
    private Long id;
    private String name;
    private String status;
    private Long ownerId;
    private String ownerEmail;
    private LocalDateTime createdAt;
}
