package com.wm.wm.service;

import com.wm.wm.dto.AdminRegisterRequest;
import com.wm.wm.dto.ResidentRegisterRequest;
import com.wm.wm.dto.SetPasswordRequest;
import com.wm.wm.dto.ChangePasswordRequest;
import com.wm.wm.dto.AdminProfileUpdateRequest;
import com.wm.wm.dto.ResidentUpdateRequest;
import java.util.HashMap;
import com.wm.wm.entity.Community;
import com.wm.wm.entity.Resident;
import com.wm.wm.entity.User;
import com.wm.wm.entity.MeterReading;
import com.wm.wm.entity.Invoice;
import com.wm.wm.entity.Payment;

import com.wm.wm.entity.AdminRegistrationRequest;
import com.wm.wm.repository.AdminRegistrationRequestRepository;
import org.springframework.security.crypto.password.PasswordEncoder;


import java.time.LocalDateTime;


import com.wm.wm.dto.ForgotPasswordRequest;
import com.wm.wm.dto.ResetPasswordRequest;
import com.wm.wm.repository.CommunityRepository;
import com.wm.wm.repository.ResidentRepository;
import com.wm.wm.repository.UserRepository;
import com.wm.wm.repository.MeterReadingRepository;
import com.wm.wm.repository.InvoiceRepository;
import com.wm.wm.repository.PaymentRepository;

import com.wm.wm.service.AuthenticationService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.ArrayList;
import java.util.Objects;
import java.util.stream.Collectors;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.LocalDateTime;
import java.util.Optional;


@Service
public class AuthService {

    private final CommunityRepository communityRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final ResidentRepository residentRepository;
    private final MeterReadingRepository meterReadingRepository;
    private final NotificationService notificationService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationService authenticationService;
    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;
    private final AdminRegistrationRequestRepository
            adminRegistrationRequestRepository;
    public AuthService(
            CommunityRepository communityRepository,
            UserRepository userRepository,
            ResidentRepository residentRepository,
            EmailService emailService,
            MeterReadingRepository meterReadingRepository,
            NotificationService notificationService,
            PasswordEncoder passwordEncoder,
            AuthenticationService authenticationService,
            InvoiceRepository invoiceRepository,
            PaymentRepository paymentRepository,
            AdminRegistrationRequestRepository
                    adminRegistrationRequestRepository) {

        this.communityRepository = communityRepository;
        this.userRepository = userRepository;
        this.residentRepository = residentRepository;
        this.emailService = emailService;
        this.meterReadingRepository = meterReadingRepository;
        this.notificationService = notificationService;
        this.passwordEncoder = passwordEncoder;
        this.authenticationService = authenticationService;
        this.invoiceRepository = invoiceRepository;
        this.paymentRepository = paymentRepository;
        this.adminRegistrationRequestRepository =
                adminRegistrationRequestRepository;
    }


    // =========================================================
    // ADMIN REGISTRATION
    // =========================================================
    public void registerAdmin(
            AdminRegisterRequest request,
            byte[] governmentIdDocument,
            String governmentIdDocumentName,
            String governmentIdDocumentType,
            byte[] communityProofDocument,
            String communityProofDocumentName,
            String communityProofDocumentType) {

        // =====================================================
        // 1. VALIDATE PASSWORD
        // =====================================================

        if (request.getPassword() == null ||
                request.getConfirmPassword() == null ||
                !request.getPassword().equals(
                        request.getConfirmPassword())) {

            throw new RuntimeException(
                    "Passwords do not match"
            );
        }

        // =====================================================
        // 2. VALIDATE EMAIL
        // =====================================================

        if (request.getEmail() == null ||
                request.getEmail().isBlank()) {

            throw new RuntimeException(
                    "Email is required"
            );
        }

        String email =
                request.getEmail().trim();

        // =====================================================
        // 3. VALIDATE REQUIRED DOCUMENTS
        // =====================================================

        if (governmentIdDocument == null ||
                governmentIdDocument.length == 0) {

            throw new RuntimeException(
                    "Government ID / authorization proof is required"
            );
        }

        if (communityProofDocument == null ||
                communityProofDocument.length == 0) {

            throw new RuntimeException(
                    "Community / apartment proof is required"
            );
        }

        // =====================================================
        // 4. CHECK EXISTING USER
        // =====================================================

        Optional<User> existingUser =
                userRepository.findByEmail(email);

        // =====================================================
        // 5. CHECK EXISTING REGISTRATION REQUEST
        // =====================================================

        Optional<AdminRegistrationRequest> existingRequest =
                adminRegistrationRequestRepository
                        .findByEmailIgnoreCase(email);

        // =====================================================
        // 6. HANDLE EXISTING USER
        // =====================================================

        if (existingUser.isPresent()) {

            User user =
                    existingUser.get();

            if (!"ADMIN".equalsIgnoreCase(
                    user.getRole())) {

                throw new RuntimeException(
                        "Email already registered"
                );
            }

            // Already waiting for Main Admin approval
            if ("PENDING".equalsIgnoreCase(
                    user.getVerificationStatus())) {

                throw new RuntimeException(
                        "A verification request for this email is already pending"
                );
            }

            // Already approved
            if ("APPROVED".equalsIgnoreCase(
                    user.getVerificationStatus())) {

                throw new RuntimeException(
                        "Email already registered"
                );
            }

            // Only REJECTED admins can resubmit
            if (!"REJECTED".equalsIgnoreCase(
                    user.getVerificationStatus())) {

                throw new RuntimeException(
                        "Email already registered"
                );
            }
        }

        // =====================================================
        // 7. CREATE OR UPDATE COMMUNITY ADMIN USER
        // =====================================================
        //
        // IMPORTANT:
        // Do NOT create a Community here.
        //
        // Community will be created only after Main Admin
        // approves the verification request.
        // =====================================================

        User admin;

        if (existingUser.isPresent()) {

            // Resubmission after rejection
            admin = existingUser.get();

        } else {

            // First-time registration
            admin = new User();

            admin.setRole("ADMIN");
        }

        // IMPORTANT: No community before approval
        admin.setCommunity(null);

        admin.setFullName(
                request.getFullName().trim()
        );

        admin.setEmail(email);

        admin.setMobile(
                request.getMobile()
        );

        admin.setPassword(
                passwordEncoder.encode(
                        request.getPassword()
                )
        );

        // User can log in, but frontend restricts portal access
        // until verification is approved.
        admin.setEnabled(true);

        admin.setVerificationStatus(
                "PENDING"
        );

        User savedAdmin =
                userRepository.save(admin);

        // =====================================================
        // 8. CREATE OR UPDATE REGISTRATION REQUEST
        // =====================================================

        AdminRegistrationRequest registrationRequest;

        if (existingRequest.isPresent()) {

            registrationRequest =
                    existingRequest.get();

        } else {

            registrationRequest =
                    new AdminRegistrationRequest();

            registrationRequest.setCreatedAt(
                    LocalDateTime.now()
            );
        }

        registrationRequest.setCommunityName(
                request.getCommunityName().trim()
        );

        registrationRequest.setFullName(
                request.getFullName().trim()
        );

        registrationRequest.setEmail(email);

        registrationRequest.setMobile(
                request.getMobile()
        );

        // Store encoded password only
        registrationRequest.setPassword(
                savedAdmin.getPassword()
        );

        registrationRequest.setGovernmentIdDocument(
                governmentIdDocument
        );

        registrationRequest.setGovernmentIdDocumentName(
                governmentIdDocumentName
        );

        registrationRequest.setGovernmentIdDocumentType(
                governmentIdDocumentType
        );

        registrationRequest.setCommunityProofDocument(
                communityProofDocument
        );

        registrationRequest.setCommunityProofDocumentName(
                communityProofDocumentName
        );

        registrationRequest.setCommunityProofDocumentType(
                communityProofDocumentType
        );

        registrationRequest.setStatus(
                "PENDING"
        );

        registrationRequest.setRejectionReason(
                null
        );

        registrationRequest.setReviewedAt(
                null
        );

        adminRegistrationRequestRepository.save(
                registrationRequest
        );
    }

// =========================================================
// ADMIN LOGIN
// =========================================================

    public User adminLogin(String email, String password) {

        User admin = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Invalid email or password")
                );

        // Community Admin only
        if (!"ADMIN".equalsIgnoreCase(admin.getRole())) {

            throw new RuntimeException(
                    "Invalid email or password"
            );
        }

        // Account must be enabled
        if (admin.getEnabled() == null ||
                !admin.getEnabled()) {

            throw new RuntimeException(
                    "Account is disabled"
            );
        }

        // ---------------------------------------------------------
        // Verification status
        // ---------------------------------------------------------

        String verificationStatus =
                admin.getVerificationStatus();

        if (verificationStatus == null ||
                verificationStatus.isBlank()) {

            verificationStatus = "PENDING";
        }

        verificationStatus =
                verificationStatus.trim().toUpperCase();

        // ---------------------------------------------------------
        // APPROVED admin must have a community
        // PENDING / REJECTED admins can login without a community
        // ---------------------------------------------------------

        if ("APPROVED".equals(verificationStatus)) {

            Community community =
                    admin.getCommunity();

            if (community == null) {

                throw new RuntimeException(
                        "Community information not found"
                );
            }

            if (Boolean.TRUE.equals(
                    community.getBlocked())) {

                throw new RuntimeException(
                        "Your community is currently blocked by the Main Admin"
                );
            }
        }

        String storedPassword =
                admin.getPassword();

        if (storedPassword == null ||
                storedPassword.isBlank()) {

            throw new RuntimeException(
                    "Invalid email or password"
            );
        }

        boolean passwordMatches;

        /*
         * Support both:
         * 1. BCrypt passwords
         * 2. Old plain-text passwords
         */

        if (storedPassword.startsWith("$2a$") ||
                storedPassword.startsWith("$2b$") ||
                storedPassword.startsWith("$2y$")) {

            passwordMatches =
                    passwordEncoder.matches(
                            password,
                            storedPassword
                    );

        } else {

            passwordMatches =
                    storedPassword.equals(password);

            // Migrate old plain-text password to BCrypt
            if (passwordMatches) {

                admin.setPassword(
                        passwordEncoder.encode(password)
                );

                userRepository.save(admin);
            }
        }

        if (!passwordMatches) {

            throw new RuntimeException(
                    "Invalid email or password"
            );
        }

        return admin;
    }


    // =========================================================
    // RESIDENT REGISTRATION
    // =========================================================

    public void registerResident(
            ResidentRegisterRequest request) {

        // -----------------------------------------------------
        // 1. Find community
        // -----------------------------------------------------

        Community community =
                communityRepository
                        .findById(
                                request.getCommunityId()
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Community not found"
                                ));


        // -----------------------------------------------------
        // 2. Validate email
        // -----------------------------------------------------

        if (request.getEmail() == null ||
                request.getEmail().isBlank()) {

            throw new RuntimeException(
                    "Email is required"
            );
        }

        String email =
                request.getEmail().trim();


        // -----------------------------------------------------
        // 3. Check email in users table
        // -----------------------------------------------------

        if (userRepository.existsByEmail(email)) {

            throw new RuntimeException(
                    "Email already registered"
            );
        }


        // -----------------------------------------------------
        // 4. Check email in residents table also
        // -----------------------------------------------------

        if (residentRepository.existsByEmail(email)) {

            throw new RuntimeException(
                    "Resident email already exists"
            );
        }


        // -----------------------------------------------------
        // 5. Check duplicate flat number
        // -----------------------------------------------------

        if (request.getFlatNumber() != null &&
                !request.getFlatNumber().isBlank()) {

            boolean flatExists =
                    userRepository
                            .existsByCommunityIdAndFlatNumberAndRole(
                                    community.getId(),
                                    request.getFlatNumber().trim(),
                                    "RESIDENT"
                            );

            if (flatExists) {

                throw new RuntimeException(
                        "Flat number is already assigned in this community"
                );
            }
        }


        // -----------------------------------------------------
        // 6. Check duplicate meter number
        // -----------------------------------------------------

        if (request.getMeterNumber() != null &&
                !request.getMeterNumber().isBlank()) {

            boolean meterExists =
                    userRepository
                            .existsByCommunityIdAndMeterNumberAndRole(
                                    community.getId(),
                                    request.getMeterNumber().trim(),
                                    "RESIDENT"
                            );

            if (meterExists) {

                throw new RuntimeException(
                        "Meter number is already assigned in this community"
                );
            }
        }


        // -----------------------------------------------------
        // 7. Create User record
        // -----------------------------------------------------

        User resident = new User();

        resident.setCommunity(
                community
        );

        resident.setFullName(
                request.getFullName().trim()
        );

        resident.setEmail(
                email
        );

        resident.setMobile(
                request.getMobile()
        );

        resident.setFlatNumber(
                request.getFlatNumber() != null
                        ? request.getFlatNumber().trim()
                        : null
        );

        resident.setMeterNumber(
                request.getMeterNumber() != null
                        ? request.getMeterNumber().trim()
                        : null
        );

        resident.setRole(
                "RESIDENT"
        );

        // Resident must activate account
        resident.setEnabled(false);

        String invitationToken =
                UUID.randomUUID().toString();

        resident.setInvitationToken(
                invitationToken
        );

        // Password will be created after invitation activation
        resident.setPassword(null);


        // -----------------------------------------------------
        // 8. Save User record
        // -----------------------------------------------------

        User savedResident =
                userRepository.save(resident);


        // -----------------------------------------------------
        // 9. Create Resident record
        // -----------------------------------------------------

        Resident residentRecord =
                new Resident();

        residentRecord.setFullName(
                savedResident.getFullName()
        );

        residentRecord.setEmail(
                savedResident.getEmail()
        );

        residentRecord.setMobile(
                savedResident.getMobile()
        );

        residentRecord.setFlatNumber(
                savedResident.getFlatNumber()
        );

        // Password is NULL initially
        residentRecord.setPassword(null);


        // -----------------------------------------------------
        // 10. Save Resident record
        // -----------------------------------------------------

        residentRepository.save(
                residentRecord
        );


        // -----------------------------------------------------
        // 11. Find community admin
        // -----------------------------------------------------

        List<User> admins =
                userRepository
                        .findByCommunityIdAndRole(
                                community.getId(),
                                "ADMIN"
                        );

        if (admins.isEmpty()) {

            throw new RuntimeException(
                    "Community admin not found"
            );
        }

        User communityAdmin =
                admins.get(0);


        // -----------------------------------------------------
        // 12. Send invitation email
        // -----------------------------------------------------

        emailService.sendResidentInvitation(

                savedResident.getEmail(),

                savedResident.getFullName(),

                savedResident.getFlatNumber(),

                savedResident.getMeterNumber(),

                community.getCommunityName(),

                communityAdmin.getFullName(),

                savedResident.getInvitationToken()
        );
    }



    public User createMainAdmin(
            String fullName,
            String email,
            String password,
            String mobile) {

        // Only one MAIN_ADMIN is allowed
        if (!userRepository.findByRole("MAIN_ADMIN").isEmpty()) {
            throw new RuntimeException(
                    "Main Admin account already exists"
            );
        }

        // Email must be unique
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException(
                    "Email already exists"
            );
        }

        User mainAdmin = new User();

        mainAdmin.setCommunity(null);
        mainAdmin.setFullName(fullName);
        mainAdmin.setEmail(email);
        mainAdmin.setMobile(mobile);
        mainAdmin.setPassword(
                passwordEncoder.encode(password)
        );
        mainAdmin.setRole("MAIN_ADMIN");
        mainAdmin.setFlatNumber(null);
        mainAdmin.setMeterNumber(null);
        mainAdmin.setEnabled(true);
        mainAdmin.setInvitationToken(null);

        return userRepository.save(mainAdmin);
    }





    public User mainAdminLogin(String email, String password) {

        User mainAdmin = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Invalid email or password")
                );

        // Allow Main Admin only
        if (!"MAIN_ADMIN".equalsIgnoreCase(mainAdmin.getRole())) {

            throw new RuntimeException(
                    "Invalid email or password"
            );
        }

        // Account must be enabled
        if (mainAdmin.getEnabled() == null ||
                !mainAdmin.getEnabled()) {

            throw new RuntimeException(
                    "Account is disabled"
            );
        }

        String storedPassword = mainAdmin.getPassword();

        if (storedPassword == null ||
                storedPassword.isBlank()) {

            throw new RuntimeException(
                    "Invalid email or password"
            );
        }

        boolean passwordMatches;

        /*
         * Support both:
         * 1. BCrypt passwords
         * 2. Old plain-text passwords
         */
        if (storedPassword.startsWith("$2a$") ||
                storedPassword.startsWith("$2b$") ||
                storedPassword.startsWith("$2y$")) {

            passwordMatches =
                    passwordEncoder.matches(
                            password,
                            storedPassword
                    );

        } else {

            passwordMatches =
                    storedPassword.equals(password);

            // Migrate old plain-text password to BCrypt
            if (passwordMatches) {

                mainAdmin.setPassword(
                        passwordEncoder.encode(password)
                );

                userRepository.save(mainAdmin);
            }
        }

        if (!passwordMatches) {

            throw new RuntimeException(
                    "Invalid email or password"
            );
        }

        return mainAdmin;
    }
    // =========================================================
    // RESIDENT SET PASSWORD
    // =========================================================

    public void setResidentPassword(
            SetPasswordRequest request) {

        // -----------------------------------------------------
        // 1. Validate invitation token
        // -----------------------------------------------------

        if (request.getToken() == null ||
                request.getToken().isBlank()) {

            throw new RuntimeException(
                    "Invitation token is required"
            );
        }


        // -----------------------------------------------------
        // 2. Find resident
        // -----------------------------------------------------

        User resident =
                userRepository
                        .findByInvitationToken(
                                request.getToken()
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Invalid invitation token"
                                ));


        // -----------------------------------------------------
        // 3. Validate password
        // -----------------------------------------------------

        if (request.getPassword() == null ||
                request.getPassword().isBlank()) {

            throw new RuntimeException(
                    "Password is required"
            );
        }


        // -----------------------------------------------------
        // 4. Encode password using BCrypt
        // -----------------------------------------------------

        String encodedPassword =
                passwordEncoder.encode(
                        request.getPassword()
                );


        // -----------------------------------------------------
        // 5. Set password in users table
        // -----------------------------------------------------

        resident.setPassword(
                encodedPassword
        );

        resident.setEnabled(true);

        resident.setInvitationToken(null);


        // -----------------------------------------------------
        // 6. Save updated User
        // -----------------------------------------------------

        userRepository.save(
                resident
        );


        // -----------------------------------------------------
        // 7. Update password in residents table
        // -----------------------------------------------------

        Resident residentRecord =
                residentRepository
                        .findByEmail(
                                resident.getEmail()
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Resident profile not found"
                                ));


        residentRecord.setPassword(
                encodedPassword
        );


        // -----------------------------------------------------
        // 8. Save updated Resident
        // -----------------------------------------------------

        residentRepository.save(
                residentRecord
        );

        // Password is intentionally NOT printed.
    }





    public Map<String, Object> getMainAdminDashboard() {

        User currentUser =
                authenticationService.getCurrentUser();

        if (!"MAIN_ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            throw new RuntimeException(
                    "Only Main Admin can access the dashboard"
            );
        }

        long totalCommunities =
                communityRepository.count();

        long totalCommunityAdmins =
                userRepository.findByRole("ADMIN").size();

        long totalResidents =
                userRepository.findByRole("RESIDENT").size();

        List<Community> recentCommunities =
                communityRepository.findAll(
                        org.springframework.data.domain.Sort
                                .by(org.springframework.data.domain.Sort.Direction.DESC, "id")
                );

        List<Map<String, Object>> recentCommunityList =
                recentCommunities.stream()
                        .limit(5)
                        .map(community -> {
                            Map<String, Object> data =
                                    new java.util.HashMap<>();

                            data.put("id", community.getId());
                            data.put(
                                    "communityName",
                                    community.getCommunityName()
                            );

                            return data;
                        })
                        .collect(Collectors.toList());

        Map<String, Object> response =
                new java.util.HashMap<>();

        response.put(
                "totalCommunities",
                totalCommunities
        );

        response.put(
                "totalCommunityAdmins",
                totalCommunityAdmins
        );

        response.put(
                "totalResidents",
                totalResidents
        );

        response.put(
                "recentCommunities",
                recentCommunityList
        );

        return response;
    }

    public List<Map<String, Object>> getMainAdminCommunities() {

        User currentUser =
                authenticationService.getCurrentUser();

        if (!"MAIN_ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            throw new RuntimeException(
                    "Only Main Admin can access communities"
            );
        }

        List<Community> communities =
                communityRepository.findAll();

        return communities.stream()
                .map(community -> {

                    Map<String, Object> data =
                            new java.util.HashMap<>();

                    data.put("id", community.getId());

                    data.put(
                            "communityName",
                            community.getCommunityName()
                    );

                    data.put(
                            "blocked",
                            community.getBlocked()
                    );

                    return data;
                })
                .collect(Collectors.toList());
    }


    public List<Map<String, Object>> getMainAdminCommunityAdmins() {

        User currentUser =
                authenticationService.getCurrentUser();

        if (!"MAIN_ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            throw new RuntimeException(
                    "Only Main Admin can access community admins"
            );
        }

        List<User> admins =
                userRepository.findByRole("ADMIN");

        return admins.stream()
                .map(admin -> {

                    Map<String, Object> data =
                            new java.util.HashMap<>();

                    data.put("id", admin.getId());
                    data.put("fullName", admin.getFullName());
                    data.put("email", admin.getEmail());
                    data.put("mobile", admin.getMobile());
                    data.put("enabled", admin.getEnabled());

                    if (admin.getCommunity() != null) {
                        data.put(
                                "community",
                                Map.of(
                                        "id",
                                        admin.getCommunity().getId(),
                                        "communityName",
                                        admin.getCommunity()
                                                .getCommunityName()
                                )
                        );
                    } else {
                        data.put("community", null);
                    }

                    return data;
                })
                .collect(Collectors.toList());
    }

    public List<Map<String, Object>> getMainAdminResidents() {

        User currentUser =
                authenticationService.getCurrentUser();

        if (!"MAIN_ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            throw new RuntimeException(
                    "Only Main Admin can access residents"
            );
        }

        List<User> residents =
                userRepository.findByRole("RESIDENT");

        return residents.stream()
                .map(resident -> {

                    Map<String, Object> data =
                            new java.util.HashMap<>();

                    data.put("id", resident.getId());
                    data.put("fullName", resident.getFullName());
                    data.put("email", resident.getEmail());
                    data.put("mobile", resident.getMobile());
                    data.put("flatNumber", resident.getFlatNumber());
                    data.put("meterNumber", resident.getMeterNumber());
                    data.put("enabled", resident.getEnabled());

                    if (resident.getCommunity() != null) {
                        data.put(
                                "community",
                                Map.of(
                                        "id",
                                        resident.getCommunity().getId(),
                                        "communityName",
                                        resident.getCommunity()
                                                .getCommunityName()
                                )
                        );
                    } else {
                        data.put("community", null);
                    }

                    return data;
                })
                .collect(Collectors.toList());
    }


    public Map<String, Object> blockCommunity(Long communityId) {

        User currentUser =
                authenticationService.getCurrentUser();

        if (!"MAIN_ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            throw new RuntimeException(
                    "Only Main Admin can block a community"
            );
        }

        Community community =
                communityRepository.findById(communityId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Community not found"
                                )
                        );

        if (Boolean.TRUE.equals(community.getBlocked())) {
            throw new RuntimeException(
                    "Community is already blocked"
            );
        }

        community.setBlocked(true);
        communityRepository.save(community);

        Map<String, Object> response = new java.util.HashMap<>();

        response.put("message", "Community blocked successfully");
        response.put("communityId", community.getId());
        response.put("communityName", community.getCommunityName());
        response.put("blocked", community.getBlocked());

        return response;
    }


    public Map<String, Object> unblockCommunity(Long communityId) {

        User currentUser =
                authenticationService.getCurrentUser();

        if (!"MAIN_ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            throw new RuntimeException(
                    "Only Main Admin can unblock a community"
            );
        }

        Community community =
                communityRepository.findById(communityId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Community not found"
                                )
                        );

        if (Boolean.FALSE.equals(community.getBlocked())) {
            throw new RuntimeException(
                    "Community is already active"
            );
        }

        community.setBlocked(false);
        communityRepository.save(community);

        Map<String, Object> response = new java.util.HashMap<>();

        response.put("message", "Community unblocked successfully");
        response.put("communityId", community.getId());
        response.put("communityName", community.getCommunityName());
        response.put("blocked", community.getBlocked());

        return response;
    }

    public Map<String, Object> deleteCommunity(Long communityId) {

        User currentUser =
                authenticationService.getCurrentUser();

        if (!"MAIN_ADMIN".equalsIgnoreCase(
                currentUser.getRole())) {

            throw new RuntimeException(
                    "Only Main Admin can delete communities"
            );
        }


        Community community =
                communityRepository.findById(communityId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Community not found"
                                )
                        );


        String communityName =
                community.getCommunityName();


        /*
         * Delete residents belonging to this community
         */

        List<User> residents =
                userRepository.findByRole("RESIDENT")
                        .stream()
                        .filter(user ->
                                user.getCommunity() != null &&
                                        communityId.equals(
                                                user.getCommunity().getId()
                                        )
                        )
                        .toList();


        for (User resident : residents) {

            meterReadingRepository.deleteByResidentId(
                    resident.getId()
            );

            userRepository.delete(resident);
        }


        /*
         * Delete community admins belonging
         * to this community
         */

        List<User> admins =
                userRepository.findByRole("ADMIN")
                        .stream()
                        .filter(user ->
                                user.getCommunity() != null &&
                                        communityId.equals(
                                                user.getCommunity().getId()
                                        )
                        )
                        .toList();


        for (User admin : admins) {
            userRepository.delete(admin);
        }


        /*
         * Finally delete community
         */

        communityRepository.delete(community);


        Map<String, Object> response =
                new HashMap<>();

        response.put(
                "message",
                "Community deleted successfully"
        );

        response.put(
                "communityId",
                communityId
        );

        response.put(
                "communityName",
                communityName
        );


        return response;
    }


// =========================================================
// MAIN ADMIN REPORTS
// =========================================================

    public Map<String, Object> getMainAdminReports(
            Integer months,
            LocalDate startDate,
            LocalDate endDate) {

        User currentUser =
                authenticationService.getCurrentUser();

        if (!"MAIN_ADMIN".equalsIgnoreCase(
                currentUser.getRole())) {

            throw new RuntimeException(
                    "Only Main Admin can access reports"
            );
        }

        // ---------------------------------------------------------
        // 1. LOAD PLATFORM DATA
        // ---------------------------------------------------------

        List<Community> communities =
                communityRepository.findAll();

        List<User> residents =
                userRepository.findByRole("RESIDENT");

        List<User> admins =
                userRepository.findByRole("ADMIN");

        List<MeterReading> allReadings =
                meterReadingRepository.findAll();

        List<Invoice> allInvoices =
                invoiceRepository.findAll();

        // ---------------------------------------------------------
        // 2. FIND REPORT DATE RANGE
        // ---------------------------------------------------------

        LocalDate reportEndDate = endDate;

        if (reportEndDate == null) {

            LocalDate latestReadingDate =
                    allReadings.stream()
                            .map(MeterReading::getReadingDate)
                            .filter(Objects::nonNull)
                            .max(LocalDate::compareTo)
                            .orElse(null);

            LocalDate latestInvoiceDate =
                    allInvoices.stream()
                            .map(Invoice::getGeneratedAt)
                            .filter(Objects::nonNull)
                            .map(date -> date.toLocalDate())
                            .max(LocalDate::compareTo)
                            .orElse(null);

            if (latestReadingDate == null) {
                reportEndDate = latestInvoiceDate;
            } else if (latestInvoiceDate == null) {
                reportEndDate = latestReadingDate;
            } else {
                reportEndDate =
                        latestReadingDate.isAfter(
                                latestInvoiceDate)
                                ? latestReadingDate
                                : latestInvoiceDate;
            }

            if (reportEndDate == null) {
                reportEndDate = LocalDate.now();
            }
        }

        LocalDate reportStartDate = startDate;

        if (reportStartDate == null) {

            int selectedMonths =
                    months != null && months > 0
                            ? months
                            : 3;

            reportStartDate =
                    reportEndDate
                            .minusMonths(selectedMonths - 1)
                            .withDayOfMonth(1);
        }

        if (reportStartDate.isAfter(reportEndDate)) {
            throw new RuntimeException(
                    "Report start date cannot be after end date"
            );
        }
        final LocalDate finalReportStartDate = reportStartDate;
        final LocalDate finalReportEndDate = reportEndDate;

        // ---------------------------------------------------------
        // 3. FILTER METER READINGS
        // ---------------------------------------------------------

        List<MeterReading> filteredReadings =
                allReadings.stream()
                        .filter(reading ->
                                reading.getReadingDate() != null &&
                                        !reading.getReadingDate()
                                                .isBefore(finalReportStartDate) &&
                                        !reading.getReadingDate()
                                                .isAfter(finalReportEndDate)
                        )
                        .toList();

        // ---------------------------------------------------------
        // 4. FILTER FINALIZED / ARCHIVED INVOICES
        // ---------------------------------------------------------
        List<Invoice> filteredInvoices =
                allInvoices.stream()
                        .filter(invoice ->
                                invoice.getGeneratedAt() != null &&
                                        !invoice.getGeneratedAt()
                                                .toLocalDate()
                                                .isBefore(finalReportStartDate) &&
                                        !invoice.getGeneratedAt()
                                                .toLocalDate()
                                                .isAfter(finalReportEndDate)
                        )
                        .toList();

        // ---------------------------------------------------------
        // 5. TOTAL RESIDENTS
        // ---------------------------------------------------------

        long totalResidents =
                residents.size();

        // ---------------------------------------------------------
        // 6. TOTAL WATER USAGE
        // ---------------------------------------------------------

        double totalWaterUsage =
                filteredReadings.stream()
                        .mapToDouble(reading ->
                                reading.getMonthlyUsage() != null
                                        ? reading.getMonthlyUsage()
                                        : 0.0
                        )
                        .sum();

        // ---------------------------------------------------------
        // 7. TOTAL BILLED AMOUNT
        // ---------------------------------------------------------

        BigDecimal totalBilledAmount =
                filteredInvoices.stream()
                        .map(invoice ->
                                invoice.getTotalAmount() != null
                                        ? invoice.getTotalAmount()
                                        : BigDecimal.ZERO
                        )
                        .reduce(
                                BigDecimal.ZERO,
                                BigDecimal::add
                        );

        // ---------------------------------------------------------
        // 8. AVERAGE USAGE / RESIDENT
        // ---------------------------------------------------------

        double averageUsagePerResident =
                totalResidents > 0
                        ? totalWaterUsage / totalResidents
                        : 0.0;

        // ---------------------------------------------------------
        // 9. AVERAGE BILL / RESIDENT
        // ---------------------------------------------------------

        BigDecimal averageBillPerResident =
                totalResidents > 0
                        ? totalBilledAmount.divide(
                        BigDecimal.valueOf(
                                totalResidents
                        ),
                        2,
                        java.math.RoundingMode.HALF_UP
                )
                        : BigDecimal.ZERO;

        // ---------------------------------------------------------
        // 10. MONTHLY WATER USAGE
        // ---------------------------------------------------------

        Map<YearMonth, Double> monthlyUsageMap =
                new java.util.TreeMap<>();

        for (MeterReading reading :
                filteredReadings) {

            YearMonth month =
                    YearMonth.from(
                            reading.getReadingDate()
                    );

            double usage =
                    reading.getMonthlyUsage() != null
                            ? reading.getMonthlyUsage()
                            : 0.0;

            monthlyUsageMap.merge(
                    month,
                    usage,
                    Double::sum
            );
        }

        List<Map<String, Object>> monthlyUsage =
                new ArrayList<>();

        for (Map.Entry<YearMonth, Double> entry :
                monthlyUsageMap.entrySet()) {

            Map<String, Object> item =
                    new HashMap<>();

            item.put(
                    "year",
                    entry.getKey().getYear()
            );

            item.put(
                    "month",
                    entry.getKey().getMonthValue()
            );

            item.put(
                    "monthName",
                    entry.getKey()
                            .getMonth()
                            .getDisplayName(
                                    java.time.format.TextStyle.SHORT,
                                    java.util.Locale.ENGLISH
                            )
            );

            item.put(
                    "usage",
                    Math.round(
                            entry.getValue() * 100.0
                    ) / 100.0
            );

            monthlyUsage.add(item);
        }

        // ---------------------------------------------------------
        // 11. MONTHLY BILLING
        // ---------------------------------------------------------

        Map<YearMonth, BigDecimal> monthlyBillingMap =
                new java.util.TreeMap<>();

        for (Invoice invoice :
                filteredInvoices) {

            YearMonth month =
                    YearMonth.from(
                            invoice.getGeneratedAt()
                    );

            BigDecimal amount =
                    invoice.getTotalAmount() != null
                            ? invoice.getTotalAmount()
                            : BigDecimal.ZERO;

            monthlyBillingMap.merge(
                    month,
                    amount,
                    BigDecimal::add
            );
        }

        List<Map<String, Object>> monthlyBilling =
                new ArrayList<>();

        for (Map.Entry<YearMonth, BigDecimal> entry :
                monthlyBillingMap.entrySet()) {

            Map<String, Object> item =
                    new HashMap<>();

            item.put(
                    "year",
                    entry.getKey().getYear()
            );

            item.put(
                    "month",
                    entry.getKey().getMonthValue()
            );

            item.put(
                    "monthName",
                    entry.getKey()
                            .getMonth()
                            .getDisplayName(
                                    java.time.format.TextStyle.SHORT,
                                    java.util.Locale.ENGLISH
                            )
            );

            item.put(
                    "amount",
                    entry.getValue()
                            .setScale(
                                    2,
                                    java.math.RoundingMode.HALF_UP
                            )
            );

            monthlyBilling.add(item);
        }

        // ---------------------------------------------------------
        // 12. COMMUNITY-WISE REPORT
        // ---------------------------------------------------------

        List<Map<String, Object>> communityReports =
                new ArrayList<>();

        for (Community community :
                communities) {

            Long communityId =
                    community.getId();

            // Residents in this community
            List<User> communityResidents =
                    residents.stream()
                            .filter(resident ->
                                    resident.getCommunity() != null &&
                                            communityId.equals(
                                                    resident.getCommunity()
                                                            .getId()
                                            )
                            )
                            .toList();

            // Admin in this community
            User communityAdmin =
                    admins.stream()
                            .filter(admin ->
                                    admin.getCommunity() != null &&
                                            communityId.equals(
                                                    admin.getCommunity()
                                                            .getId()
                                            )
                            )
                            .findFirst()
                            .orElse(null);

            // Usage
            double communityUsage =
                    filteredReadings.stream()
                            .filter(reading ->
                                    reading.getResident() != null &&
                                            reading.getResident()
                                                    .getCommunity() != null &&
                                            communityId.equals(
                                                    reading.getResident()
                                                            .getCommunity()
                                                            .getId()
                                            )
                            )
                            .mapToDouble(reading ->
                                    reading.getMonthlyUsage() != null
                                            ? reading.getMonthlyUsage()
                                            : 0.0
                            )
                            .sum();

            // Billed amount
            BigDecimal communityBilled =
                    filteredInvoices.stream()
                            .filter(invoice ->
                                    invoice.getBillingCycle() != null &&
                                            invoice.getBillingCycle()
                                                    .getCommunity() != null &&
                                            communityId.equals(
                                                    invoice.getBillingCycle()
                                                            .getCommunity()
                                                            .getId()
                                            )
                            )
                            .map(invoice ->
                                    invoice.getTotalAmount() != null
                                            ? invoice.getTotalAmount()
                                            : BigDecimal.ZERO
                            )
                            .reduce(
                                    BigDecimal.ZERO,
                                    BigDecimal::add
                            );

            int communityResidentCount =
                    communityResidents.size();

            double communityAverageUsage =
                    communityResidentCount > 0
                            ? communityUsage /
                            communityResidentCount
                            : 0.0;

            BigDecimal communityAverageBill =
                    communityResidentCount > 0
                            ? communityBilled.divide(
                            BigDecimal.valueOf(
                                    communityResidentCount
                            ),
                            2,
                            java.math.RoundingMode.HALF_UP
                    )
                            : BigDecimal.ZERO;

            Map<String, Object> report =
                    new HashMap<>();

            report.put(
                    "communityId",
                    communityId
            );

            report.put(
                    "communityName",
                    community.getCommunityName()
            );

            report.put(
                    "adminName",
                    communityAdmin != null
                            ? communityAdmin.getFullName()
                            : "-"
            );

            report.put(
                    "residents",
                    communityResidentCount
            );

            report.put(
                    "usage",
                    Math.round(
                            communityUsage * 100.0
                    ) / 100.0
            );

            report.put(
                    "billed",
                    communityBilled.setScale(
                            2,
                            java.math.RoundingMode.HALF_UP
                    )
            );

            report.put(
                    "averageUsage",
                    Math.round(
                            communityAverageUsage * 100.0
                    ) / 100.0
            );

            report.put(
                    "averageBill",
                    communityAverageBill
            );

            communityReports.add(report);
        }

        // ---------------------------------------------------------
        // 13. FINAL RESPONSE
        // ---------------------------------------------------------

        Map<String, Object> summary =
                new HashMap<>();

        summary.put(
                "totalCommunities",
                communities.size()
        );

        summary.put(
                "totalResidents",
                totalResidents
        );

        summary.put(
                "overallUsage",
                Math.round(
                        totalWaterUsage * 100.0
                ) / 100.0
        );

        summary.put(
                "overallBilled",
                totalBilledAmount.setScale(
                        2,
                        java.math.RoundingMode.HALF_UP
                )
        );

        summary.put(
                "averageUsagePerResident",
                Math.round(
                        averageUsagePerResident * 100.0
                ) / 100.0
        );

        summary.put(
                "averageBillPerResident",
                averageBillPerResident
        );

        summary.put(
                "startDate",
                finalReportStartDate
        );

        summary.put(
                "endDate",
                finalReportEndDate
        );

        Map<String, Object> response =
                new HashMap<>();

        response.put(
                "summary",
                summary
        );

        response.put(
                "monthlyUsage",
                monthlyUsage
        );

        response.put(
                "monthlyBilling",
                monthlyBilling
        );

        response.put(
                "communities",
                communityReports
        );

        return response;
    }

    public Map<String, Object> getPlatformStatus() {

        User currentUser =
                authenticationService.getCurrentUser();

        if (!"MAIN_ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            throw new RuntimeException(
                    "Only Main Admin can access platform status"
            );
        }

        // =========================================================
        // PLATFORM OVERVIEW
        // =========================================================

        long totalCommunities =
                communityRepository.count();

        long blockedCommunities =
                communityRepository.findAll()
                        .stream()
                        .filter(c ->
                                Boolean.TRUE.equals(c.getBlocked()))
                        .count();

        long activeCommunities =
                totalCommunities - blockedCommunities;

        long totalCommunityAdmins =
                userRepository.findByRole("ADMIN").size();

        long totalResidents =
                userRepository.findByRole("RESIDENT").size();


        // =========================================================
        // BILLING OVERVIEW
        // =========================================================

        List<Payment> payments =
                paymentRepository.findAll();

        BigDecimal totalPaidAmount =
                payments.stream()
                        .map(Payment::getAmount)
                        .filter(amount -> amount != null)
                        .reduce(
                                BigDecimal.ZERO,
                                BigDecimal::add
                        );


        List<Invoice> invoices =
                invoiceRepository.findAll();

        BigDecimal totalUnpaidAmount =
                BigDecimal.ZERO;

        for (Invoice invoice : invoices) {

            if ("PAID".equalsIgnoreCase(invoice.getStatus())) {
                continue;
            }

            BigDecimal invoiceAmount =
                    invoice.getTotalAmount() != null
                            ? invoice.getTotalAmount()
                            : BigDecimal.ZERO;

            BigDecimal invoicePaidAmount =
                    paymentRepository
                            .findByInvoiceIdOrderByPaymentDateDesc(
                                    invoice.getId()
                            )
                            .stream()
                            .map(Payment::getAmount)
                            .filter(amount -> amount != null)
                            .reduce(
                                    BigDecimal.ZERO,
                                    BigDecimal::add
                            );

            BigDecimal remainingAmount =
                    invoiceAmount.subtract(invoicePaidAmount);

            if (remainingAmount.compareTo(BigDecimal.ZERO) < 0) {
                remainingAmount = BigDecimal.ZERO;
            }

            totalUnpaidAmount =
                    totalUnpaidAmount.add(remainingAmount);
        }


        // =========================================================
        // RESPONSE
        // =========================================================

        Map<String, Object> response =
                new HashMap<>();

        // Platform Overview
        response.put(
                "totalCommunities",
                totalCommunities
        );

        response.put(
                "activeCommunities",
                activeCommunities
        );

        response.put(
                "blockedCommunities",
                blockedCommunities
        );

        response.put(
                "totalCommunityAdmins",
                totalCommunityAdmins
        );

        response.put(
                "totalResidents",
                totalResidents
        );

        /*
         * =========================================================
         * WATER USAGE OVERVIEW
         * =========================================================
         */

        List<MeterReading> readings =
                meterReadingRepository.findAll();

        double totalWaterRecorded =
                readings.stream()
                        .mapToDouble(reading ->
                                reading.getMonthlyUsage() != null
                                        ? reading.getMonthlyUsage()
                                        : 0.0
                        )
                        .sum();

        long totalMeterReadings =
                readings.size();

        long totalMeters =
                userRepository.findByRole("RESIDENT")
                        .stream()
                        .filter(user ->
                                user.getMeterNumber() != null &&
                                        !user.getMeterNumber().isBlank()
                        )
                        .map(User::getMeterNumber)
                        .distinct()
                        .count();

        double averageWaterUsagePerMeter =
                totalMeters > 0
                        ? totalWaterRecorded / totalMeters
                        : 0.0;

        LocalDate latestMeterReadingDate =
                readings.stream()
                        .map(MeterReading::getReadingDate)
                        .filter(date -> date != null)
                        .max(LocalDate::compareTo)
                        .orElse(null);

        response.put(
                "totalWaterRecorded",
                Math.round(totalWaterRecorded * 100.0) / 100.0
        );

        response.put(
                "totalMeters",
                totalMeters
        );

        response.put(
                "totalMeterReadings",
                totalMeterReadings
        );

        response.put(
                "averageWaterUsagePerMeter",
                Math.round(averageWaterUsagePerMeter * 100.0) / 100.0
        );

        response.put(
                "latestMeterReadingDate",
                latestMeterReadingDate
        );


        // Billing Overview
        response.put(
                "totalPaidAmount",
                totalPaidAmount
        );

        response.put(
                "totalUnpaidAmount",
                totalUnpaidAmount
        );


        return response;
    }
    public List<Map<String, Object>> getMainAdminMonthlyWaterUsage() {

        User currentUser =
                authenticationService.getCurrentUser();

        if (!"MAIN_ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            throw new RuntimeException(
                    "Only Main Admin can access platform water usage"
            );
        }

        List<Object[]> results =
                meterReadingRepository.getPlatformMonthlyUsage();

        List<Map<String, Object>> response =
                new ArrayList<>();

        String[] months = {
                "Jan", "Feb", "Mar", "Apr",
                "May", "Jun", "Jul", "Aug",
                "Sep", "Oct", "Nov", "Dec"
        };

        for (Object[] row : results) {

            Integer year = ((Number) row[0]).intValue();
            Integer month = ((Number) row[1]).intValue();
            Double usage = ((Number) row[2]).doubleValue();

            Map<String, Object> item =
                    new HashMap<>();

            item.put("year", year);
            item.put("month", month);
            item.put("monthName", months[month - 1]);
            item.put("usage", usage);

            response.add(item);
        }

        return response;

    }



    public Map<String, Object> getMainAdminWaterSummary() {

        User currentUser =
                authenticationService.getCurrentUser();

        if (!"MAIN_ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            throw new RuntimeException(
                    "Only Main Admin can access platform water summary"
            );
        }

        List<MeterReading> readings =
                meterReadingRepository.findAll();

        double totalWaterRecorded =
                readings.stream()
                        .mapToDouble(reading ->
                                reading.getMonthlyUsage() != null
                                        ? reading.getMonthlyUsage()
                                        : 0.0
                        )
                        .sum();
        long totalMeters =
                userRepository.findByRole("RESIDENT")
                        .stream()
                        .filter(user ->
                                user.getMeterNumber() != null &&
                                        !user.getMeterNumber().isBlank()
                        )
                        .map(User::getMeterNumber)
                        .distinct()
                        .count();
        Map<String, Object> response =
                new HashMap<>();

        response.put(
                "totalWaterRecorded",
                Math.round(totalWaterRecorded * 100.0) / 100.0
        );

        response.put(
                "totalMeters",
                totalMeters
        );

        return response;
    }
    // =========================================================
// RESIDENT LOGIN
// =========================================================

    public User residentLogin(
            String email,
            String password) {

        // -----------------------------------------------------
        // 1. Validate email
        // -----------------------------------------------------

        if (email == null ||
                email.isBlank()) {

            throw new RuntimeException(
                    "Email is required"
            );
        }

        if (password == null ||
                password.isBlank()) {

            throw new RuntimeException(
                    "Password is required"
            );
        }


        // -----------------------------------------------------
        // 2. Find resident
        // -----------------------------------------------------

        User resident =
                userRepository
                        .findByEmail(
                                email.trim()
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Invalid email or password"
                                ));


        // -----------------------------------------------------
        // 3. Check role
        // -----------------------------------------------------

        if (!"RESIDENT".equalsIgnoreCase(
                resident.getRole())) {

            throw new RuntimeException(
                    "Not a resident account"
            );
        }


        // -----------------------------------------------------
        // 4. Check account activation
        // -----------------------------------------------------

        if (!Boolean.TRUE.equals(
                resident.getEnabled())) {

            throw new RuntimeException(
                    "Account is not activated"
            );
        }


        // -----------------------------------------------------
        // 5. Check whether resident's community is blocked
        // -----------------------------------------------------

        Community community =
                resident.getCommunity();

        if (community == null) {

            throw new RuntimeException(
                    "Community information not found"
            );
        }

        if (Boolean.TRUE.equals(
                community.getBlocked())) {

            throw new RuntimeException(
                    "Your community is currently blocked by the Main Admin"
            );
        }


        // -----------------------------------------------------
        // 6. Check password
        // -----------------------------------------------------

        String storedPassword =
                resident.getPassword();

        if (storedPassword == null ||
                storedPassword.isBlank()) {

            throw new RuntimeException(
                    "Invalid email or password"
            );
        }


        boolean passwordMatches;


        // -----------------------------------------------------
        // 6A. BCrypt password
        // -----------------------------------------------------

        if (storedPassword.startsWith("$2a$") ||
                storedPassword.startsWith("$2b$") ||
                storedPassword.startsWith("$2y$")) {

            passwordMatches =
                    passwordEncoder.matches(
                            password,
                            storedPassword
                    );

        }

        // -----------------------------------------------------
        // 6B. Old/plain password
        // -----------------------------------------------------

        else {

            passwordMatches =
                    password.equals(
                            storedPassword
                    );

        }


        // -----------------------------------------------------
        // 7. Reject incorrect password
        // -----------------------------------------------------

        if (!passwordMatches) {

            throw new RuntimeException(
                    "Invalid email or password"
            );
        }


        // -----------------------------------------------------
        // 8. Automatically migrate old password to BCrypt
        // -----------------------------------------------------

        if (!storedPassword.startsWith("$2a$") &&
                !storedPassword.startsWith("$2b$") &&
                !storedPassword.startsWith("$2y$")) {

            resident.setPassword(
                    passwordEncoder.encode(password)
            );

            userRepository.save(resident);
        }


        // -----------------------------------------------------
        // 9. Return resident
        // -----------------------------------------------------

        return resident;
    }

    // =========================================================
    // CHANGE PASSWORD
    // =========================================================

    @Transactional
    public void changePassword(
            ChangePasswordRequest request) {

        // -----------------------------------------------------
        // 1. Validate email
        // -----------------------------------------------------

        if (request.getEmail() == null ||
                request.getEmail().isBlank()) {

            throw new RuntimeException(
                    "Email is required"
            );
        }


        // -----------------------------------------------------
        // 2. Validate current password
        // -----------------------------------------------------

        if (request.getCurrentPassword() == null ||
                request.getCurrentPassword().isBlank()) {

            throw new RuntimeException(
                    "Current password is required"
            );
        }


        // -----------------------------------------------------
        // 3. Validate new password
        // -----------------------------------------------------

        if (request.getNewPassword() == null ||
                request.getNewPassword().isBlank()) {

            throw new RuntimeException(
                    "New password is required"
            );
        }


        // -----------------------------------------------------
        // 4. Find user
        // -----------------------------------------------------

        User user =
                userRepository
                        .findByEmail(
                                request.getEmail().trim()
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "User not found"
                                ));


        // -----------------------------------------------------
        // 5. Check current password using BCrypt
        // -----------------------------------------------------

        if (user.getPassword() == null ||
                !passwordEncoder.matches(
                        request.getCurrentPassword(),
                        user.getPassword()
                )) {

            throw new RuntimeException(
                    "Current password is incorrect"
            );
        }


        // -----------------------------------------------------
        // 6. Check new password is different
        // -----------------------------------------------------

        if (passwordEncoder.matches(
                request.getNewPassword(),
                user.getPassword()
        )) {

            throw new RuntimeException(
                    "New password must be different from current password"
            );
        }


        // -----------------------------------------------------
        // 7. Encode new password
        // -----------------------------------------------------

        String encodedPassword =
                passwordEncoder.encode(
                        request.getNewPassword()
                );


        // -----------------------------------------------------
        // 8. Update password in users table
        // -----------------------------------------------------

        user.setPassword(
                encodedPassword
        );

        userRepository.save(user);


        // -----------------------------------------------------
        // 9. Resident notification
        // -----------------------------------------------------

        if ("RESIDENT".equals(
                user.getRole())) {

            notificationService.createNotification(
                    user.getCommunity(),
                    user,
                    "PASSWORD_UPDATE",
                    "Password Updated",
                    "Your account password has been updated successfully.",
                    "INFO"
            );
        }


        // -----------------------------------------------------
        // 10. Update residents table also
        // -----------------------------------------------------

        if ("RESIDENT".equals(
                user.getRole())) {

            residentRepository
                    .findByEmail(
                            user.getEmail()
                    )
                    .ifPresent(resident -> {

                        resident.setPassword(
                                encodedPassword
                        );

                        residentRepository.save(
                                resident
                        );
                    });
        }
    }


    // =========================================================
    // REMOVE RESIDENT
    // =========================================================

    @Transactional
    public void removeResident(
            Long residentId) {

        User resident =
                userRepository
                        .findById(residentId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Resident not found"
                                ));

        if (!"RESIDENT".equals(
                resident.getRole())) {

            throw new RuntimeException(
                    "Selected user is not a resident"
            );
        }

        String email =
                resident.getEmail();


        // 1. Delete resident meter readings
        meterReadingRepository
                .deleteByResidentId(
                        residentId
                );


        // 2. Delete resident profile
        residentRepository
                .findByEmail(email)
                .ifPresent(
                        residentRepository::delete
                );


        // 3. Delete user
        userRepository.delete(
                resident
        );
    }


    // =========================================================
    // UPDATE ADMIN PROFILE
    // =========================================================

    @Transactional
    public User updateAdminProfile(
            AdminProfileUpdateRequest request) {

        if (request.getEmail() == null ||
                request.getEmail().isBlank()) {

            throw new RuntimeException(
                    "Admin email is required"
            );
        }

        if (request.getFullName() == null ||
                request.getFullName().isBlank()) {

            throw new RuntimeException(
                    "Full name is required"
            );
        }

        if (request.getCommunityName() == null ||
                request.getCommunityName().isBlank()) {

            throw new RuntimeException(
                    "Community name is required"
            );
        }

        User admin =
                userRepository
                        .findByEmail(
                                request.getEmail().trim()
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Admin not found"
                                ));

        if (!"ADMIN".equals(
                admin.getRole())) {

            throw new RuntimeException(
                    "User is not an admin"
            );
        }


        // Update admin details
        admin.setFullName(
                request.getFullName().trim()
        );

        if (request.getMobile() != null) {

            admin.setMobile(
                    request.getMobile().trim()
            );
        }


        // Update community name
        Community community =
                admin.getCommunity();

        if (community == null) {

            throw new RuntimeException(
                    "Community information not found"
            );
        }

        community.setCommunityName(
                request.getCommunityName().trim()
        );

        communityRepository.save(
                community
        );

        return userRepository.save(
                admin
        );
    }


    // =========================================================
    // UPDATE RESIDENT
    // =========================================================

    @Transactional
    public User updateResident(
            ResidentUpdateRequest request) {

        // -----------------------------------------------------
        // 1. Validate resident ID
        // -----------------------------------------------------

        if (request.getId() == null) {

            throw new RuntimeException(
                    "Resident ID is required"
            );
        }


        // -----------------------------------------------------
        // 2. Validate full name
        // -----------------------------------------------------

        if (request.getFullName() == null ||
                request.getFullName().isBlank()) {

            throw new RuntimeException(
                    "Full name is required"
            );
        }


        // -----------------------------------------------------
        // 3. Find resident
        // -----------------------------------------------------

        User resident =
                userRepository
                        .findById(
                                request.getId()
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Resident not found"
                                ));


        String oldFullName =
                resident.getFullName();

        String oldMobile =
                resident.getMobile();

        String oldFlatNumber =
                resident.getFlatNumber();

        String oldMeterNumber =
                resident.getMeterNumber();


        // -----------------------------------------------------
        // 4. Verify role
        // -----------------------------------------------------

        if (!"RESIDENT".equals(
                resident.getRole())) {

            throw new RuntimeException(
                    "Selected user is not a resident"
            );
        }


        // -----------------------------------------------------
        // 5. Get community
        // -----------------------------------------------------

        Community community =
                resident.getCommunity();

        if (community == null ||
                community.getId() == null) {

            throw new RuntimeException(
                    "Community information not found"
            );
        }

        Long communityId =
                community.getId();


        // -----------------------------------------------------
        // 6. Check duplicate flat number
        // -----------------------------------------------------

        if (request.getFlatNumber() != null &&
                !request.getFlatNumber().isBlank()) {

            String flatNumber =
                    request.getFlatNumber().trim();

            boolean flatExists =
                    userRepository
                            .existsByCommunityIdAndFlatNumberAndRoleAndIdNot(
                                    communityId,
                                    flatNumber,
                                    "RESIDENT",
                                    resident.getId()
                            );

            if (flatExists) {

                throw new RuntimeException(
                        "Flat number is already assigned in this community"
                );
            }

            resident.setFlatNumber(
                    flatNumber
            );

        } else {

            resident.setFlatNumber(
                    null
            );
        }


        // -----------------------------------------------------
        // 7. Check duplicate meter number
        // -----------------------------------------------------

        if (request.getMeterNumber() != null &&
                !request.getMeterNumber().isBlank()) {

            String meterNumber =
                    request.getMeterNumber().trim();

            boolean meterExists =
                    userRepository
                            .existsByCommunityIdAndMeterNumberAndRoleAndIdNot(
                                    communityId,
                                    meterNumber,
                                    "RESIDENT",
                                    resident.getId()
                            );

            if (meterExists) {

                throw new RuntimeException(
                        "Meter number is already assigned in this community"
                );
            }

            resident.setMeterNumber(
                    meterNumber
            );

        } else {

            resident.setMeterNumber(
                    null
            );
        }


        // -----------------------------------------------------
        // 8. Update editable resident details
        // -----------------------------------------------------

        resident.setFullName(
                request.getFullName().trim()
        );

        if (request.getMobile() != null) {

            resident.setMobile(
                    request.getMobile().trim()
            );

        } else {

            resident.setMobile(
                    null
            );
        }


        // -----------------------------------------------------
        // 9. Save updated resident in users table
        // -----------------------------------------------------
        //
        // Password is NOT changed here.
        //

        User savedResident =
                userRepository.save(
                        resident
                );


        List<String> updatedFields =
                new ArrayList<>();

        if (!Objects.equals(
                oldFullName,
                savedResident.getFullName())) {

            updatedFields.add(
                    "Full Name"
            );
        }

        if (!Objects.equals(
                oldMobile,
                savedResident.getMobile())) {

            updatedFields.add(
                    "Mobile Number"
            );
        }

        if (!Objects.equals(
                oldFlatNumber,
                savedResident.getFlatNumber())) {

            updatedFields.add(
                    "Flat Number"
            );
        }

        if (!Objects.equals(
                oldMeterNumber,
                savedResident.getMeterNumber())) {

            updatedFields.add(
                    "Meter Number"
            );
        }


        // -----------------------------------------------------
        // 10. Create notification and email
        // -----------------------------------------------------

        if (!updatedFields.isEmpty()) {

            List<String> changes =
                    new ArrayList<>();

            if (!Objects.equals(
                    oldFullName,
                    savedResident.getFullName())) {

                changes.add(
                        "Full Name: "
                                + oldFullName
                                + " → "
                                + savedResident.getFullName()
                );
            }

            if (!Objects.equals(
                    oldMobile,
                    savedResident.getMobile())) {

                changes.add(
                        "Mobile Number: "
                                + oldMobile
                                + " → "
                                + savedResident.getMobile()
                );
            }

            if (!Objects.equals(
                    oldFlatNumber,
                    savedResident.getFlatNumber())) {

                changes.add(
                        "Flat Number: "
                                + oldFlatNumber
                                + " → "
                                + savedResident.getFlatNumber()
                );
            }

            if (!Objects.equals(
                    oldMeterNumber,
                    savedResident.getMeterNumber())) {

                changes.add(
                        "Meter Number: "
                                + oldMeterNumber
                                + " → "
                                + savedResident.getMeterNumber()
                );
            }


            String changesText =
                    String.join(
                            ", ",
                            changes
                    );


            notificationService.createNotification(
                    savedResident.getCommunity(),
                    savedResident,
                    "PROFILE_UPDATE",
                    "Profile Updated",
                    "Your profile information has been updated by the community administrator. "
                            + "Changes: " + changesText,
                    "INFO"
            );


            emailService.sendProfileUpdateEmail(
                    savedResident.getEmail(),
                    savedResident.getFullName(),
                    savedResident.getCommunity().getCommunityName(),
                    changes
            );
        }


        // -----------------------------------------------------
        // 11. Update residents table also
        // -----------------------------------------------------

        residentRepository
                .findByEmail(
                        savedResident.getEmail()
                )
                .ifPresent(
                        residentRecord -> {

                            residentRecord.setFullName(
                                    savedResident.getFullName()
                            );

                            residentRecord.setMobile(
                                    savedResident.getMobile()
                            );

                            residentRecord.setFlatNumber(
                                    savedResident.getFlatNumber()
                            );

                            residentRepository.save(
                                    residentRecord
                            );
                        }
                );


        // -----------------------------------------------------
        // 12. Return updated resident
        // -----------------------------------------------------

        return savedResident;
    }

    // =====================================================
// FORGOT PASSWORD
// =====================================================

    public void forgotPassword(ForgotPasswordRequest request) {

        String email = request.getEmail();

        if (email == null || email.trim().isEmpty()) {
            throw new RuntimeException("Email is required");
        }

        email = email.trim().toLowerCase();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("No account found with this email")
                );

        String resetToken = UUID.randomUUID().toString();

        user.setResetPasswordToken(resetToken);
        user.setResetPasswordTokenExpiry(
                LocalDateTime.now().plusMinutes(30)
        );

        userRepository.save(user);

        String resetLink =
                "http://localhost:5173/reset-password?token="
                        + resetToken;

        emailService.sendPasswordResetEmail(
                user.getEmail(),
                resetLink
        );
    }


// =====================================================
// RESET PASSWORD
// =====================================================

    public void resetPassword(ResetPasswordRequest request) {

        String token = request.getToken();
        String newPassword = request.getNewPassword();

        if (token == null || token.trim().isEmpty()) {
            throw new RuntimeException("Reset token is required");
        }

        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new RuntimeException("New password is required");
        }

        User user = userRepository.findByResetPasswordToken(token)
                .orElseThrow(() ->
                        new RuntimeException("Invalid or expired reset link")
                );

        if (user.getResetPasswordTokenExpiry() == null ||
                user.getResetPasswordTokenExpiry()
                        .isBefore(LocalDateTime.now())) {

            throw new RuntimeException(
                    "Reset link has expired. Please request a new one."
            );
        }

        if (passwordEncoder.matches(
                newPassword,
                user.getPassword())) {

            throw new RuntimeException(
                    "New password must be different from your current password"
            );
        }

        user.setPassword(
                passwordEncoder.encode(newPassword)
        );

        // Invalidate the token after successful password reset
        user.setResetPasswordToken(null);
        user.setResetPasswordTokenExpiry(null);

        userRepository.save(user);

        // Keep resident password synchronized
        if ("RESIDENT".equalsIgnoreCase(user.getRole())) {

            residentRepository.findByEmail(user.getEmail())
                    .ifPresent(resident -> {

                        resident.setPassword(user.getPassword());

                        residentRepository.save(resident);
                    });
        }
    }
}