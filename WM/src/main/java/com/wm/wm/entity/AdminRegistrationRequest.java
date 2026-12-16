package com.wm.wm.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "admin_registration_requests")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdminRegistrationRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "community_name", nullable = false)
    private String communityName;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(name = "email", nullable = false)
    private String email;

    @Column(name = "mobile")
    private String mobile;

    @Column(name = "password", nullable = false)
    private String password;

    @Lob
    @Column(name = "government_id_document", nullable = false,
            columnDefinition = "LONGBLOB" )
    private byte[] governmentIdDocument;

    @Column(name = "government_id_document_name", nullable = false)
    private String governmentIdDocumentName;

    @Column(name = "government_id_document_type", nullable = false)
    private String governmentIdDocumentType;

    @Lob
    @Column(name = "community_proof_document", nullable = false,
            columnDefinition = "LONGBLOB")
    private byte[] communityProofDocument;

    @Column(name = "community_proof_document_name", nullable = false)
    private String communityProofDocumentName;

    @Column(name = "community_proof_document_type", nullable = false)
    private String communityProofDocumentType;

    @Column(name = "status", nullable = false)
    private String status = "PENDING";

    @Column(name = "rejection_reason")
    private String rejectionReason;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;
}