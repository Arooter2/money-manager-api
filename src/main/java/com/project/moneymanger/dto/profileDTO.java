package com.project.moneymanger.dto;

import jakarta.persistence.Column;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class profileDTO {
    private Long id;
    private String fullName;
    private String email;
    private String password;
    private String profileImageUrl;

    private LocalDateTime createdAt;

    private LocalDateTime updatesAt;
    private Boolean isActive;
    private String activationToken;

}
