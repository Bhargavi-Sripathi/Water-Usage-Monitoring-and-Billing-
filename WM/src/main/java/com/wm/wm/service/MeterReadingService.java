package com.wm.wm.service;

import com.wm.wm.dto.MeterReadingRequest;
import com.wm.wm.entity.MeterReading;
import com.wm.wm.entity.Notification;
import com.wm.wm.entity.User;
import com.wm.wm.repository.MeterReadingRepository;
import com.wm.wm.repository.NotificationRepository;
import com.wm.wm.repository.UserRepository;
import org.springframework.stereotype.Service;
import com.wm.wm.repository.BillingCycleRepository;
import com.wm.wm.repository.InvoiceRepository;
import java.util.List;
import com.wm.wm.entity.BillingCycle;
@Service
public class MeterReadingService {

    private final MeterReadingRepository meterReadingRepository;
    private final UserRepository userRepository;
    private final AlertEngineService alertEngineService;
    private final NotificationRepository notificationRepository;
    private final EmailService emailService;
    private final AuthenticationService authenticationService;
    private final RecommendationService recommendationService;
    private final BillingCycleRepository billingCycleRepository;
    private final InvoiceRepository invoiceRepository;
    public MeterReadingService(
            MeterReadingRepository meterReadingRepository,
            UserRepository userRepository,
            AlertEngineService alertEngineService,
            NotificationRepository notificationRepository,
            EmailService emailService,
            AuthenticationService authenticationService,
            RecommendationService recommendationService,
            BillingCycleRepository billingCycleRepository,
            InvoiceRepository invoiceRepository) {

        this.meterReadingRepository = meterReadingRepository;
        this.userRepository = userRepository;
        this.alertEngineService = alertEngineService;
        this.notificationRepository = notificationRepository;
        this.emailService = emailService;
        this.authenticationService = authenticationService;
        this.recommendationService = recommendationService;
        this.billingCycleRepository = billingCycleRepository;
        this.invoiceRepository = invoiceRepository;
    }


    // =====================================================
    // ADD METER READING
    // =====================================================

    public MeterReading addReading(
            MeterReadingRequest request) {

        // -------------------------------------------------
        // BASIC VALIDATION
        // -------------------------------------------------

        if (request.getResidentId() == null) {

            throw new IllegalArgumentException(
                    "Resident is required"
            );
        }

        if (request.getCommunityId() == null) {

            throw new IllegalArgumentException(
                    "Community is required"
            );
        }

        if (request.getCurrentReading() == null) {

            throw new IllegalArgumentException(
                    "Current reading is required"
            );
        }

        if (request.getReadingDate() == null) {

            throw new IllegalArgumentException(
                    "Reading date is required"
            );
        }


        // -------------------------------------------------
        // GET AUTHENTICATED USER
        // -------------------------------------------------

        User currentUser =
                authenticationService.getCurrentUser();


        // -------------------------------------------------
        // VALIDATE ADMIN ROLE
        // -------------------------------------------------

        if (!"ADMIN".equals(currentUser.getRole()) &&
                !"COMMUNITY_ADMIN".equals(currentUser.getRole()) &&
                !"MAIN_ADMIN".equals(currentUser.getRole())) {

            throw new IllegalArgumentException(
                    "Only admins can add meter readings"
            );
        }


        // -------------------------------------------------
        // VALIDATE ADMIN COMMUNITY
        // -------------------------------------------------

        if (currentUser.getCommunity() == null ||
                currentUser.getCommunity().getId() == null) {

            throw new IllegalArgumentException(
                    "Admin community information not found"
            );
        }


        Long currentCommunityId =
                currentUser.getCommunity().getId();


        // -------------------------------------------------
        // PREVENT CROSS-COMMUNITY ACCESS
        // -------------------------------------------------

        if (!currentCommunityId.equals(
                request.getCommunityId())) {

            throw new IllegalArgumentException(
                    "You cannot add readings for another community"
            );
        }


        // -------------------------------------------------
        // FIND RESIDENT
        // -------------------------------------------------

        User resident =
                userRepository
                        .findById(request.getResidentId())
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Resident not found"
                                )
                        );


        // -------------------------------------------------
        // VALIDATE ROLE
        // -------------------------------------------------

        if (!"RESIDENT".equals(resident.getRole())) {

            throw new IllegalArgumentException(
                    "Selected user is not a resident"
            );
        }


        // -------------------------------------------------
        // VALIDATE RESIDENT COMMUNITY
        // -------------------------------------------------

        if (resident.getCommunity() == null ||
                resident.getCommunity().getId() == null) {

            throw new IllegalArgumentException(
                    "Resident community information not found"
            );
        }


        Long residentCommunityId =
                resident.getCommunity().getId();


        if (!residentCommunityId.equals(
                request.getCommunityId())) {

            throw new IllegalArgumentException(
                    "Resident does not belong to this community"
            );
        }


        // -------------------------------------------------
        // GET METER AND FLAT
        // -------------------------------------------------

        String meterNumber =
                resident.getMeterNumber();

        String flatNumber =
                resident.getFlatNumber();


        if (meterNumber == null ||
                meterNumber.isBlank()) {

            throw new IllegalArgumentException(
                    "Resident does not have a meter number"
            );
        }


        // -------------------------------------------------
        // DUPLICATE READING CHECK
        // COMMUNITY + METER + DATE
        // -------------------------------------------------

        if (meterReadingRepository
                .existsByMeterNumberAndResidentCommunityIdAndReadingDate(
                        meterNumber,
                        request.getCommunityId(),
                        request.getReadingDate()
                )) {

            throw new IllegalArgumentException(
                    "Reading already exists for this meter and date"
            );
        }


        // -------------------------------------------------
// ACTUAL MONTHLY USAGE
// -------------------------------------------------

        double currentReading =
                request.getCurrentReading();

        if (currentReading < 0) {
            throw new IllegalArgumentException(
                    "Monthly usage cannot be negative"
            );
        }

        double monthlyUsage =
                currentReading;


        // -------------------------------------------------
        // CREATE READING
        // -------------------------------------------------

        MeterReading reading =
                new MeterReading();


        reading.setResident(resident);

        reading.setMeterNumber(
                meterNumber
        );

        reading.setFlatNumber(
                flatNumber
        );



        reading.setCurrentReading(
                currentReading
        );

        reading.setMonthlyUsage(
                monthlyUsage
        );

        reading.setReadingDate(
                request.getReadingDate()
        );


        // -------------------------------------------------
        // SAVE
        // -------------------------------------------------

        MeterReading savedReading =
                meterReadingRepository.save(
                        reading
                );

// -------------------------------------------------
// GENERATE PERSONALIZED RECOMMENDATIONS
// -------------------------------------------------

        recommendationService.generateAfterMeterReading(
                savedReading
        );
        // -------------------------------------------------
        // CREATE METER READING NOTIFICATION
        // -------------------------------------------------

        Notification notification =
                new Notification();


        notification.setCommunity(
                resident.getCommunity()
        );

        notification.setUser(
                resident
        );

        notification.setNotificationType(
                "METER_READING_RECORDED"
        );

        notification.setTitle(
                "Meter Reading Recorded"
        );

        notification.setMessage(
                "Your monthly water usage has been recorded successfully. "
                        + "Monthly usage: "
                        + monthlyUsage
                        + " kL."
        );

        notification.setSeverity(
                "INFO"
        );

        notification.setRead(
                false
        );


        notificationRepository.saveAndFlush(
                notification
        );


        // -------------------------------------------------
        // SEND METER READING EMAIL
        // -------------------------------------------------

        emailService.sendMeterReadingRecordedEmail(
                resident.getEmail(),
                resident.getFullName(),
                meterNumber,
                request.getReadingDate().toString(),
                monthlyUsage,
                resident.getCommunity().getCommunityName()
        );

        // -------------------------------------------------
        // RUN ALERT CHECKS
        // -------------------------------------------------

        alertEngineService.runAlertChecks(
                request.getCommunityId()
        );


        return savedReading;
    }


    // =====================================================
    // GET COMMUNITY READINGS
    // =====================================================

    public List<MeterReading> getReadingsByCommunity(
            Long communityId) {

        if (communityId == null) {

            throw new IllegalArgumentException(
                    "Community is required"
            );
        }


        // -------------------------------------------------
        // GET AUTHENTICATED USER
        // -------------------------------------------------

        User currentUser =
                authenticationService.getCurrentUser();


        // -------------------------------------------------
        // VALIDATE ADMIN ROLE
        // -------------------------------------------------

        if (!"ADMIN".equals(currentUser.getRole()) &&
                !"COMMUNITY_ADMIN".equals(currentUser.getRole()) &&
                !"MAIN_ADMIN".equals(currentUser.getRole())) {

            throw new IllegalArgumentException(
                    "Only admins can view community meter readings"
            );
        }


        // -------------------------------------------------
        // VALIDATE ADMIN COMMUNITY
        // -------------------------------------------------

        if (currentUser.getCommunity() == null ||
                currentUser.getCommunity().getId() == null) {

            throw new IllegalArgumentException(
                    "Admin community information not found"
            );
        }


        // -------------------------------------------------
        // PREVENT CROSS-COMMUNITY ACCESS
        // -------------------------------------------------

        if (!currentUser.getCommunity()
                .getId()
                .equals(communityId)) {

            throw new IllegalArgumentException(
                    "You cannot access another community"
            );
        }


        return meterReadingRepository
                .findByResidentCommunityIdOrderByReadingDateDesc(
                        communityId
                );
    }


    // =====================================================
    // GET RESIDENT READINGS
    // =====================================================

    public List<MeterReading> getResidentReadings(
            Long residentId) {

        if (residentId == null) {

            throw new IllegalArgumentException(
                    "Resident is required"
            );
        }


        // -------------------------------------------------
        // GET AUTHENTICATED USER
        // -------------------------------------------------

        User currentUser =
                authenticationService.getCurrentUser();


        // -------------------------------------------------
        // RESIDENT ACCESS
        // -------------------------------------------------

        if ("RESIDENT".equals(currentUser.getRole())) {

            if (!currentUser.getId().equals(residentId)) {

                throw new IllegalArgumentException(
                        "You cannot access another resident's readings"
                );
            }
        }


        // -------------------------------------------------
        // ADMIN ACCESS
        // -------------------------------------------------

        else if ("ADMIN".equals(currentUser.getRole()) ||
                "COMMUNITY_ADMIN".equals(currentUser.getRole())) {

            User resident =
                    userRepository
                            .findById(residentId)
                            .orElseThrow(() ->
                                    new IllegalArgumentException(
                                            "Resident not found"
                                    )
                            );


            if (resident.getCommunity() == null ||
                    resident.getCommunity().getId() == null) {

                throw new IllegalArgumentException(
                        "Resident community information not found"
                );
            }


            if (currentUser.getCommunity() == null ||
                    currentUser.getCommunity().getId() == null) {

                throw new IllegalArgumentException(
                        "Admin community information not found"
                );
            }


            if (!currentUser.getCommunity()
                    .getId()
                    .equals(
                            resident.getCommunity().getId()
                    )) {

                throw new IllegalArgumentException(
                        "You cannot access another community's resident"
                );
            }
        }


        // -------------------------------------------------
        // UNAUTHORIZED ROLE
        // -------------------------------------------------



        else {

            throw new IllegalArgumentException(
                    "Unauthorized access"
            );
        }


        return meterReadingRepository
                .findByResidentIdOrderByReadingDateDescIdDesc(
                        residentId
                );
    }

    public void deleteReading(Long readingId) {

        MeterReading reading = meterReadingRepository
                .findById(readingId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Meter reading not found"
                        )
                );

        User currentUser = authenticationService.getCurrentUser();

        if (currentUser == null) {
            throw new IllegalArgumentException(
                    "User not authenticated"
            );
        }

        String role = currentUser.getRole();

        if (!"ADMIN".equals(role)
                && !"COMMUNITY_ADMIN".equals(role)
                && !"MAIN_ADMIN".equals(role)) {

            throw new IllegalArgumentException(
                    "You are not authorized to delete this meter reading"
            );
        }

        if (currentUser.getCommunity() == null
                || reading.getResident() == null
                || reading.getResident().getCommunity() == null) {

            throw new IllegalArgumentException(
                    "Community information is missing"
            );
        }

        if (!currentUser.getCommunity().getId()
                .equals(reading.getResident().getCommunity().getId())) {

            throw new IllegalArgumentException(
                    "You are not authorized to delete this meter reading"
            );
        }

        BillingCycle billingCycle = billingCycleRepository
                .findByCommunityIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                        reading.getResident().getCommunity().getId(),
                        reading.getReadingDate(),
                        reading.getReadingDate()
                )
                .orElse(null);

        if (billingCycle != null
                && invoiceRepository.existsByBillingCycleIdAndUserId(
                billingCycle.getId(),
                reading.getResident().getId()
        )) {

            throw new IllegalArgumentException(
                    "Cannot delete this meter reading because the invoice for this billing cycle has already been generated."
            );
        }

        meterReadingRepository.deleteById(readingId);
    }
}