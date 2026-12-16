package com.wm.wm.service;

import com.wm.wm.entity.AdminRegistrationRequest;
import com.wm.wm.entity.Community;
import com.wm.wm.entity.User;
import com.wm.wm.repository.AdminRegistrationRequestRepository;
import com.wm.wm.repository.CommunityRepository;
import com.wm.wm.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AdminRegistrationRequestService {

    private final AdminRegistrationRequestRepository
            adminRegistrationRequestRepository;

    private final CommunityRepository communityRepository;

    private final UserRepository userRepository;

    public AdminRegistrationRequestService(
            AdminRegistrationRequestRepository
                    adminRegistrationRequestRepository,
            CommunityRepository communityRepository,
            UserRepository userRepository) {

        this.adminRegistrationRequestRepository =
                adminRegistrationRequestRepository;

        this.communityRepository =
                communityRepository;

        this.userRepository =
                userRepository;
    }


    // =========================================================
    // GET PENDING REQUESTS
    // =========================================================

    public List<AdminRegistrationRequest>
    getPendingRequests() {

        return adminRegistrationRequestRepository
                .findByStatusOrderByCreatedAtDesc(
                        "PENDING"
                );
    }


    // =========================================================
    // GET REQUEST
    // =========================================================

    public AdminRegistrationRequest
    getRequest(Long id) {

        return adminRegistrationRequestRepository
                .findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Registration request not found"
                        )
                );
    }


    // =========================================================
    // APPROVE
    // =========================================================

    @Transactional
    public void approveRequest(Long id) {

        AdminRegistrationRequest request =
                getRequest(id);

        if (!"PENDING".equalsIgnoreCase(
                request.getStatus())) {

            throw new RuntimeException(
                    "Only pending registration requests can be approved"
            );
        }


        // -----------------------------------------------------
        // Find or create community
        // -----------------------------------------------------

        Community community =
                communityRepository
                        .findByCommunityNameIgnoreCase(
                                request.getCommunityName().trim()
                        )
                        .orElse(null);

        if (community == null) {

            community = new Community();

            community.setCommunityName(
                    request.getCommunityName().trim()
            );

            community.setBlocked(false);

            community =
                    communityRepository.save(
                            community
                    );

        } else {

            if (Boolean.TRUE.equals(
                    community.getBlocked())) {

                throw new RuntimeException(
                        "This community is currently blocked"
                );
            }
        }


        // -----------------------------------------------------
        // Find existing admin user
        // -----------------------------------------------------

        User admin =
                userRepository
                        .findByEmail(
                                request.getEmail().trim()
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Community Admin account not found"
                                )
                        );


        // -----------------------------------------------------
        // Validate existing account
        // -----------------------------------------------------

        if (!"ADMIN".equalsIgnoreCase(
                admin.getRole())) {

            throw new RuntimeException(
                    "The registered account is not a Community Admin account"
            );
        }

        if (!"PENDING".equalsIgnoreCase(
                admin.getVerificationStatus())) {

            throw new RuntimeException(
                    "This Community Admin account is not pending verification"
            );
        }


        // -----------------------------------------------------
        // Approve existing admin account
        // -----------------------------------------------------

        admin.setCommunity(
                community
        );

        admin.setFullName(
                request.getFullName().trim()
        );

        admin.setMobile(
                request.getMobile()
        );

        admin.setEnabled(true);

        admin.setVerificationStatus(
                "APPROVED"
        );

        userRepository.save(
                admin
        );


        // -----------------------------------------------------
        // Mark registration request as approved
        // -----------------------------------------------------

        request.setStatus(
                "APPROVED"
        );

        request.setReviewedAt(
                LocalDateTime.now()
        );

        request.setRejectionReason(
                null
        );

        adminRegistrationRequestRepository.save(
                request
        );
    }


    // =========================================================
    // REJECT
    // =========================================================

    @Transactional
    public void rejectRequest(
            Long id,
            String rejectionReason) {

        if (rejectionReason == null ||
                rejectionReason.trim().isEmpty()) {

            throw new RuntimeException(
                    "Rejection reason is required"
            );
        }


        AdminRegistrationRequest request =
                getRequest(id);

        if (!"PENDING".equalsIgnoreCase(
                request.getStatus())) {

            throw new RuntimeException(
                    "Only pending registration requests can be rejected"
            );
        }


        // -----------------------------------------------------
        // Find existing admin account
        // -----------------------------------------------------

        User admin =
                userRepository
                        .findByEmail(
                                request.getEmail().trim()
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Community Admin account not found"
                                )
                        );


        // -----------------------------------------------------
        // Validate account
        // -----------------------------------------------------

        if (!"ADMIN".equalsIgnoreCase(
                admin.getRole())) {

            throw new RuntimeException(
                    "The registered account is not a Community Admin account"
            );
        }


        // -----------------------------------------------------
        // Mark admin account as rejected
        // -----------------------------------------------------

        admin.setVerificationStatus(
                "REJECTED"
        );

        admin.setEnabled(true);

        userRepository.save(
                admin
        );


        // -----------------------------------------------------
        // Mark registration request as rejected
        // -----------------------------------------------------

        request.setStatus(
                "REJECTED"
        );

        request.setRejectionReason(
                rejectionReason.trim()
        );

        request.setReviewedAt(
                LocalDateTime.now()
        );

        adminRegistrationRequestRepository.save(
                request
        );
    }
}