package com.wm.wm.service;

import com.wm.wm.entity.AlertSetting;
import com.wm.wm.entity.Community;
import com.wm.wm.entity.MeterReading;
import com.wm.wm.entity.Notification;
import com.wm.wm.entity.User;
import com.wm.wm.repository.AlertSettingRepository;
import com.wm.wm.repository.CommunityRepository;
import com.wm.wm.repository.MeterReadingRepository;
import com.wm.wm.repository.NotificationRepository;
import com.wm.wm.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class AlertEngineService {

    private final UserRepository userRepository;
    private final MeterReadingRepository meterReadingRepository;
    private final AlertSettingRepository alertSettingRepository;
    private final NotificationRepository notificationRepository;
    private final CommunityRepository communityRepository;
    private final EmailService emailService;

    public AlertEngineService(
            UserRepository userRepository,
            MeterReadingRepository meterReadingRepository,
            AlertSettingRepository alertSettingRepository,
            NotificationRepository notificationRepository,
            CommunityRepository communityRepository,
            EmailService emailService) {

        this.userRepository = userRepository;
        this.meterReadingRepository = meterReadingRepository;
        this.alertSettingRepository = alertSettingRepository;
        this.notificationRepository = notificationRepository;
        this.communityRepository = communityRepository;
        this.emailService = emailService;
    }

    public void runAlertChecks(Long communityId) {

        if (communityId == null) {
            throw new RuntimeException("Community ID is required");
        }

        AlertSetting settings =
                alertSettingRepository
                        .findByCommunityId(communityId)
                        .orElseGet(() ->
                                createDefaultSettings(communityId)
                        );

        List<User> residents =
                userRepository.findByCommunityIdAndRole(
                        communityId,
                        "RESIDENT"
                );

        if (residents.isEmpty()) {
            return;
        }

        List<Double> usageValues =
                new ArrayList<>();

        /*
         * Collect latest usage of all residents
         */

        for (User resident : residents) {

            if (resident.getMeterNumber() == null ||
                    resident.getMeterNumber().isBlank()) {
                continue;
            }

            List<MeterReading> readings =
                    meterReadingRepository
                            .findByResidentIdOrderByReadingDateDescIdDesc(
                                    resident.getId()
                            );

            if (!readings.isEmpty()) {

                MeterReading latestReading =
                        readings.get(0);

                if (latestReading.getMonthlyUsage() != null) {

                    usageValues.add(
                            latestReading
                                    .getMonthlyUsage()
                                    .doubleValue()
                    );
                }
            }
        }

        if (usageValues.isEmpty()) {
            return;
        }

        /*
         * Calculate community average
         */

        double average =
                calculateAverage(usageValues);

        /*
         * Calculate standard deviation
         */

        double standardDeviation =
                calculateStandardDeviation(
                        usageValues,
                        average
                );

        /*
         * Leakage limit = Average + 2σ
         */

        double leakageLimit =
                average + (2 * standardDeviation);

        /*
         * Check every resident
         */

        for (User resident : residents) {

            if (resident.getMeterNumber() == null ||
                    resident.getMeterNumber().isBlank()) {
                continue;
            }

            List<MeterReading> readings =
                    meterReadingRepository
                            .findByResidentIdOrderByReadingDateDescIdDesc(
                                    resident.getId()
                            );

            if (readings.isEmpty()) {
                continue;
            }

            MeterReading latestReading =
                    readings.get(0);

            Double monthlyUsage =
                    latestReading.getMonthlyUsage();

            if (monthlyUsage == null) {
                continue;
            }

            double usage =
                    monthlyUsage;



            /*
             * =====================================================
             * 1. HIGH USAGE ALERT
             * =====================================================
             */

            if (Boolean.TRUE.equals(
                    settings.getThresholdAlertEnabled())
                    &&
                    monthlyUsage >
                            settings
                                    .getUsageThresholdKl()
                                    .doubleValue()) {

                String title =
                        "High Water Usage";

                String message =
                        "Your water usage is "
                                + monthlyUsage
                                + " kL, which exceeds the configured threshold of "
                                + settings
                                .getUsageThresholdKl()
                                + " kL.";

                createNotificationIfNotExists(
                        resident.getCommunity(),
                        resident,
                        "HIGH_USAGE",
                        title,
                        message,
                        "WARNING",
                        settings
                );
            }

            /*
             * =====================================================
             * 2. POTENTIAL LEAKAGE ALERT
             * =====================================================
             */

            if (Boolean.TRUE.equals(
                    settings.getLeakageDetectionEnabled())
                    &&
                    usage > leakageLimit
                    &&
                    standardDeviation > 0) {

                String title =
                        "Potential Water Leakage Detected";

                String message =
                        "Your water usage of "
                                + monthlyUsage
                                + " kL is significantly higher than the community average. "
                                + "Please check for possible water leakage.";

                createNotificationIfNotExists(
                        resident.getCommunity(),
                        resident,
                        "POTENTIAL_LEAKAGE",
                        title,
                        message,
                        "CRITICAL",
                        settings
                );
            }
        }
    }

    /*
     * =====================================================
     * CALCULATE AVERAGE
     * =====================================================
     */

    private double calculateAverage(
            List<Double> values) {

        double total = 0;

        for (Double value : values) {
            total += value;
        }

        return total / values.size();
    }

    /*
     * =====================================================
     * CALCULATE STANDARD DEVIATION
     * =====================================================
     */

    private double calculateStandardDeviation(
            List<Double> values,
            double average) {

        double squaredDifferenceTotal = 0;

        for (Double value : values) {

            double difference =
                    value - average;

            squaredDifferenceTotal +=
                    difference * difference;
        }

        double variance =
                squaredDifferenceTotal
                        / values.size();

        return Math.sqrt(variance);
    }

    /*
     * =====================================================
     * CREATE NOTIFICATION + SEND EMAIL
     * =====================================================
     */

    private void createNotificationIfNotExists(
            Community community,
            User user,
            String notificationType,
            String title,
            String message,
            String severity,
            AlertSetting settings) {

        /*
         * Check whether this notification type
         * already exists for this resident.
         */

        List<Notification> existingNotifications =
                notificationRepository
                        .findByCommunityIdAndUserIdOrderByCreatedAtDesc(
                                community.getId(),
                                user.getId()
                        );

        boolean alreadyExists =
                existingNotifications.stream()
                        .anyMatch(notification ->
                                notificationType.equals(
                                        notification.getNotificationType()
                                )
                                        &&
                                        message.equals(
                                                notification.getMessage()
                                        )
                        );

        if (alreadyExists) {
            return;
        }

        /*
         * Create in-app notification
         */

        Notification notification =
                new Notification();

        notification.setCommunity(
                community
        );

        notification.setUser(
                user
        );

        notification.setNotificationType(
                notificationType
        );

        notification.setTitle(
                title
        );

        notification.setMessage(
                message
        );

        notification.setSeverity(
                severity
        );

        notification.setRead(false);

        notificationRepository.save(
                notification
        );

        /*
         * =====================================================
         * SEND EMAIL ALERT
         * =====================================================
         */

        if (Boolean.TRUE.equals(
                settings.getEmailAlertEnabled())) {

            try {

                if ("HIGH_USAGE".equals(
                        notificationType)) {

                    /*
                     * Send detailed High Water Usage email
                     */

                    String threshold =
                            settings
                                    .getUsageThresholdKl()
                                    .setScale(
                                            2,
                                            java.math.RoundingMode.HALF_UP
                                    )
                                    .toString();

                    /*
                     * Get latest meter reading
                     * for this resident.
                     */

                    List<MeterReading> readings =
                            meterReadingRepository
                                    .findByResidentIdOrderByReadingDateDescIdDesc(
                                            user.getId()
                                    );

                    String meterNumber =
                            user.getMeterNumber();

                    String readingDate =
                            "";

                    double monthlyUsage =
                            0.0;

                    if (!readings.isEmpty()) {

                        MeterReading latestReading =
                                readings.get(0);

                        if (latestReading.getReadingDate() != null) {

                            readingDate =
                                    latestReading
                                            .getReadingDate()
                                            .toString();
                        }

                        if (latestReading.getMonthlyUsage() != null) {

                            monthlyUsage =
                                    latestReading
                                            .getMonthlyUsage();
                        }
                    }

                    emailService.sendHighWaterUsageEmail(
                            user.getEmail(),
                            user.getFullName(),
                            meterNumber,
                            readingDate,
                            monthlyUsage,
                            threshold,
                            community.getCommunityName()
                    );

                } else {

                    /*
                     * Existing generic email behavior
                     * for other alert types.
                     */

                    emailService.sendAlertEmail(
                            user.getEmail(),
                            title,
                            message
                    );
                }

                System.out.println(
                        "Alert email sent successfully to "
                                + user.getEmail()
                );

            } catch (Exception e) {

                System.err.println(
                        "Unable to send alert email to "
                                + user.getEmail()
                                + ": "
                                + e.getMessage()
                );
            }
        }
    }

    /*
     * =====================================================
     * CREATE DEFAULT ALERT SETTINGS
     * =====================================================
     */

    private AlertSetting createDefaultSettings(
            Long communityId) {

        Community community =
                communityRepository
                        .findById(communityId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Community not found"
                                )
                        );

        AlertSetting setting =
                new AlertSetting();

        setting.setCommunity(
                community
        );

        setting.setUsageThresholdKl(
                new BigDecimal("100.00")
        );

        setting.setLeakageDetectionEnabled(
                true
        );

        setting.setThresholdAlertEnabled(
                true
        );

        setting.setEmailAlertEnabled(
                true
        );

        return alertSettingRepository.save(
                setting
        );
    }
}