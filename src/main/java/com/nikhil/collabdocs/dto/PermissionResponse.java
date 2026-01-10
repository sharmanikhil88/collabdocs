package com.nikhil.collabdocs.dto;



import com.nikhil.collabdocs.entity.PermissionType;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PermissionResponse {
    private Long id;
    private Long userId;
    private String username;
    private String email;
    private PermissionType permissionType;
    private LocalDateTime grantedAt;
    private String grantedBy;
}