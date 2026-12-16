package com.wm.wm.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.javamail.MimeMessageHelper;
@Service
public class EmailService {
    @Value("${spring.mail.username}")
    private String senderEmail;
    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendResidentInvitation(
            String email,
            String residentName,
            String flatNumber,
            String meterNumber,
            String communityName,
            String adminName,
            String invitationToken) {

        // Password creation link
        String link =
                "http://localhost:5173/resident/set-password?token="
                        + invitationToken;


        SimpleMailMessage message =
                new SimpleMailMessage();


        // Resident email
        message.setTo(email);


        // Sender display name
        message.setFrom("Water Master <" + senderEmail + ">");


        // Email subject
        message.setSubject(
                "Welcome to Water Master - Activate Your Account"
        );


        // Email content
        message.setText(

                "Water Master\n"
                        + "────────────────────────────────\n\n"

                        + "Welcome to Water Master, "
                        + residentName
                        + "!\n\n"

                        + "You have been added as a resident of "
                        + communityName
                        + ".\n\n"


                        + "Your account details:\n\n"

                        + "Name       : "
                        + residentName
                        + "\n"

                        + "Flat No.   : "
                        + flatNumber
                        + "\n"

                        + "Meter No.  : "
                        + meterNumber
                        + "\n"

                        + "Email      : "
                        + email
                        + "\n\n"


                        + "Community Admin:\n"
                        + adminName
                        + "\n\n"


                        + "To activate your account, please create "
                        + "your password using the link below:\n\n"

                        + "Create Password:\n"
                        + link
                        + "\n\n"


                        + "Password Requirements:\n"
                        + "• Minimum 6 characters\n\n"


                        + "After creating your password, you can log in "
                        + "to the Resident Portal using your email and password.\n\n"


                        + "Regards,\n"
                        + "Water Master Team"
        );


        // Send email
        mailSender.send(message);
    }


    public void sendAlertEmail(
            String email,
            String subject,
            String message) {

        SimpleMailMessage alertMessage =
                new SimpleMailMessage();

        alertMessage.setTo(email);

        alertMessage.setFrom(
                "Water Master <" + senderEmail + ">"
        );

        alertMessage.setSubject(subject);

        alertMessage.setText(message);

        mailSender.send(alertMessage);
    }


    public void sendProfileUpdateEmail(
            String email,
            String residentName,
            String communityName,
            java.util.List<String> changes) {

        SimpleMailMessage profileMessage =
                new SimpleMailMessage();

        profileMessage.setTo(email);

        profileMessage.setFrom(
                "Water Master <" + senderEmail + ">"
        );

        profileMessage.setSubject(
                "WaterMaster – Your Profile Has Been Updated"
        );

        String changesText =
                String.join("\n", changes);

        profileMessage.setText(

                "Water Master\n"
                        + "────────────────────────────────\n\n"

                        + "Dear " + residentName + ",\n\n"

                        + "Your profile information has been updated "
                        + "by the Community Administrator in the "
                        + "Water Master system.\n\n"

                        + "The following changes have been made "
                        + "to your resident profile:\n\n"

                        + "Profile Changes:\n"
                        + changesText
                        + "\n\n"

                        + "These changes have been successfully "
                        + "updated in your Water Master account.\n\n"

                        + "Please log in to the Water Master Resident "
                        + "Portal to review your updated profile information.\n\n"

                        + "If you did not expect these changes or believe "
                        + "any of the information is incorrect, please "
                        + "contact your Community Administrator through "
                        + "the Water Master portal.\n\n"

                        + "Community: "
                        + communityName
                        + "\n\n"

                        + "Regards,\n"
                        + "Water Master Team"
        );

        mailSender.send(profileMessage);
    }


    // =====================================================
    // SEND METER READING RECORDED EMAIL
    // =====================================================

    public void sendMeterReadingRecordedEmail(
            String email,
            String residentName,
            String meterNumber,
            String readingDate,

            double monthlyUsage,
            String communityName) {

        SimpleMailMessage meterReadingMessage =
                new SimpleMailMessage();

        meterReadingMessage.setTo(email);

        meterReadingMessage.setFrom(
                "Water Master <" + senderEmail + ">"
        );

        meterReadingMessage.setSubject(
                "WaterMaster – Meter Reading Recorded Successfully"
        );

        meterReadingMessage.setText(

                "Water Master\n"
                        + "────────────────────────────────\n\n"

                        + "Dear " + residentName + ",\n\n"

                        + "Your water meter reading has been recorded "
                        + "successfully in the Water Master system.\n\n"

                        + "Water Usage Details:\n\n"

                        + "Reading Date    : "
                        + readingDate
                        + "\n"

                        + "Meter Number    : "
                        + meterNumber
                        + "\n"

                        + "Monthly Usage   : "
                        + monthlyUsage
                        + " kL\n\n"

                        + "The above monthly water usage has been successfully "
                        + "recorded for your account and will be considered "
                        + "for your water usage monitoring and billing.\n\n"

                        + "Please log in to the Water Master Resident Portal "
                        + "to view your complete water usage history.\n\n"

                        + "If you believe that the recorded usage details are "
                        + "incorrect, please contact your Community Administrator "
                        + "through the Water Master portal.\n\n"

                        + "Community: "
                        + communityName
                        + "\n\n"

                        + "Regards,\n"
                        + "Water Master Team"
        );

        mailSender.send(meterReadingMessage);
    }




    // ==========================================
// SEND ANNOUNCEMENT EMAIL
// ==========================================

    public void sendAnnouncementEmail(
            String email,
            String residentName,
            String title,
            String announcementMessage,
            String communityName,
            String priority
    ) {

        SimpleMailMessage message =
                new SimpleMailMessage();

        message.setTo(email);

        message.setSubject(
                "New Announcement - " + communityName
        );

        message.setText(
                "Dear " + residentName + ",\n\n"
                        + "A new announcement has been posted "
                        + "by your community.\n\n"
                        + "Community: " + communityName + "\n"
                        + "Priority: " + priority + "\n\n"
                        + "Title: " + title + "\n\n"
                        + announcementMessage
                        + "\n\n"
                        + "Please check your WaterMaster account "
                        + "for more details.\n\n"
                        + "Regards,\n"
                        + "WaterMaster Team"
        );

        mailSender.send(message);
    }


    // =====================================================
    // SEND BULK WATER PURCHASE EMAIL
    // =====================================================

    public void sendBulkWaterPurchaseEmail(
            String email,
            String residentName,
            String purchaseDate,
            String volumeLiters,
            String purchaseType,
            String supplierName,
            String billingCycleName,
            String totalCost,
            String communityName) {

        SimpleMailMessage bulkPurchaseMessage =
                new SimpleMailMessage();

        bulkPurchaseMessage.setTo(email);

        bulkPurchaseMessage.setFrom(
                "Water Master <" + senderEmail + ">"
        );

        bulkPurchaseMessage.setSubject(
                "WaterMaster – Bulk Water Purchase Recorded"
        );

        bulkPurchaseMessage.setText(

                "Water Master\n"
                        + "────────────────────────────────\n\n"

                        + "Dear " + residentName + ",\n\n"

                        + "This is to inform you that a bulk water purchase "
                        + "has been recorded for your community in the "
                        + "Water Master system.\n\n"

                        + "Bulk Water Purchase Details:\n\n"

                        + "Purchase Date      : "
                        + purchaseDate
                        + "\n"

                        + "Quantity Purchased : "
                        + volumeLiters
                        + " L\n"

                        + "Purchase Type      : "
                        + purchaseType
                        + "\n"

                        + "Supplier            : "
                        + supplierName
                        + "\n"

                        + "Billing Cycle       : "
                        + billingCycleName
                        + "\n"

                        + "Total Cost          : ₹"
                        + totalCost
                        + "\n\n"

                        + "This information is provided for your "
                        + "reference regarding the water purchase "
                        + "recorded for your community.\n\n"

                        + "Community: "
                        + communityName
                        + "\n\n"

                        + "Regards,\n"
                        + "Water Master Team"
        );

        mailSender.send(bulkPurchaseMessage);
    }
    // =====================================================
// SEND HIGH WATER USAGE EMAIL
// =====================================================

    public void sendHighWaterUsageEmail(
            String email,
            String residentName,
            String meterNumber,
            String readingDate,
            double monthlyUsage,
            String threshold,
            String communityName) {

        SimpleMailMessage highUsageMessage =
                new SimpleMailMessage();

        highUsageMessage.setTo(email);

        highUsageMessage.setFrom(
                "Water Master <" + senderEmail + ">"
        );

        highUsageMessage.setSubject(
                "WaterMaster – High Water Usage Alert"
        );

        highUsageMessage.setText(

                "Water Master\n"
                        + "────────────────────────────────\n\n"

                        + "Dear " + residentName + ",\n\n"

                        + "This is to inform you that your recent "
                        + "water consumption has exceeded the "
                        + "configured high water usage threshold "
                        + "for your community.\n\n"

                        + "High Water Usage Details:\n\n"

                        + "Meter Number     : "
                        + meterNumber
                        + "\n"

                        + "Reading Date     : "
                        + readingDate
                        + "\n"

                        + "Water Usage      : "
                        + monthlyUsage
                        + " kL\n"

                        + "Configured Limit : "
                        + threshold
                        + " kL\n\n"

                        + "Your current water usage is above the "
                        + "configured limit. Please review your "
                        + "recent water consumption and ensure that "
                        + "water is being used appropriately.\n\n"

                        + "If you notice any unusual increase in "
                        + "consumption or suspect a possible water "
                        + "leakage, please check the water connections "
                        + "and fixtures in your household.\n\n"

                        + "You can log in to the Water Master Resident "
                        + "Portal to view your complete water usage "
                        + "and meter reading history.\n\n"

                        + "Community: "
                        + communityName
                        + "\n\n"

                        + "Regards,\n"
                        + "Water Master Team"
        );

        mailSender.send(highUsageMessage);
    }
    // =====================================================
// SEND BILL GENERATED EMAIL WITH PDF ATTACHMENT
// =====================================================

    public void sendBillGeneratedEmail(
            String email,
            String residentName,
            String billingCycleName,
            String totalAmount,
            String dueDate,
            String status,
            String communityName,
            byte[] pdfBytes,
            String invoiceNumber) {

        try {

            MimeMessage billMessage =
                    mailSender.createMimeMessage();

            MimeMessageHelper helper =
                    new MimeMessageHelper(
                            billMessage,
                            true
                    );

            helper.setTo(email);

            helper.setFrom(
                    "Water Master <" + senderEmail + ">"
            );

            helper.setSubject(
                    "WaterMaster – Your Water Bill for "
                            + billingCycleName
                            + " Has Been Generated"
            );

            helper.setText(

                    "Water Master\n"
                            + "────────────────────────────────\n\n"

                            + "Dear " + residentName + ",\n\n"

                            + "Your water bill for "
                            + billingCycleName
                            + " has been generated "
                            + "successfully in the Water Master system.\n\n"

                            + "Bill Summary:\n\n"

                            + "Billing Month : "
                            + billingCycleName
                            + "\n"

                            + "Bill Amount   : ₹"
                            + totalAmount
                            + "\n"

                            + "Due Date      : "
                            + dueDate
                            + "\n"

                            + "Bill Status   : "
                            + status
                            + "\n\n"

                            + "Your detailed water bill is attached "
                            + "to this email as a PDF.\n\n"

                            + "The attached bill contains the complete "
                            + "billing details, including your resident "
                            + "information, meter details, water "
                            + "consumption, applicable tariff charges, "
                            + "and total amount payable.\n\n"

                            + "Please keep this bill for your records "
                            + "and make the payment before the due date.\n\n"

                            + "You can also log in to the Water Master "
                            + "Resident Portal to view your bill and "
                            + "payment details.\n\n"

                            + "Community: "
                            + communityName
                            + "\n\n"

                            + "Regards,\n"
                            + "Water Master Team"
            );

            helper.addAttachment(
                    "WaterMaster-Bill-"
                            + invoiceNumber
                            + ".pdf",
                    new org.springframework.core.io.ByteArrayResource(
                            pdfBytes
                    )
            );

            mailSender.send(billMessage);

        } catch (MessagingException e) {

            throw new RuntimeException(
                    "Unable to send bill generated email",
                    e
            );
        }
    }
    // =====================================================
// SEND BILL DUE REMINDER EMAIL
// =====================================================

    public void sendBillDueReminderEmail(
            String email,
            String residentName,
            String billingCycleName,
            String totalAmount,
            String dueDate,
            String status,
            String communityName) {

        SimpleMailMessage reminderMessage =
                new SimpleMailMessage();

        reminderMessage.setTo(email);

        reminderMessage.setFrom(
                "Water Master <" + senderEmail + ">"
        );

        reminderMessage.setSubject(
                "WaterMaster – Reminder: Your Water Bill Payment Is Due Soon"
        );

        reminderMessage.setText(

                "Water Master\n"
                        + "────────────────────────────────\n\n"

                        + "Dear " + residentName + ",\n\n"

                        + "This is a reminder that your water bill "
                        + "is due soon.\n\n"

                        + "Bill Details:\n\n"

                        + "Billing Month : "
                        + billingCycleName
                        + "\n"

                        + "Bill Amount   : ₹"
                        + totalAmount
                        + "\n"

                        + "Due Date      : "
                        + dueDate
                        + "\n"

                        + "Bill Status   : "
                        + status
                        + "\n\n"

                        + "Your water bill of ₹"
                        + totalAmount
                        + " is due on "
                        + dueDate
                        + ".\n"

                        + "Please make the payment before the due "
                        + "date to avoid any applicable payment delay "
                        + "charges or late fees.\n\n"

                        + "You can log in to the Water Master Resident "
                        + "Portal to view your complete bill details "
                        + "and make the payment.\n\n"

                        + "Community: "
                        + communityName
                        + "\n\n"

                        + "Regards,\n"
                        + "Water Master Team"
        );

        mailSender.send(reminderMessage);
    }
    public void sendPaymentSuccessEmail(
            String email,
            String residentName,
            String invoiceNumber,
            String billingCycleName,
            String paymentDate,
            String paymentAmount,
            String paymentMethod,
            String referenceNumber,
            String paymentStatus,
            String remainingAmount,
            String communityName,
            byte[] pdfBytes) {

        try {

            MimeMessage paymentMessage =
                    mailSender.createMimeMessage();

            MimeMessageHelper helper =
                    new MimeMessageHelper(
                            paymentMessage,
                            true
                    );

            helper.setTo(email);

            helper.setFrom(
                    "Water Master <" + senderEmail + ">"
            );

            helper.setSubject(
                    "WaterMaster – Payment Successful for Your Water Bill"
            );

            helper.setText(
                    "Water Master\n"
                            + "────────────────────────────────\n\n"
                            + "Dear " + residentName + ",\n\n"
                            + "Your water bill payment has been successfully "
                            + "completed in the Water Master system.\n\n"

                            + "Payment Details:\n\n"

                            + "Invoice Number : "
                            + invoiceNumber
                            + "\n"

                            + "Billing Month  : "
                            + billingCycleName
                            + "\n"

                            + "Payment Date   : "
                            + paymentDate
                            + "\n"

                            + "Payment Amount : ₹"
                            + paymentAmount
                            + "\n"

                            + "Payment Method : "
                            + paymentMethod
                            + "\n"

                            + "Reference No.  : "
                            + referenceNumber
                            + "\n"

                            + "Payment Status : "
                            + paymentStatus
                            + "\n"

                            + "Remaining Due  : ₹"
                            + remainingAmount
                            + "\n\n"

                            + "Your payment has been successfully recorded "
                            + "against the above water bill.\n\n"

                            + "A payment receipt is attached to this email "
                            + "as a PDF for your records.\n\n"

                            + "You can log in to the Water Master Resident Portal "
                            + "to view your bill and payment history.\n\n"

                            + "Community: "
                            + communityName
                            + "\n\n"

                            + "Regards,\n"
                            + "Water Master Team"
            );

            helper.addAttachment(
                    "WaterMaster-Payment-Receipt-"
                            + invoiceNumber
                            + ".pdf",
                    new org.springframework.core.io.ByteArrayResource(
                            pdfBytes
                    )
            );

            mailSender.send(paymentMessage);

        } catch (MessagingException e) {

            throw new RuntimeException(
                    "Unable to send payment success email",
                    e
            );
        }
    }
    // =====================================================
// SEND PAYMENT DELAY / LATE FEE EMAIL
// =====================================================

    public void sendPaymentDelayLateFeeEmail(
            String email,
            String residentName,
            String billingCycleName,
            String invoiceNumber,
            String totalAmount,
            String dueDate,
            String delayDays,
            String lateFee,
            String status,
            String communityName) {

        SimpleMailMessage lateFeeMessage =
                new SimpleMailMessage();

        lateFeeMessage.setTo(email);

        lateFeeMessage.setFrom(
                "Water Master <" + senderEmail + ">"
        );

        lateFeeMessage.setSubject(
                "WaterMaster – Payment Delay / Late Fee Notice"
        );

        lateFeeMessage.setText(

                "Water Master\n"
                        + "────────────────────────────────\n\n"

                        + "Dear " + residentName + ",\n\n"

                        + "This is to inform you that your water bill "
                        + "payment is overdue.\n\n"

                        + "Payment Delay Details:\n\n"

                        + "Billing Month    : "
                        + billingCycleName
                        + "\n"

                        + "Invoice Number  : "
                        + invoiceNumber
                        + "\n"

                        + "Bill Amount     : ₹"
                        + totalAmount
                        + "\n"

                        + "Due Date        : "
                        + dueDate
                        + "\n"

                        + "Days Overdue    : "
                        + delayDays
                        + " days\n"

                        + "Late Fee Added  : ₹"
                        + lateFee
                        + "\n"

                        + "Bill Status     : "
                        + status
                        + "\n\n"

                        + "A late fee of ₹"
                        + lateFee
                        + " has been added to your water bill "
                        + "based on the applicable payment delay slab.\n\n"

                        + "Please make the payment as soon as possible "
                        + "to avoid further late fees or payment delay charges.\n\n"

                        + "You can log in to the Water Master Resident "
                        + "Portal to view your complete bill details "
                        + "and make the payment.\n\n"

                        + "Community: "
                        + communityName
                        + "\n\n"

                        + "Regards,\n"
                        + "Water Master Team"
        );

        mailSender.send(lateFeeMessage);
    }

// =====================================================
// SEND PASSWORD RESET EMAIL
// =====================================================

    public void sendPasswordResetEmail(
            String email,
            String resetLink) {

        SimpleMailMessage resetMessage =
                new SimpleMailMessage();

        resetMessage.setTo(email);

        resetMessage.setFrom(
                "Water Master <" + senderEmail + ">"
        );

        resetMessage.setSubject(
                "WaterMaster – Reset Your Password"
        );

        resetMessage.setText(

                "Water Master\n"
                        + "────────────────────────────────\n\n"

                        + "Hello,\n\n"

                        + "We received a request to reset the password "
                        + "for your Water Master account.\n\n"

                        + "To create a new password, please use the "
                        + "secure link below:\n\n"

                        + "Reset Password:\n"
                        + resetLink
                        + "\n\n"

                        + "This password reset link is valid for "
                        + "30 minutes and can be used only once.\n\n"

                        + "If you did not request a password reset, "
                        + "you can safely ignore this email. Your "
                        + "current password will remain unchanged.\n\n"

                        + "For security reasons, please do not share "
                        + "this link with anyone.\n\n"

                        + "Regards,\n"
                        + "Water Master Team"
        );

        mailSender.send(resetMessage);
    }

}