package com.wm.wm.repository;

import com.wm.wm.entity.AdminRegistrationRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AdminRegistrationRequestRepository
        extends JpaRepository<AdminRegistrationRequest, Long> {

    Optional<AdminRegistrationRequest>
    findByEmailIgnoreCase(String email);

    List<AdminRegistrationRequest>
    findByStatusOrderByCreatedAtDesc(String status);
}