package com.smartstore.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.smartstore.enums.Role;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserResponse {
    private Long id;
    private String name;
    private String email;
    private String phone;
    private Set<Role> roles;
    private boolean enabled;
    private LocalDateTime createdAt;
}
