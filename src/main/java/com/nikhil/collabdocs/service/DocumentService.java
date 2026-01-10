package com.nikhil.collabdocs.service;

import com.nikhil.collabdocs.dto.*;
import com.nikhil.collabdocs.entity.*;
import com.nikhil.collabdocs.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final UserRepository userRepository;
    private final DocumentPermissionRepository permissionRepository;

    // ============ DOCUMENT CRUD METHODS ============

    @Transactional
    public DocumentResponse createDocument(DocumentRequest request, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Document document = new Document();
        document.setTitle(request.getTitle());
        document.setContent(request.getContent());
        document.setOwner(user);

        Document saved = documentRepository.save(document);
        return mapToResponse(saved);
    }

    public DocumentResponse getDocument(Long id, Long userId) {
        if (!hasViewAccess(id, userId)) {
            throw new RuntimeException("You don't have permission to view this document");
        }

        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Document not found"));
        return mapToResponse(document);
    }

    public List<DocumentResponse> getUserDocuments(Long userId) {
        return documentRepository.findByOwnerId(userId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public DocumentResponse updateDocument(Long id, DocumentRequest request, Long userId) {
        if (!hasEditAccess(id, userId)) {
            throw new RuntimeException("You don't have permission to edit this document");
        }

        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        document.setTitle(request.getTitle());
        document.setContent(request.getContent());
        document.setUpdatedAt(LocalDateTime.now());

        Document saved = documentRepository.save(document);
        return mapToResponse(saved);
    }

    @Transactional
    public void deleteDocument(Long id, Long userId) {
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        // Only owner can delete
        if (!document.getOwner().getId().equals(userId)) {
            throw new RuntimeException("Only the owner can delete this document");
        }

        documentRepository.delete(document);
    }

    // ============ SHARING METHODS ============

    @Transactional
    public PermissionResponse shareDocument(Long documentId, ShareDocumentRequest request, Long currentUserId) {
        // Get document
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        // Check if current user is owner or has ADMIN permission
        if (!hasAdminAccess(documentId, currentUserId)) {
            throw new RuntimeException("You don't have permission to share this document");
        }

        // Find user to share with
        User userToShareWith = userRepository.findByEmail(request.getUserEmail())
                .orElseThrow(() -> new RuntimeException("User not found with email: " + request.getUserEmail()));

        // Don't allow sharing with yourself
        if (userToShareWith.getId().equals(currentUserId)) {
            throw new RuntimeException("Cannot share document with yourself");
        }

        // Check if permission already exists
        Optional<DocumentPermission> existing = permissionRepository
                .findByDocumentIdAndUserId(documentId, userToShareWith.getId());

        DocumentPermission permission;
        if (existing.isPresent()) {
            // Update existing permission
            permission = existing.get();
            permission.setPermissionType(request.getPermissionType());
        } else {
            // Create new permission
            permission = new DocumentPermission();
            permission.setDocument(document);
            permission.setUser(userToShareWith);
            permission.setPermissionType(request.getPermissionType());

            User currentUser = userRepository.findById(currentUserId)
                    .orElseThrow(() -> new RuntimeException("Current user not found"));
            permission.setGrantedBy(currentUser);
        }

        DocumentPermission saved = permissionRepository.save(permission);
        return mapPermissionToResponse(saved);
    }

    public List<PermissionResponse> getDocumentPermissions(Long documentId, Long currentUserId) {
        // Check if user has access to view permissions
        if (!hasAdminAccess(documentId, currentUserId)) {
            throw new RuntimeException("You don't have permission to view document permissions");
        }

        return permissionRepository.findByDocumentId(documentId).stream()
                .map(this::mapPermissionToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void revokePermission(Long documentId, Long userId, Long currentUserId) {
        // Check if current user has admin access
        if (!hasAdminAccess(documentId, currentUserId)) {
            throw new RuntimeException("You don't have permission to revoke access");
        }

        // Don't allow revoking owner's access
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        if (document.getOwner().getId().equals(userId)) {
            throw new RuntimeException("Cannot revoke owner's access");
        }

        permissionRepository.deleteByDocumentIdAndUserId(documentId, userId);
    }

    public List<DocumentResponse> getSharedDocuments(Long userId) {
        // Get documents where user has any permission
        List<DocumentPermission> permissions = permissionRepository.findByUserId(userId);

        return permissions.stream()
                .map(perm -> mapToResponse(perm.getDocument()))
                .collect(Collectors.toList());
    }

    // ============ HELPER METHODS ============

    private boolean hasAdminAccess(Long documentId, Long userId) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        // Owner has admin access
        if (document.getOwner().getId().equals(userId)) {
            return true;
        }

        // Check if user has ADMIN permission
        Optional<DocumentPermission> permission = permissionRepository
                .findByDocumentIdAndUserId(documentId, userId);

        return permission.isPresent() &&
                permission.get().getPermissionType() == PermissionType.ADMIN;
    }

    private boolean hasEditAccess(Long documentId, Long userId) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        // Owner has edit access
        if (document.getOwner().getId().equals(userId)) {
            return true;
        }

        // Check if user has EDIT or ADMIN permission
        Optional<DocumentPermission> permission = permissionRepository
                .findByDocumentIdAndUserId(documentId, userId);

        return permission.isPresent() &&
                (permission.get().getPermissionType() == PermissionType.EDIT ||
                        permission.get().getPermissionType() == PermissionType.ADMIN);
    }

    private boolean hasViewAccess(Long documentId, Long userId) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        // Owner has view access
        if (document.getOwner().getId().equals(userId)) {
            return true;
        }

        // Check if user has any permission
        return permissionRepository.findByDocumentIdAndUserId(documentId, userId)
                .isPresent();
    }

    private DocumentResponse mapToResponse(Document document) {
        DocumentResponse response = new DocumentResponse();
        response.setId(document.getId());
        response.setTitle(document.getTitle());
        response.setContent(document.getContent());
        response.setOwnerId(document.getOwner().getId());
        response.setOwnerUsername(document.getOwner().getUsername());
        response.setCreatedAt(document.getCreatedAt());
        response.setUpdatedAt(document.getUpdatedAt());
        response.setVersion(document.getVersion());
        return response;
    }

    private PermissionResponse mapPermissionToResponse(DocumentPermission permission) {
        PermissionResponse response = new PermissionResponse();
        response.setId(permission.getId());
        response.setUserId(permission.getUser().getId());
        response.setUsername(permission.getUser().getUsername());
        response.setEmail(permission.getUser().getEmail());
        response.setPermissionType(permission.getPermissionType());
        response.setGrantedAt(permission.getGrantedAt());
        if (permission.getGrantedBy() != null) {
            response.setGrantedBy(permission.getGrantedBy().getUsername());
        }
        return response;
    }
}