package com.nikhil.collabdocs.controller;



import com.nikhil.collabdocs.dto.DocumentRequest;
import com.nikhil.collabdocs.dto.DocumentResponse;
import com.nikhil.collabdocs.service.DocumentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

        import java.util.List;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;
    @PostMapping("/{id}/share")
    public ResponseEntity<PermissionResponse> shareDocument(
            @PathVariable Long id,
            @Valid @RequestBody ShareDocumentRequest request,
            Authentication authentication) {

        Long userId = getCurrentUserId(authentication);
        PermissionResponse response = documentService.shareDocument(id, request, userId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/permissions")
    public ResponseEntity<List<PermissionResponse>> getDocumentPermissions(
            @PathVariable Long id,
            Authentication authentication) {

        Long userId = getCurrentUserId(authentication);
        List<PermissionResponse> permissions = documentService.getDocumentPermissions(id, userId);
        return ResponseEntity.ok(permissions);
    }

    @DeleteMapping("/{documentId}/permissions/{userId}")
    public ResponseEntity<Void> revokePermission(
            @PathVariable Long documentId,
            @PathVariable Long userId,
            Authentication authentication) {

        Long currentUserId = getCurrentUserId(authentication);
        documentService.revokePermission(documentId, userId, currentUserId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/shared")
    public ResponseEntity<List<DocumentResponse>> getSharedDocuments(Authentication authentication) {
        Long userId = getCurrentUserId(authentication);
        List<DocumentResponse> documents = documentService.getSharedDocuments(userId);
        return ResponseEntity.ok(documents);
    }

    @PostMapping
    public ResponseEntity<DocumentResponse> createDocument(
            @Valid @RequestBody DocumentRequest request,
            @RequestHeader("X-User-Id") Long userId) { // Temporary auth

        DocumentResponse response = documentService.createDocument(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DocumentResponse> getDocument(@PathVariable Long id) {
        DocumentResponse response = documentService.getDocument(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<DocumentResponse>> getUserDocuments(@PathVariable Long userId) {
        List<DocumentResponse> documents = documentService.getUserDocuments(userId);
        return ResponseEntity.ok(documents);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DocumentResponse> updateDocument(
            @PathVariable Long id,
            @Valid @RequestBody DocumentRequest request,
            @RequestHeader("X-User-Id") Long userId) {

        DocumentResponse response = documentService.updateDocument(id, request, userId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDocument(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long userId) {

        documentService.deleteDocument(id, userId);
        return ResponseEntity.noContent().build();
    }
}