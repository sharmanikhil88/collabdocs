package com.nikhil.collabdocs.repository;


import com.nikhil.collabdocs.entity.DocumentPermission;
import com.nikhil.collabdocs.entity.PermissionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface DocumentPermissionRepository extends JpaRepository<DocumentPermission, Long> {

    List<DocumentPermission> findByDocumentId(Long documentId);

    List<DocumentPermission> findByUserId(Long userId);

    Optional<DocumentPermission> findByDocumentIdAndUserId(Long documentId, Long userId);

    @Query("SELECT dp FROM DocumentPermission dp WHERE dp.user.id = :userId AND dp.permissionType IN :types")
    List<DocumentPermission> findByUserIdAndPermissionTypes(Long userId, List<PermissionType> types);

    void deleteByDocumentIdAndUserId(Long documentId, Long userId);
}