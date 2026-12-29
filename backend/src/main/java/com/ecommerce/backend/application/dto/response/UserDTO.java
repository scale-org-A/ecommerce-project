package com.ecommerce.backend.application.dto.response;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserDTO {
    private Long id;
    private String email;
    private String role;
    private String gender;

    private String firstName;

    private String lastName;

    private String phone;
    private String address;
    private String city;
    private String country;

    private LocalDateTime createdAt;

    private Integer totalOrders;
    private Double totalSpent;
    private String lastOrderDate;
    private String membershipType;
}
