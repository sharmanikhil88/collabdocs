package com.nikhil.collabdocs.dto;



import com.nikhil.collabdocs.entity.PermissionType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ShareDocumentRequest {

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String userEmail;

    @NotNull(message = "Permission type is required")
    private PermissionType permissionType;
}