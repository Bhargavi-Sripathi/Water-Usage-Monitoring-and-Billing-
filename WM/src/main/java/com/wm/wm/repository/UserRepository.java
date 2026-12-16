package com.wm.wm.repository;

import com.wm.wm.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository
        extends JpaRepository<User, Long> {


    // ==========================================
    // FIND USER BY EMAIL
    // ==========================================

    Optional<User> findByEmail(String email);


    // ==========================================
    // CHECK EMAIL EXISTS
    // ==========================================

    boolean existsByEmail(String email);


    // ==========================================
    // FIND USER BY INVITATION TOKEN
    // ==========================================

    Optional<User> findByInvitationToken(
            String invitationToken
    );


    Optional<User> findByResetPasswordToken(String resetPasswordToken);

    // ==========================================
    // FIND USERS BY ROLE
    // ==========================================

    List<User> findByRole(String role);


    // ==========================================
    // FIND USERS BY COMMUNITY AND ROLE
    // ==========================================

    List<User> findByCommunityIdAndRole(
            Long communityId,
            String role
    );
    boolean existsByCommunityIdAndFlatNumberAndRole(
            Long communityId,
            String flatNumber,
            String role
    );

    boolean existsByCommunityIdAndMeterNumberAndRole(
            Long communityId,
            String meterNumber,
            String role
    );
    // ==========================================
// EDIT RESIDENT - DUPLICATE CHECK
// Exclude current resident
// ==========================================
    boolean existsByCommunityIdAndFlatNumberAndRoleAndIdNot(
            Long communityId,
            String flatNumber,
            String role,
            Long id
    );

    boolean existsByCommunityIdAndMeterNumberAndRoleAndIdNot(
            Long communityId,
            String meterNumber,
            String role,
            Long id
    );
}