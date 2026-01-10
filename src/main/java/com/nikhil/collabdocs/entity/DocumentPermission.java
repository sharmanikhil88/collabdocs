package com.nikhil.collabdocs.entity;


import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "document_permissions",
        uniqueConstraints = @UniqueConstraint(columnNames = {"document_id", "user_id"}))
@Data
public class DocumentPermission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "document_id", nullable = false)
    private Document document;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PermissionType permissionType;

    @Column(name = "granted_at")
    private LocalDateTime grantedAt = LocalDateTime.now();

    @ManyToOne
    @JoinColumn(name = "granted_by")
    private User grantedBy;
}