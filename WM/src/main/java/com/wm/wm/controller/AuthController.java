package com.wm.wm.controller;

import com.wm.wm.dto.AdminRegisterRequest;
import com.wm.wm.dto.ResidentRegisterRequest;
import com.wm.wm.dto.SetPasswordRequest;
import com.wm.wm.dto.ChangePasswordRequest;
import com.wm.wm.dto.AdminProfileUpdateRequest;
import com.wm.wm.dto.ResidentUpdateRequest;
import com.wm.wm.repository.AdminRegistrationRequestRepository;
import com.wm.wm.service.AdminRegistrationRequestService;

import com.wm.wm.entity.User;
import com.wm.wm.repository.UserRepository;
import com.wm.wm.service.AuthService;
import com.wm.wm.service.AuthenticationService;
import com.wm.wm.config.JwtService;

import com.wm.wm.dto.ForgotPasswordRequest;
import com.wm.wm.dto.ResetPasswordRequest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;
import java.util.Map;
import java.util.stream.Collectors;
import java.time.LocalDate;
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    private final AuthService authService;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final AuthenticationService authenticationService;
    private final AdminRegistrationRequestService
            adminRegistrationRequestService;
    private final AdminRegistrationRequestRepository
            adminRegistrationRequestRepository;
    public AuthController(
            AuthService authService,
            UserRepository userRepository,
            JwtService jwtService,
            AuthenticationService authenticationService,
            AdminRegistrationRequestService
                    adminRegistrationRequestService,
            AdminRegistrationRequestRepository
                    adminRegistrationRequestRepository) {

        this.authService = authService;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.authenticationService = authenticationService;
        this.adminRegistrationRequestService =
                adminRegistrationRequestService;
        this.adminRegistrationRequestRepository =
                adminRegistrationRequestRepository;
    }


    // =========================
    // ADMIN REGISTRATION
    // =========================

    @PostMapping(
            value = "/register/admin",
            consumes = "multipart/form-data"
    )
    public ResponseEntity<?> registerAdmin(
            @RequestParam("communityName") String communityName,
            @RequestParam("fullName") String fullName,
            @RequestParam("email") String email,
            @RequestParam("mobile") String mobile,
            @RequestParam("password") String password,
            @RequestParam("confirmPassword") String confirmPassword,
            @RequestPart("governmentIdDocument")
            MultipartFile governmentIdDocument,

            @RequestPart("communityProofDocument")
            MultipartFile communityProofDocument) {

        try {

            AdminRegisterRequest request =
                    new AdminRegisterRequest();

            request.setCommunityName(
                    communityName
            );

            request.setFullName(
                    fullName
            );

            request.setEmail(
                    email
            );

            request.setMobile(
                    mobile
            );

            request.setPassword(
                    password
            );

            request.setConfirmPassword(
                    confirmPassword
            );

            if (governmentIdDocument == null ||
                    governmentIdDocument.isEmpty()) {

                return ResponseEntity
                        .badRequest()
                        .body(
                                Map.of(
                                        "message",
                                        "Government ID / authorization proof is required"
                                )
                        );
            }

            if (communityProofDocument == null ||
                    communityProofDocument.isEmpty()) {

                return ResponseEntity
                        .badRequest()
                        .body(
                                Map.of(
                                        "message",
                                        "Community / apartment proof is required"
                                )
                        );
            }

            authService.registerAdmin(
                    request,

                    governmentIdDocument.getBytes(),
                    governmentIdDocument.getOriginalFilename(),
                    governmentIdDocument.getContentType(),

                    communityProofDocument.getBytes(),
                    communityProofDocument.getOriginalFilename(),
                    communityProofDocument.getContentType()
            );

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(
                            Map.of(
                                    "message",
                                    "Registration submitted successfully. Your application is pending verification by the Main Admin."
                            )
                    );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(
                            Map.of(
                                    "message",
                                    e.getMessage() != null
                                            ? e.getMessage()
                                            : "Admin registration failed"
                            )
                    );

        } catch (Exception e) {

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(
                            Map.of(
                                    "message",
                                    "Unable to process supporting document"
                            )
                    );
        }
    }

    // =========================
    // ADMIN LOGIN
    // =========================

    @PostMapping("/login/admin")
    public ResponseEntity<?> adminLogin(
            @RequestBody Map<String, String> data) {

        try {

            String email = data.get("email");
            String password = data.get("password");

            if (email == null || email.isBlank()) {

                return ResponseEntity
                        .badRequest()
                        .body(Map.of(
                                "message",
                                "Email is required"
                        ));
            }

            if (password == null || password.isBlank()) {

                return ResponseEntity
                        .badRequest()
                        .body(Map.of(
                                "message",
                                "Password is required"
                        ));
            }

            User admin =
                    authService.adminLogin(
                            email.trim(),
                            password
                    );

            Long communityId = null;

            if (admin.getCommunity() != null) {
                communityId = admin.getCommunity().getId();
            }

            String token = jwtService.generateToken(
                    admin.getId(),
                    admin.getEmail(),
                    admin.getRole(),
                    communityId
            );

            Map<String, Object> response = userResponse(admin);
            response.put("token", token);

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of(
                            "message",
                            e.getMessage() != null
                                    ? e.getMessage()
                                    : "Invalid email or password"
                    ));
        }
    }


    // =========================================================
// MAIN ADMIN INITIAL SETUP
// =========================================================

    @PostMapping("/setup/main-admin")
    public ResponseEntity<?> createMainAdmin(
            @RequestBody Map<String, String> data) {

        try {

            String fullName = data.get("fullName");
            String email = data.get("email");
            String password = data.get("password");
            String mobile = data.get("mobile");

            if (fullName == null || fullName.isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Full name is required"));
            }

            if (email == null || email.isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Email is required"));
            }

            if (password == null || password.isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Password is required"));
            }

            User mainAdmin = authService.createMainAdmin(
                    fullName.trim(),
                    email.trim(),
                    password,
                    mobile
            );

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(userResponse(mainAdmin));

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of(
                            "message",
                            e.getMessage() != null
                                    ? e.getMessage()
                                    : "Unable to create Main Admin"
                    ));
        }
    }
    // =========================
    // RESIDENT REGISTRATION
    // =========================

    @PostMapping("/register/resident")
    public ResponseEntity<?> registerResident(
            @RequestBody ResidentRegisterRequest request) {

        try {

            authService.registerResident(request);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(Map.of(
                            "message",
                            "Resident registration successful!"
                    ));

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of(
                            "message",
                            e.getMessage() != null
                                    ? e.getMessage()
                                    : "Resident registration failed"
                    ));
        }
    }

    @GetMapping("/main-admin/dashboard")
    public ResponseEntity<?> getMainAdminDashboard() {
        try {
            return ResponseEntity.ok(
                    authService.getMainAdminDashboard()
            );
        } catch (RuntimeException e) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(Map.of(
                            "message",
                            e.getMessage() != null
                                    ? e.getMessage()
                                    : "Unable to fetch Main Admin dashboard"
                    ));
        }
    }

    @GetMapping("/main-admin/communities")
    public ResponseEntity<?> getMainAdminCommunities() {

        try {

            return ResponseEntity.ok(
                    authService.getMainAdminCommunities()
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(Map.of(
                            "message",
                            e.getMessage() != null
                                    ? e.getMessage()
                                    : "Unable to fetch communities"
                    ));
        }
    }


    @GetMapping("/main-admin/community-admins")
    public ResponseEntity<?> getMainAdminCommunityAdmins() {

        try {

            return ResponseEntity.ok(
                    authService.getMainAdminCommunityAdmins()
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(Map.of(
                            "message",
                            e.getMessage() != null
                                    ? e.getMessage()
                                    : "Unable to fetch community admins"
                    ));
        }
    }


    @GetMapping("/main-admin/residents")
    public ResponseEntity<?> getMainAdminResidents() {

        try {

            return ResponseEntity.ok(
                    authService.getMainAdminResidents()
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(Map.of(
                            "message",
                            e.getMessage() != null
                                    ? e.getMessage()
                                    : "Unable to fetch residents"
                    ));
        }
    }

    @PutMapping("/main-admin/community/{communityId}/block")
    public ResponseEntity<?> blockCommunity(
            @PathVariable Long communityId) {

        try {
            return ResponseEntity.ok(
                    authService.blockCommunity(communityId)
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(Map.of(
                            "message",
                            e.getMessage() != null
                                    ? e.getMessage()
                                    : "Unable to block community"
                    ));
        }
    }


    @PutMapping("/main-admin/community/{communityId}/unblock")
    public ResponseEntity<?> unblockCommunity(
            @PathVariable Long communityId) {

        try {
            return ResponseEntity.ok(
                    authService.unblockCommunity(communityId)
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(Map.of(
                            "message",
                            e.getMessage() != null
                                    ? e.getMessage()
                                    : "Unable to unblock community"
                    ));
        }
    }

    @DeleteMapping("/main-admin/community/{communityId}")
    public ResponseEntity<?> deleteCommunity(
            @PathVariable Long communityId) {

        try {

            return ResponseEntity.ok(
                    authService.deleteCommunity(
                            communityId
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(
                            Map.of(
                                    "message",
                                    e.getMessage() != null
                                            ? e.getMessage()
                                            : "Unable to delete community"
                            )
                    );
        }
    }

    // =========================================================
// MAIN ADMIN REPORTS
// =========================================================

    @GetMapping("/main-admin/reports")
    public ResponseEntity<?> getMainAdminReports(
            @RequestParam(required = false) Integer months,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {

        try {

            LocalDate parsedStartDate =
                    startDate != null && !startDate.isBlank()
                            ? LocalDate.parse(startDate)
                            : null;

            LocalDate parsedEndDate =
                    endDate != null && !endDate.isBlank()
                            ? LocalDate.parse(endDate)
                            : null;

            return ResponseEntity.ok(
                    authService.getMainAdminReports(
                            months,
                            parsedStartDate,
                            parsedEndDate
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(403)
                    .body(
                            Map.of(
                                    "message",
                                    e.getMessage()
                            )
                    );
        }
    }

    @PutMapping("/main-admin/platform-status")
    public ResponseEntity<?> getPlatformStatus() {

        try {
            return ResponseEntity.ok(
                    authService.getPlatformStatus()
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(Map.of(
                            "message",
                            e.getMessage() != null
                                    ? e.getMessage()
                                    : "Unable to fetch platform status"
                    ));
        }
    }
    // =========================
    // SET RESIDENT PASSWORD
    // =========================

    @PostMapping("/set-password")
    public ResponseEntity<?> setResidentPassword(
            @RequestBody SetPasswordRequest request) {

        try {

            authService.setResidentPassword(request);

            return ResponseEntity.ok(
                    Map.of(
                            "message",
                            "Password created successfully!"
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of(
                            "message",
                            e.getMessage() != null
                                    ? e.getMessage()
                                    : "Unable to create password"
                    ));
        }
    }


    // =========================
    // RESIDENT LOGIN
    // =========================

    @PostMapping("/login/resident")
    public ResponseEntity<?> residentLogin(
            @RequestBody Map<String, String> data) {

        try {

            String email = data.get("email");
            String password = data.get("password");

            if (email == null || email.isBlank()) {

                return ResponseEntity
                        .badRequest()
                        .body(Map.of(
                                "message",
                                "Email is required"
                        ));
            }

            if (password == null || password.isBlank()) {

                return ResponseEntity
                        .badRequest()
                        .body(Map.of(
                                "message",
                                "Password is required"
                        ));
            }

            User resident =
                    authService.residentLogin(
                            email.trim(),
                            password
                    );

            String token = jwtService.generateToken(
                    resident.getId(),
                    resident.getEmail(),
                    resident.getRole(),
                    resident.getCommunity().getId()
            );

            Map<String, Object> response = userResponse(resident);
            response.put("token", token);

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of(
                            "message",
                            e.getMessage() != null
                                    ? e.getMessage()
                                    : "Invalid email or password"
                    ));
        }
    }


    // =========================
    // GET RESIDENTS
    // =========================

    @GetMapping("/residents")
    public ResponseEntity<?> getResidents() {

        try {

            User currentUser =
                    authenticationService.getCurrentUser();

            if (!"ADMIN".equalsIgnoreCase(currentUser.getRole())) {

                return ResponseEntity
                        .status(HttpStatus.FORBIDDEN)
                        .body(Map.of(
                                "message",
                                "Only community admins can access residents"
                        ));
            }

            if (currentUser.getCommunity() == null ||
                    currentUser.getCommunity().getId() == null) {

                throw new RuntimeException(
                        "Community information not found"
                );
            }

            Long communityId =
                    currentUser.getCommunity().getId();

            List<User> residents =
                    userRepository.findByCommunityIdAndRole(
                            communityId,
                            "RESIDENT"
                    );

            List<Map<String, Object>> response =
                    residents.stream()
                            .map(this::userResponse)
                            .collect(Collectors.toList());

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of(
                            "message",
                            e.getMessage() != null
                                    ? e.getMessage()
                                    : "Unable to fetch residents"
                    ));
        }
    }


    // =========================
    // GET RESIDENT BY EMAIL
    // =========================

    @GetMapping("/resident")
    public ResponseEntity<?> getResidentByEmail(
            @RequestParam String email) {

        try {

            User currentUser =
                    authenticationService.getCurrentUser();

            if (!"ADMIN".equalsIgnoreCase(currentUser.getRole())) {

                return ResponseEntity
                        .status(HttpStatus.FORBIDDEN)
                        .body(Map.of(
                                "message",
                                "Only community admins can access resident details"
                        ));
            }

            if (currentUser.getCommunity() == null ||
                    currentUser.getCommunity().getId() == null) {

                throw new RuntimeException(
                        "Community information not found"
                );
            }

            User resident =
                    userRepository
                            .findByEmail(email.trim())
                            .orElseThrow(() ->
                                    new RuntimeException(
                                            "Resident not found"
                                    )
                            );

            if (!"RESIDENT".equalsIgnoreCase(resident.getRole())) {

                throw new RuntimeException(
                        "User is not a resident"
                );
            }

            if (resident.getCommunity() == null ||
                    !resident.getCommunity().getId()
                            .equals(currentUser.getCommunity().getId())) {

                throw new RuntimeException(
                        "Resident does not belong to your community"
                );
            }

            return ResponseEntity.ok(
                    userResponse(resident)
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of(
                            "message",
                            e.getMessage() != null
                                    ? e.getMessage()
                                    : "Resident not found"
                    ));
        }
    }


    // =========================
    // CHANGE PASSWORD
    // =========================

    @PutMapping("/change-password")
    public ResponseEntity<?> changePassword(
            @RequestBody ChangePasswordRequest request) {

        try {

            /*
             * IMPORTANT:
             *
             * Do NOT trust email coming from frontend.
             * Get the authenticated user's email from JWT.
             */

            String authenticatedEmail =
                    authenticationService.getCurrentUserEmail();

            request.setEmail(authenticatedEmail);

            authService.changePassword(request);

            return ResponseEntity.ok(
                    Map.of(
                            "message",
                            "Password changed successfully"
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of(
                            "message",
                            e.getMessage() != null
                                    ? e.getMessage()
                                    : "Unable to change password"
                    ));
        }
    }


    // =========================
    // REMOVE RESIDENT
    // =========================

    @DeleteMapping("/resident/{id}")
    public ResponseEntity<?> removeResident(
            @PathVariable Long id) {

        try {

            User currentUser =
                    authenticationService.getCurrentUser();

            if (!"ADMIN".equalsIgnoreCase(currentUser.getRole())) {

                return ResponseEntity
                        .status(HttpStatus.FORBIDDEN)
                        .body(Map.of(
                                "message",
                                "Only community admins can remove residents"
                        ));
            }

            User resident =
                    userRepository.findById(id)
                            .orElseThrow(() ->
                                    new RuntimeException(
                                            "Resident not found"
                                    )
                            );

            if (!"RESIDENT".equalsIgnoreCase(resident.getRole())) {

                throw new RuntimeException(
                        "Selected user is not a resident"
                );
            }

            if (currentUser.getCommunity() == null ||
                    resident.getCommunity() == null ||
                    !currentUser.getCommunity().getId()
                            .equals(resident.getCommunity().getId())) {

                throw new RuntimeException(
                        "Resident does not belong to your community"
                );
            }

            authService.removeResident(id);

            return ResponseEntity.ok(
                    Map.of(
                            "message",
                            "Resident removed successfully"
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of(
                            "message",
                            e.getMessage() != null
                                    ? e.getMessage()
                                    : "Unable to remove resident"
                    ));
        }
    }


    // =========================
    // UPDATE ADMIN PROFILE
    // =========================

    @PutMapping("/update-admin-profile")
    public ResponseEntity<?> updateAdminProfile(
            @RequestBody AdminProfileUpdateRequest request) {

        try {

            User currentUser =
                    authenticationService.getCurrentUser();

            if (!"ADMIN".equalsIgnoreCase(currentUser.getRole())) {

                return ResponseEntity
                        .status(HttpStatus.FORBIDDEN)
                        .body(Map.of(
                                "message",
                                "Only community admins can update this profile"
                        ));
            }

            /*
             * Do not trust email from frontend.
             * Use authenticated user's email.
             */

            request.setEmail(
                    authenticationService.getCurrentUserEmail()
            );

            User admin =
                    authService.updateAdminProfile(request);

            return ResponseEntity.ok(
                    userResponse(admin)
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(
                            Map.of(
                                    "message",
                                    e.getMessage() != null
                                            ? e.getMessage()
                                            : "Unable to update admin profile"
                            )
                    );
        }
    }


    // =========================
    // UPDATE RESIDENT
    // =========================

    @PutMapping("/resident/{id}")
    public ResponseEntity<?> updateResident(
            @PathVariable Long id,
            @RequestBody ResidentUpdateRequest request) {

        try {

            User currentUser =
                    authenticationService.getCurrentUser();

            if (!"ADMIN".equalsIgnoreCase(currentUser.getRole())) {

                return ResponseEntity
                        .status(HttpStatus.FORBIDDEN)
                        .body(Map.of(
                                "message",
                                "Only community admins can update residents"
                        ));
            }

            User resident =
                    userRepository.findById(id)
                            .orElseThrow(() ->
                                    new RuntimeException(
                                            "Resident not found"
                                    )
                            );

            if (!"RESIDENT".equalsIgnoreCase(resident.getRole())) {

                throw new RuntimeException(
                        "Selected user is not a resident"
                );
            }

            if (currentUser.getCommunity() == null ||
                    resident.getCommunity() == null ||
                    !currentUser.getCommunity().getId()
                            .equals(resident.getCommunity().getId())) {

                throw new RuntimeException(
                        "Resident does not belong to your community"
                );
            }

            request.setId(id);

            User updatedResident =
                    authService.updateResident(request);

            return ResponseEntity.ok(
                    userResponse(updatedResident)
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of(
                            "message",
                            e.getMessage() != null
                                    ? e.getMessage()
                                    : "Unable to update resident"
                    ));
        }
    }


    // =========================================================
    // USER RESPONSE HELPER
    // =========================================================

    private Map<String, Object> userResponse(User user) {

        Map<String, Object> response =
                new java.util.HashMap<>();

        response.put("id", user.getId());
        response.put("fullName", user.getFullName());
        response.put("email", user.getEmail());
        response.put("mobile", user.getMobile());
        response.put("role", user.getRole());
        response.put("flatNumber", user.getFlatNumber());
        response.put("meterNumber", user.getMeterNumber());
        response.put("enabled", user.getEnabled());
        response.put(
                "verificationStatus",
                user.getVerificationStatus()
        );
        String rejectionReason = null;

        if ("ADMIN".equalsIgnoreCase(user.getRole())) {

            rejectionReason =
                    adminRegistrationRequestRepository
                            .findByEmailIgnoreCase(
                                    user.getEmail()
                            )
                            .map(request ->
                                    request.getRejectionReason()
                            )
                            .orElse(null);
        }

        response.put(
                "rejectionReason",
                rejectionReason
        );

        if (user.getCommunity() != null) {

            response.put(
                    "community",
                    Map.of(
                            "id",
                            user.getCommunity().getId(),
                            "communityName",
                            user.getCommunity().getCommunityName()
                    )
            );

        } else {

            response.put("community", null);
        }

        return response;
    }

    @GetMapping("/main-admin/monthly-water-usage")
    public ResponseEntity<?> getMainAdminMonthlyWaterUsage() {

        try {

            return ResponseEntity.ok(
                    authService.getMainAdminMonthlyWaterUsage()
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(
                            Map.of(
                                    "message",
                                    e.getMessage()
                            )
                    );

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(
                            Map.of(
                                    "message",
                                    "Unable to fetch platform water usage"
                            )
                    );
        }
    }

    @GetMapping("/main-admin/water-summary")
    public ResponseEntity<?> getMainAdminWaterSummary() {

        try {

            return ResponseEntity.ok(
                    authService.getMainAdminWaterSummary()
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(
                            Map.of(
                                    "message",
                                    e.getMessage() != null
                                            ? e.getMessage()
                                            : "Unable to fetch platform water summary"
                            )
                    );

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(
                            Map.of(
                                    "message",
                                    "Unable to fetch platform water summary"
                            )
                    );
        }
    }


// =========================================================
// MAIN ADMIN LOGIN
// =========================================================

    @PostMapping("/login/main-admin")
    public ResponseEntity<?> mainAdminLogin(
            @RequestBody Map<String, String> data) {

        try {

            String email = data.get("email");
            String password = data.get("password");

            if (email == null || email.isBlank()) {

                return ResponseEntity
                        .badRequest()
                        .body(
                                Map.of(
                                        "message",
                                        "Email is required"
                                )
                        );
            }

            if (password == null || password.isBlank()) {

                return ResponseEntity
                        .badRequest()
                        .body(
                                Map.of(
                                        "message",
                                        "Password is required"
                                )
                        );
            }

            User mainAdmin =
                    authService.mainAdminLogin(
                            email.trim(),
                            password
                    );

            // Main Admin does not belong to any community
            String token =
                    jwtService.generateToken(
                            mainAdmin.getId(),
                            mainAdmin.getEmail(),
                            mainAdmin.getRole(),
                            null
                    );

            Map<String, Object> response =
                    userResponse(mainAdmin);

            response.put("token", token);

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(
                            Map.of(
                                    "message",
                                    e.getMessage() != null
                                            ? e.getMessage()
                                            : "Invalid email or password"
                            )
                    );
        }
    }

    // =====================================================
// FORGOT PASSWORD
// =====================================================

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(
            @RequestBody ForgotPasswordRequest request) {

        try {

            authService.forgotPassword(request);

            return ResponseEntity.ok(
                    Map.of(
                            "message",
                            "If an account exists with this email, "
                                    + "a password reset link has been sent."
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity.badRequest().body(
                    Map.of(
                            "message",
                            e.getMessage()
                    )
            );
        }
    }


// =====================================================
// RESET PASSWORD
// =====================================================

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(
            @RequestBody ResetPasswordRequest request) {

        try {

            authService.resetPassword(request);

            return ResponseEntity.ok(
                    Map.of(
                            "message",
                            "Password has been reset successfully."
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity.badRequest().body(
                    Map.of(
                            "message",
                            e.getMessage()
                    )
            );
        }
    }
    // =========================================================
// MAIN ADMIN - PENDING ADMIN REGISTRATIONS
// =========================================================

    @GetMapping(
            "/main-admin/admin-registration-requests"
    )
    public ResponseEntity<?> getPendingAdminRegistrations() {

        return ResponseEntity.ok(
                adminRegistrationRequestService
                        .getPendingRequests()
        );
    }


// =========================================================
// MAIN ADMIN - VIEW REQUEST
// =========================================================

    @GetMapping(
            "/main-admin/admin-registration-requests/{id}"
    )
    public ResponseEntity<?> getAdminRegistrationRequest(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                adminRegistrationRequestService
                        .getRequest(id)
        );
    }


// =========================================================
// MAIN ADMIN - GOVERNMENT ID
// =========================================================

    @GetMapping(
            "/main-admin/admin-registration-requests/{id}/government-id"
    )
    public ResponseEntity<byte[]> getGovernmentIdDocument(
            @PathVariable Long id) {

        var request =
                adminRegistrationRequestService
                        .getRequest(id);

        return ResponseEntity.ok()
                .header(
                        "Content-Type",
                        request.getGovernmentIdDocumentType()
                )
                .header(
                        "Content-Disposition",
                        "inline; filename=\"" +
                                request.getGovernmentIdDocumentName() +
                                "\""
                )
                .body(
                        request.getGovernmentIdDocument()
                );
    }


// =========================================================
// MAIN ADMIN - COMMUNITY PROOF
// =========================================================

    @GetMapping(
            "/main-admin/admin-registration-requests/{id}/community-proof"
    )
    public ResponseEntity<byte[]> getCommunityProofDocument(
            @PathVariable Long id) {

        var request =
                adminRegistrationRequestService
                        .getRequest(id);

        return ResponseEntity.ok()
                .header(
                        "Content-Type",
                        request.getCommunityProofDocumentType()
                )
                .header(
                        "Content-Disposition",
                        "inline; filename=\"" +
                                request.getCommunityProofDocumentName() +
                                "\""
                )
                .body(
                        request.getCommunityProofDocument()
                );
    }


// =========================================================
// MAIN ADMIN - APPROVE
// =========================================================

    @PutMapping(
            "/main-admin/admin-registration-requests/{id}/approve"
    )
    public ResponseEntity<?> approveAdminRegistration(
            @PathVariable Long id) {

        try {

            adminRegistrationRequestService
                    .approveRequest(id);

            return ResponseEntity.ok(
                    Map.of(
                            "message",
                            "Community Admin registration approved successfully."
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(
                            Map.of(
                                    "message",
                                    e.getMessage()
                            )
                    );
        }
    }


// =========================================================
// MAIN ADMIN - REJECT
// =========================================================

    @PutMapping(
            "/main-admin/admin-registration-requests/{id}/reject"
    )
    public ResponseEntity<?> rejectAdminRegistration(
            @PathVariable Long id,
            @RequestBody Map<String, String> requestBody) {

        try {

            String rejectionReason =
                    requestBody.get(
                            "rejectionReason"
                    );

            adminRegistrationRequestService
                    .rejectRequest(
                            id,
                            rejectionReason
                    );

            return ResponseEntity.ok(
                    Map.of(
                            "message",
                            "Community Admin registration rejected."
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(
                            Map.of(
                                    "message",
                                    e.getMessage()
                            )
                    );
        }
    }
}
