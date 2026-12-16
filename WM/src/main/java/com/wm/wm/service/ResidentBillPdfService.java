package com.wm.wm.service;

import com.wm.wm.entity.Invoice;
import com.wm.wm.entity.InvoiceItem;
import com.wm.wm.entity.Payment;
import com.wm.wm.entity.PaymentDelaySlab;
import com.wm.wm.repository.InvoiceItemRepository;
import com.wm.wm.repository.InvoiceRepository;
import com.wm.wm.repository.PaymentDelaySlabRepository;
import com.wm.wm.repository.PaymentRepository;
import java.util.Comparator;

import java.io.IOException;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import java.util.List;
import java.util.Locale;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ResidentBillPdfService {

    private final InvoiceRepository invoiceRepository;
    private final InvoiceItemRepository invoiceItemRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentDelaySlabRepository paymentDelaySlabRepository;

    private static final PDType1Font BOLD =
            new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);

    private static final PDType1Font NORMAL =
            new PDType1Font(Standard14Fonts.FontName.HELVETICA);

    private static final float PAGE_W =
            PDRectangle.A4.getWidth();

    private static final float PAGE_H =
            PDRectangle.A4.getHeight();

    private static final float LEFT = 42;

    private static final float RIGHT =
            PAGE_W - 42;

    private static final float CONTENT_W =
            RIGHT - LEFT;

    private static final java.awt.Color NAVY =
            new java.awt.Color(25, 55, 85);

    private static final java.awt.Color BLUE =
            new java.awt.Color(55, 105, 150);

    private static final java.awt.Color LIGHT_BLUE =
            new java.awt.Color(239, 246, 252);

    private static final java.awt.Color BORDER =
            new java.awt.Color(205, 216, 226);

    private static final java.awt.Color TEXT =
            new java.awt.Color(45, 55, 65);

    private static final java.awt.Color MUTED =
            new java.awt.Color(105, 115, 125);

    private static final java.awt.Color WHITE =
            java.awt.Color.WHITE;

    private static final java.awt.Color PAID =
            new java.awt.Color(28, 125, 72);

    private static final java.awt.Color PAID_BG =
            new java.awt.Color(235, 248, 240);

    private static final java.awt.Color UNPAID =
            new java.awt.Color(190, 48, 48);

    private static final java.awt.Color UNPAID_BG =
            new java.awt.Color(253, 239, 239);

    private static final java.awt.Color SOFT_GREY =
            new java.awt.Color(247, 249, 251);

    public ResidentBillPdfService(
            InvoiceRepository invoiceRepository,
            InvoiceItemRepository invoiceItemRepository,
            PaymentRepository paymentRepository,
            PaymentDelaySlabRepository paymentDelaySlabRepository) {

        this.invoiceRepository = invoiceRepository;
        this.invoiceItemRepository = invoiceItemRepository;
        this.paymentRepository = paymentRepository;
        this.paymentDelaySlabRepository =
                paymentDelaySlabRepository;
    }

    // =========================================================
    // EXISTING BILL PDF
    // =========================================================

    @Transactional(readOnly = true)
    public byte[] generateBillPdf(
            Long userId,
            Long invoiceId) {

        if (userId == null) {
            throw new RuntimeException(
                    "Resident ID is required"
            );
        }

        if (invoiceId == null) {
            throw new RuntimeException(
                    "Invoice ID is required"
            );
        }

        Invoice invoice =
                invoiceRepository
                        .findByIdAndUserId(
                                invoiceId,
                                userId
                        )
                        .orElseThrow(
                                () -> new RuntimeException(
                                        "Invoice not found for this resident"
                                )
                        );

        List<InvoiceItem> items =
                invoiceItemRepository
                        .findByInvoiceId(
                                invoice.getId()
                        );

        List<Payment> payments =
                paymentRepository
                        .findByInvoiceIdOrderByPaymentDateDesc(
                                invoice.getId()
                        );

        BigDecimal paidAmount =
                payments.stream()
                        .map(Payment::getAmount)
                        .filter(v -> v != null)
                        .reduce(
                                BigDecimal.ZERO,
                                BigDecimal::add
                        )
                        .setScale(
                                2,
                                RoundingMode.HALF_UP
                        );

        BigDecimal totalAmount =
                nz(invoice.getTotalAmount());

        BigDecimal remainingAmount =
                totalAmount.subtract(
                        paidAmount
                );

        if (
                remainingAmount.compareTo(
                        BigDecimal.ZERO
                ) < 0
        ) {
            remainingAmount =
                    BigDecimal.ZERO;
        }

        remainingAmount =
                remainingAmount.setScale(
                        2,
                        RoundingMode.HALF_UP
                );

        String status =
                "PAID".equalsIgnoreCase(
                        invoice.getStatus()
                )
                        ? "PAID"
                        : "UNPAID";

        PDDocument document = new PDDocument();
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        PDPage page =
                new PDPage(
                        PDRectangle.A4
                );

        document.addPage(page);

        try (
                PDPageContentStream c =
                        new PDPageContentStream(
                                document,
                                page
                        )
        ) {

            float y =
                    PAGE_H - 38;

            // =========================
            // HEADER
            // =========================

            fillRect(
                    c,
                    LEFT,
                    y - 58,
                    CONTENT_W,
                    58,
                    NAVY
            );

            writeText(
                    c,
                    "WATER MASTER",
                    BOLD,
                    20,
                    WHITE,
                    LEFT + 16,
                    y - 23
            );

            writeText(
                    c,
                    "Smart Water Usage & Billing Platform",
                    NORMAL,
                    9,
                    WHITE,
                    LEFT + 16,
                    y - 39
            );

            writeText(
                    c,
                    status,
                    BOLD,
                    10,
                    WHITE,
                    RIGHT
                            - textWidth(
                            BOLD,
                            10,
                            status
                    )
                            - 16,
                    y - 32
            );

            y -= 76;

            writeText(
                    c,
                    "WATER BILL",
                    BOLD,
                    17,
                    NAVY,
                    LEFT,
                    y
            );

            String communityName =
                    safe(
                            invoice.getBillingCycle() == null
                                    ? null
                                    : invoice
                                    .getBillingCycle()
                                    .getCommunity() == null
                                    ? null
                                    : invoice
                                    .getBillingCycle()
                                    .getCommunity()
                                    .getCommunityName()
                    );

            writeFittedRightText(
                    c,
                    communityName,
                    NORMAL,
                    9,
                    MUTED,
                    RIGHT,
                    y,
                    9,
                    6.5f
            );

            y -= 13;

            drawLine(
                    c,
                    LEFT,
                    RIGHT,
                    y,
                    BORDER,
                    1
            );

            // =========================
            // BILL + RESIDENT INFORMATION
            // =========================

            y -= 17;

            float cardTop = y;
            float cardH = 82;
            float gap = 10;
            float cardW =
                    (CONTENT_W - gap) / 2;

            drawCard(
                    c,
                    LEFT,
                    cardTop - cardH,
                    cardW,
                    cardH,
                    LIGHT_BLUE,
                    BORDER
            );

            drawCard(
                    c,
                    LEFT + cardW + gap,
                    cardTop - cardH,
                    cardW,
                    cardH,
                    SOFT_GREY,
                    BORDER
            );

            writeText(
                    c,
                    "BILL INFORMATION",
                    BOLD,
                    9,
                    NAVY,
                    LEFT + 11,
                    cardTop - 17
            );

            float ly =
                    cardTop - 34;

            writeLabelValue(
                    c,
                    "Invoice Number",
                    safe(
                            invoice.getInvoiceNumber()
                    ),
                    LEFT + 11,
                    ly,
                    cardW - 22,
                    8.2f
            );

            ly -= 14;

            writeLabelValue(
                    c,
                    "Billing Cycle",
                    invoice.getBillingCycle() == null
                            ? "-"
                            : safe(
                            invoice
                                    .getBillingCycle()
                                    .getCycleName()
                    ),
                    LEFT + 11,
                    ly,
                    cardW - 22,
                    8.2f
            );

            ly -= 14;

            writeLabelValue(
                    c,
                    "Bill Date",
                    formatDateTime(
                            invoice.getGeneratedAt()
                    ),
                    LEFT + 11,
                    ly,
                    cardW - 22,
                    8.2f
            );

            ly -= 14;

            writeLabelValue(
                    c,
                    "Due Date",
                    formatDate(
                            invoice.getDueDate()
                    ),
                    LEFT + 11,
                    ly,
                    cardW - 22,
                    8.2f
            );

            float rx =
                    LEFT + cardW + gap;

            writeText(
                    c,
                    "RESIDENT INFORMATION",
                    BOLD,
                    9,
                    NAVY,
                    rx + 11,
                    cardTop - 17
            );

            float ry =
                    cardTop - 34;

            String residentName =
                    invoice.getUser() == null
                            ? "-"
                            : safe(
                            invoice
                                    .getUser()
                                    .getFullName()
                    );

            String email =
                    invoice.getUser() == null
                            ? "-"
                            : safe(
                            invoice
                                    .getUser()
                                    .getEmail()
                    );

            String meter =
                    invoice.getUser() == null
                            ? "-"
                            : safe(
                            invoice
                                    .getUser()
                                    .getMeterNumber()
                    );

            writeLabelValue(
                    c,
                    "Resident",
                    residentName,
                    rx + 11,
                    ry,
                    cardW - 22,
                    8.2f
            );

            ry -= 14;

            writeLabelValue(
                    c,
                    "Flat Number",
                    safe(
                            invoice.getFlatNumber()
                    ),
                    rx + 11,
                    ry,
                    cardW - 22,
                    8.2f
            );

            ry -= 14;

            writeLabelValue(
                    c,
                    "Meter Number",
                    meter,
                    rx + 11,
                    ry,
                    cardW - 22,
                    8.2f
            );

            ry -= 14;

            writeLabelValue(
                    c,
                    "Email",
                    email,
                    rx + 11,
                    ry,
                    cardW - 22,
                    8.2f
            );

            y =
                    cardTop
                            - cardH
                            - 15;

            // =========================
            // USAGE + TARIFF
            // =========================

            writeSectionTitle(
                    c,
                    "WATER USAGE & TARIFF",
                    y
            );

            y -= 17;

            float usageW = 125;
            float tariffX =
                    LEFT + usageW + 10;

            float tariffW =
                    CONTENT_W
                            - usageW
                            - 10;

            float tariffH = 103;

            drawCard(
                    c,
                    LEFT,
                    y - tariffH,
                    usageW,
                    tariffH,
                    LIGHT_BLUE,
                    BORDER
            );

            writeText(
                    c,
                    "CONSUMPTION",
                    BOLD,
                    8,
                    MUTED,
                    LEFT + 12,
                    y - 22
            );

            writeText(
                    c,
                    formatNumber(
                            invoice.getConsumptionKl()
                    ) + " KL",
                    BOLD,
                    17,
                    NAVY,
                    LEFT + 12,
                    y - 49
            );

            writeText(
                    c,
                    "Water usage",
                    NORMAL,
                    8,
                    MUTED,
                    LEFT + 12,
                    y - 68
            );

            writeText(
                    c,
                    "for this billing cycle",
                    NORMAL,
                    8,
                    MUTED,
                    LEFT + 12,
                    y - 81
            );

            drawCard(
                    c,
                    tariffX,
                    y - tariffH,
                    tariffW,
                    tariffH,
                    WHITE,
                    BORDER
            );

            writeText(
                    c,
                    "TARIFF BREAKDOWN",
                    BOLD,
                    9,
                    NAVY,
                    tariffX + 11,
                    y - 16
            );



            float tx =
                    tariffX + 11;

            float tw =
                    tariffW - 22;

            float headerY =
                    y - 22;

            fillRect(
                    c,
                    tx,
                    headerY - 13,
                    tw,
                    13,
                    LIGHT_BLUE
            );

            writeText(
                    c,
                    "TIER",
                    BOLD,
                    7.2f,
                    NAVY,
                    tx + 5,
                    headerY - 9
            );

            writeText(
                    c,
                    "CONSUMPTION",
                    BOLD,
                    7.2f,
                    NAVY,
                    tx + 48,
                    headerY - 9
            );

            writeText(
                    c,
                    "RATE / KL",
                    BOLD,
                    7.2f,
                    NAVY,
                    tx + tw - 96,
                    headerY - 9
            );

            writeText(
                    c,
                    "AMOUNT",
                    BOLD,
                    7.2f,
                    NAVY,
                    tx + tw - 45,
                    headerY - 9
            );
            List<InvoiceItem> tierItems =
                    new ArrayList<>();

            for (InvoiceItem item : items) {

                String itemType =
                        safe(item.getItemType());

                if (
                        "TARIFF".equalsIgnoreCase(itemType)
                                ||
                                "TARIFF_TIER".equalsIgnoreCase(itemType)
                ) {
                    tierItems.add(item);
                }
            }

            tierItems.sort(
                    Comparator.comparing(
                            i ->
                                    i.getId() == null
                                            ? Long.MAX_VALUE
                                            : i.getId()
                    )
            );

            float tierAreaTop =
                    headerY - 25;

            float tierAreaBottom =
                    y - tariffH + 8;

            float tierAreaHeight =
                    Math.max(
                            10f,
                            tierAreaTop
                                    - tierAreaBottom
                    );

            int tierCount =
                    tierItems.size();

            float rowHeight =
                    tierCount <= 0
                            ? 13f
                            : Math.max(
                            6.5f,
                            Math.min(
                                    13f,
                                    tierAreaHeight
                                            / tierCount
                            )
                    );

            float tierFont =
                    Math.max(
                            4.8f,
                            Math.min(
                                    7.4f,
                                    rowHeight * 0.55f
                            )
                    );

            float rowY =
                    tierAreaTop;

            int tierNo = 1;

            for (InvoiceItem item :
                    tierItems) {

                writeText(
                        c,
                        "Tier " + tierNo,
                        BOLD,
                        tierFont,
                        TEXT,
                        tx + 5,
                        rowY
                );

                writeText(
                        c,
                        formatNumber(
                                item.getQuantity()
                        ) + " KL",
                        NORMAL,
                        tierFont,
                        TEXT,
                        tx + 48,
                        rowY
                );

                writeText(
                        c,
                        "INR "
                                + formatNumber(
                                item.getRate()
                        ),
                        NORMAL,
                        tierFont,
                        TEXT,
                        tx + tw - 96,
                        rowY
                );

                writeRightText(
                        c,
                        "INR "
                                + formatNumber(
                                item.getAmount()
                        ),
                        NORMAL,
                        tierFont,
                        TEXT,
                        tx + tw - 5,
                        rowY
                );

                tierNo++;
                rowY -= rowHeight;
            }

            if (tierItems.isEmpty()) {

                writeText(
                        c,
                        "Tariff breakdown not available",
                        NORMAL,
                        7.8f,
                        MUTED,
                        tx + 5,
                        rowY
                );
            }

            y -= tariffH + 14;

            // =========================
// BILL SUMMARY
// =========================

            writeSectionTitle(
                    c,
                    "BILL SUMMARY",
                    y
            );

            y -= 17;

            InvoiceItem lateFeeItem =
                    findItem(
                            items,
                            "LATE_FEE"
                    );

            BigDecimal lateFee =
                    lateFeeItem == null
                            ? BigDecimal.ZERO
                            : nz(
                            lateFeeItem.getAmount()
                    );

// Base Water Price
            BigDecimal baseWaterPrice =
                    nz(invoice.getBaseWaterPrice());

// Tariff Charge
            BigDecimal tariffCharge =
                    nz(invoice.getWaterCharge());

// Water Consumption Charge
            BigDecimal waterConsumptionCharge =
                    baseWaterPrice
                            .add(tariffCharge)
                            .setScale(
                                    2,
                                    RoundingMode.HALF_UP
                            );

            float billSummaryH = 120;

            drawCard(
                    c,
                    LEFT,
                    y - billSummaryH,
                    CONTENT_W,
                    billSummaryH,
                    WHITE,
                    BORDER
            );

            float colAmount =
                    RIGHT - 12;

            fillRect(
                    c,
                    LEFT,
                    y - 15,
                    CONTENT_W,
                    15,
                    LIGHT_BLUE
            );

            writeText(
                    c,
                    "CHARGE",
                    BOLD,
                    7.8f,
                    NAVY,
                    LEFT + 10,
                    y - 11
            );

            writeRightText(
                    c,
                    "AMOUNT",
                    BOLD,
                    7.8f,
                    NAVY,
                    colAmount,
                    y - 11
            );

            float cy =
                    y - 29;

// 1. Base Water Price
            writeText(
                    c,
                    "Base Water Price",
                    NORMAL,
                    8.2f,
                    TEXT,
                    LEFT + 10,
                    cy
            );

            writeRightText(
                    c,
                    "INR "
                            + formatNumber(
                            baseWaterPrice
                    ),
                    NORMAL,
                    8.2f,
                    TEXT,
                    colAmount,
                    cy
            );

            cy -= 16;

// 2. Tariff Charge
            writeText(
                    c,
                    "Tariff Charge",
                    NORMAL,
                    8.2f,
                    TEXT,
                    LEFT + 10,
                    cy
            );

            writeRightText(
                    c,
                    "INR "
                            + formatNumber(
                            tariffCharge
                    ),
                    NORMAL,
                    8.2f,
                    TEXT,
                    colAmount,
                    cy
            );

            cy -= 16;

// 3. Water Consumption Charge
            writeText(
                    c,
                    "Water Consumption Charge",
                    BOLD,
                    8.2f,
                    NAVY,
                    LEFT + 10,
                    cy
            );

            writeRightText(
                    c,
                    "INR "
                            + formatNumber(
                            waterConsumptionCharge
                    ),
                    BOLD,
                    8.2f,
                    NAVY,
                    colAmount,
                    cy
            );

            cy -= 16;

// 4. Community Water Cost Allocation
            writeText(
                    c,
                    "Community Water Cost Allocation",
                    NORMAL,
                    8.2f,
                    TEXT,
                    LEFT + 10,
                    cy
            );

            writeRightText(
                    c,
                    "INR "
                            + formatNumber(
                            invoice.getSharedAreaCharge()
                    ),
                    NORMAL,
                    8.2f,
                    TEXT,
                    colAmount,
                    cy
            );

            cy -= 16;

// 5. Payment Delay Fee
            writeText(
                    c,
                    "Payment Delay Fee",
                    NORMAL,
                    8.2f,
                    TEXT,
                    LEFT + 10,
                    cy
            );

            writeRightText(
                    c,
                    "INR "
                            + formatNumber(
                            lateFee
                    ),
                    NORMAL,
                    8.2f,
                    TEXT,
                    colAmount,
                    cy
            );

            cy -= 16;

            y -= billSummaryH + 13;

// =========================
// AMOUNT SUMMARY + STATUS
// =========================

            float summaryH = 106;
            float summaryTop = y;
            float statusW = 135;


            float summaryW =
                    CONTENT_W
                            - statusW
                            - 10;

            drawCard(
                    c,
                    LEFT,
                    summaryTop - summaryH,
                    summaryW,
                    summaryH,
                    SOFT_GREY,
                    BORDER
            );

            writeText(
                    c,
                    "AMOUNT SUMMARY",
                    BOLD,
                    9,
                    NAVY,
                    LEFT + 11,
                    summaryTop - 17
            );

            writeLabelValueRight(
                    c,
                    "Total Bill Amount",
                    "INR "
                            + formatNumber(
                            totalAmount
                    ),
                    LEFT + 11,
                    summaryTop - 35,
                    summaryW - 22,
                    8.4f,
                    true
            );

            writeLabelValueRight(
                    c,
                    "Amount Paid",
                    "INR "
                            + formatNumber(
                            paidAmount
                    ),
                    LEFT + 11,
                    summaryTop - 50,
                    summaryW - 22,
                    8.4f,
                    false
            );

            writeLabelValueRight(
                    c,
                    "Amount Due",
                    "INR "
                            + formatNumber(
                            remainingAmount
                    ),
                    LEFT + 11,
                    summaryTop - 65,
                    summaryW - 22,
                    8.4f,
                    true
            );

            float sx =
                    LEFT + summaryW + 10;

            java.awt.Color statusBg =
                    "PAID".equals(status)
                            ? PAID_BG
                            : UNPAID_BG;

            java.awt.Color statusColor =
                    "PAID".equals(status)
                            ? PAID
                            : UNPAID;

            drawCard(
                    c,
                    sx,
                    summaryTop - summaryH,
                    statusW,
                    summaryH,
                    statusBg,
                    statusColor
            );

            writeText(
                    c,
                    "PAYMENT STATUS",
                    BOLD,
                    8.5f,
                    statusColor,
                    sx + 11,
                    summaryTop - 17
            );

            writeText(
                    c,
                    status,
                    BOLD,
                    16,
                    statusColor,
                    sx + 11,
                    summaryTop - 40
            );

            String statusMessage =
                    "PAID".equals(status)
                            ? "Payment recorded successfully"
                            : "Payment pending before due date";

            drawWrappedText(
                    c,
                    statusMessage,
                    NORMAL,
                    7.4f,
                    TEXT,
                    sx + 11,
                    summaryTop - 55,
                    statusW - 22,
                    9
            );

            y =
                    summaryTop
                            - summaryH
                            - 13;

            // =========================
            // PAYMENT DETAILS
            // =========================

            if ("PAID".equals(status)) {

                float payH = 70;

                drawCard(
                        c,
                        LEFT,
                        y - payH,
                        CONTENT_W,
                        payH,
                        PAID_BG,
                        new java.awt.Color(
                                180,
                                220,
                                195
                        )
                );

                writeText(
                        c,
                        "PAYMENT DETAILS",
                        BOLD,
                        9,
                        PAID,
                        LEFT + 11,
                        y - 16
                );

                Payment latest =
                        payments.stream()
                                .filter(
                                        p -> p != null
                                )
                                .max(
                                        Comparator.comparing(
                                                p ->
                                                        p.getPaymentDate()
                                                                == null
                                                                ? LocalDateTime.MIN
                                                                : p.getPaymentDate()
                                        )
                                )
                                .orElse(null);

                if (latest != null) {

                    float py =
                            y - 33;

                    float pw =
                            CONTENT_W - 22;

                    writeLabelValue(
                            c,
                            "Payment Date",
                            formatDateTime(
                                    latest
                                            .getPaymentDate()
                            ),
                            LEFT + 11,
                            py,
                            pw / 3 - 5,
                            7.8f
                    );

                    writeLabelValue(
                            c,
                            "Payment Method",
                            safe(
                                    latest
                                            .getPaymentMethod()
                            ),
                            LEFT + 11
                                    + pw / 3,
                            py,
                            pw / 3 - 5,
                            7.8f
                    );

                    writeLabelValue(
                            c,
                            "Paid Amount",
                            "INR "
                                    + formatNumber(
                                    latest.getAmount()
                            ),
                            LEFT + 11
                                    + (pw / 3) * 2,
                            py,
                            pw / 3 - 5,
                            7.8f
                    );

                    py -= 15;

                    writeLabelValue(
                            c,
                            "Reference",
                            safe(
                                    latest
                                            .getReferenceNumber()
                            ),
                            LEFT + 11,
                            py,
                            pw - 5,
                            7.2f
                    );
                }

                y -= payH + 13;

            } else {

                float noticeH = 54;

                drawCard(
                        c,
                        LEFT,
                        y - noticeH,
                        CONTENT_W,
                        noticeH,
                        UNPAID_BG,
                        new java.awt.Color(
                                235,
                                190,
                                190
                        )
                );

                writeText(
                        c,
                        "PAYMENT NOTICE",
                        BOLD,
                        9,
                        UNPAID,
                        LEFT + 11,
                        y - 16
                );

                String due =
                        formatDate(
                                invoice.getDueDate()
                        );

                drawWrappedText(
                        c,
                        "Amount due: INR "
                                + formatNumber(
                                remainingAmount
                        )
                                + " | Due date: "
                                + due
                                + ". Please complete the payment before the due date to avoid applicable payment delay charges.",
                        NORMAL,
                        7.8f,
                        TEXT,
                        LEFT + 11,
                        y - 33,
                        CONTENT_W - 22,
                        10
                );

                y -= noticeH + 13;
            }

            // =========================
            // FOOTER
            // =========================
            drawLine(
                    c,
                    LEFT,
                    RIGHT,
                    42,
                    BORDER,
                    0.8f
            );

            writeText(
                    c,
                    "Generated by Water Master Resident Portal",
                    NORMAL,
                    7,
                    MUTED,
                    LEFT,
                    29
            );

            writeRightText(
                    c,
                    "System-generated document",
                    NORMAL,
                    7,
                    MUTED,
                    RIGHT,
                    29
            );

// Close the content stream before saving the PDF
            c.close();

            document.save(output);

            return output.toByteArray();


        } catch (Exception e) {

            throw new RuntimeException(
                    "Unable to generate bill PDF",
                    e
            );
        }
    }

    // =========================================================
    // OVERALL RESIDENT REPORT PDF
    // =========================================================

    @Transactional(readOnly = true)
    public byte[] generateOverallResidentReportPdf(
            Long userId) {

        if (userId == null) {
            throw new RuntimeException(
                    "User ID is required"
            );
        }

        List<Invoice> invoices =
                invoiceRepository
                        .findByUserIdOrderByGeneratedAtDesc(
                                userId
                        );

        if (
                invoices == null
                        || invoices.isEmpty()
        ) {
            throw new RuntimeException(
                    "No billing data available for this resident"
            );
        }

        Invoice latestInvoice =
                invoices.get(0);

        BigDecimal totalConsumption =
                BigDecimal.ZERO;

        BigDecimal totalBillAmount =
                BigDecimal.ZERO;

        BigDecimal totalPaidAmount =
                BigDecimal.ZERO;

        BigDecimal totalRemainingAmount =
                BigDecimal.ZERO;

        invoices.sort(
                Comparator.comparing(
                        invoice -> invoice.getBillingCycle().getStartDate()
                )
        );

        for (Invoice invoice : invoices) {

            if (invoice == null) {
                continue;
            }

            totalConsumption =
                    totalConsumption.add(
                            nz(invoice.getConsumptionKl())
                    );

            totalBillAmount =
                    totalBillAmount.add(
                            nz(invoice.getTotalAmount())
                    );

            List<Payment> payments =
                    paymentRepository
                            .findByInvoiceIdOrderByPaymentDateDesc(
                                    invoice.getId()
                            );

            BigDecimal invoicePaid =
                    BigDecimal.ZERO;

            if (payments != null) {

                for (Payment payment : payments) {

                    if (payment != null) {

                        invoicePaid =
                                invoicePaid.add(
                                        nz(payment.getAmount())
                                );
                    }
                }
            }

            totalPaidAmount =
                    totalPaidAmount.add(invoicePaid);

            BigDecimal invoiceRemaining =
                    nz(invoice.getTotalAmount())
                            .subtract(invoicePaid);

            if (
                    invoiceRemaining.compareTo(
                            BigDecimal.ZERO
                    ) < 0
            ) {
                invoiceRemaining =
                        BigDecimal.ZERO;
            }

            totalRemainingAmount =
                    totalRemainingAmount.add(
                            invoiceRemaining
                    );
        }

        BigDecimal averageMonthlyUsage =
                BigDecimal.ZERO;

        if (!invoices.isEmpty()) {

            averageMonthlyUsage =
                    totalConsumption.divide(
                            BigDecimal.valueOf(
                                    invoices.size()
                            ),
                            2,
                            RoundingMode.HALF_UP
                    );
        }

        try (
                PDDocument document =
                        new PDDocument();

                ByteArrayOutputStream output =
                        new ByteArrayOutputStream()
        ) {

            PDPage page =
                    new PDPage(PDRectangle.A4);

            document.addPage(page);

            PDPageContentStream c =
                    createContentStream(
                            document,
                            page
                    );

            float y = PAGE_H - 42;

            // =========================
            // HEADER
            // =========================

            writeText(
                    c,
                    "WATER MASTER",
                    BOLD,
                    20,
                    NAVY,
                    LEFT,
                    y
            );

            writeText(
                    c,
                    "OVERALL RESIDENT REPORT",
                    NORMAL,
                    10,
                    MUTED,
                    LEFT,
                    y - 24
            );

            y -= 62;

            // =========================
            // RESIDENT INFORMATION
            // =========================

            writeSectionTitle(
                    c,
                    "Resident Information",
                    y
            );

            y -= 22;

            drawCard(
                    c,
                    LEFT,
                    y - 78,
                    CONTENT_W,
                    68,
                    WHITE,
                    BORDER
            );

            String residentName =
                    safe(
                            latestInvoice.getUser() != null
                                    ? latestInvoice
                                    .getUser()
                                    .getFullName()
                                    : null
                    );

            String flatNumber =
                    safe(
                            latestInvoice.getFlatNumber()
                    );

            String communityName =
                    safe(
                            latestInvoice.getBillingCycle() != null
                                    && latestInvoice
                                    .getBillingCycle()
                                    .getCommunity() != null
                                    ? latestInvoice
                                    .getBillingCycle()
                                    .getCommunity()
                                    .getCommunityName()
                                    : null
                    );

            String email =
                    safe(
                            latestInvoice.getUser() != null
                                    ? latestInvoice
                                    .getUser()
                                    .getEmail()
                                    : null
                    );

            writeLabelValue(
                    c,
                    "Resident",
                    residentName,
                    LEFT + 14,
                    y - 20,
                    220,
                    8.2f
            );

            writeLabelValue(
                    c,
                    "Flat",
                    flatNumber,
                    LEFT + 14,
                    y - 46,
                    220,
                    8.2f
            );

            writeLabelValue(
                    c,
                    "Community",
                    communityName,
                    LEFT + 250,
                    y - 20,
                    CONTENT_W - 264,
                    8.2f
            );

            writeLabelValue(
                    c,
                    "Email",
                    email,
                    LEFT + 250,
                    y - 46,
                    CONTENT_W - 264,
                    8.2f
            );

            y -= 105;

            // =========================
            // REPORT INFORMATION
            // =========================

            writeSectionTitle(
                    c,
                    "Report Information",
                    y
            );

            y -= 22;

            drawCard(
                    c,
                    LEFT,
                    y - 60,
                    CONTENT_W,
                    50,
                    WHITE,
                    BORDER
            );

            writeLabelValue(
                    c,
                    "Report Type",
                    "Overall Resident Report",
                    LEFT + 14,
                    y - 20,
                    220,
                    8.2f
            );

            writeLabelValue(
                    c,
                    "Billing Records",
                    String.valueOf(invoices.size()),
                    LEFT + 250,
                    y - 20,
                    CONTENT_W - 264,
                    8.2f
            );

            y -= 88;

            // =========================
            // OVERALL WATER CONSUMPTION
            // =========================

            writeSectionTitle(
                    c,
                    "Overall Water Consumption",
                    y
            );

            y -= 22;

            float cardGap = 10;

            float cardWidth =
                    (
                            CONTENT_W
                                    - (cardGap * 2)
                    ) / 3;

            float cardHeight = 72;

            drawCard(
                    c,
                    LEFT,
                    y - cardHeight,
                    cardWidth,
                    cardHeight,
                    WHITE,
                    BORDER
            );

            drawCard(
                    c,
                    LEFT + cardWidth + cardGap,
                    y - cardHeight,
                    cardWidth,
                    cardHeight,
                    WHITE,
                    BORDER
            );

            drawCard(
                    c,
                    LEFT + (cardWidth + cardGap) * 2,
                    y - cardHeight,
                    cardWidth,
                    cardHeight,
                    WHITE,
                    BORDER
            );

            writeText(
                    c,
                    "TOTAL CONSUMPTION",
                    BOLD,
                    8,
                    MUTED,
                    LEFT + 12,
                    y - 20
            );

            writeText(
                    c,
                    formatNumber(totalConsumption) + " kL",
                    BOLD,
                    16,
                    NAVY,
                    LEFT + 12,
                    y - 46
            );

            float secondX =
                    LEFT + cardWidth + cardGap;

            writeText(
                    c,
                    "AVERAGE MONTHLY",
                    BOLD,
                    8,
                    MUTED,
                    secondX + 12,
                    y - 20
            );

            writeText(
                    c,
                    formatNumber(averageMonthlyUsage) + " kL",
                    BOLD,
                    16,
                    NAVY,
                    secondX + 12,
                    y - 46
            );

            float thirdX =
                    LEFT + (cardWidth + cardGap) * 2;

            writeText(
                    c,
                    "BILLING RECORDS",
                    BOLD,
                    8,
                    MUTED,
                    thirdX + 12,
                    y - 20
            );

            writeText(
                    c,
                    String.valueOf(invoices.size()),
                    BOLD,
                    16,
                    NAVY,
                    thirdX + 12,
                    y - 46
            );

            y -= 105;

            // =========================
            // OVERALL BILLING SUMMARY
            // =========================

            writeSectionTitle(
                    c,
                    "Overall Billing Summary",
                    y
            );

            y -= 22;

            drawCard(
                    c,
                    LEFT,
                    y - 100,
                    CONTENT_W,
                    90,
                    SOFT_GREY,
                    BORDER
            );

            writeLabelValue(
                    c,
                    "Total Bill Amount",
                    "INR " + formatNumber(totalBillAmount),
                    LEFT + 14,
                    y - 24,
                    CONTENT_W - 28,
                    8.5f
            );

            writeLabelValue(
                    c,
                    "Total Paid Amount",
                    "INR " + formatNumber(totalPaidAmount),
                    LEFT + 14,
                    y - 52,
                    CONTENT_W - 28,
                    8.5f
            );

            writeLabelValue(
                    c,
                    "Remaining Amount",
                    "INR " + formatNumber(totalRemainingAmount),
                    LEFT + 14,
                    y - 80,
                    CONTENT_W - 28,
                    8.5f
            );

            y -= 125;

            // =========================
            // MONTHLY BILLING SUMMARY
            // =========================

            writeSectionTitle(
                    c,
                    "Monthly Billing Summary",
                    y
            );

            y -= 22;

            float tableX = LEFT;
            float tableWidth = CONTENT_W;

            float col1 = 90;
            float col2 = 95;
            float col3 = 95;

            float rowHeight = 24;



            List<Invoice> sortedInvoices =
                    new ArrayList<>(invoices);

            sortedInvoices.sort(
                    Comparator.comparing(
                            invoice ->
                                    invoice.getBillingCycle() == null
                                            || invoice.getBillingCycle().getStartDate() == null
                                            ? LocalDate.MAX
                                            : invoice
                                            .getBillingCycle()
                                            .getStartDate()
                    )
            );

            if (y < 120) {

                closeQuietly(c);

                page = new PDPage(PDRectangle.A4);

                document.addPage(page);

                c =
                        createContentStream(
                                document,
                                page
                        );

                y = PAGE_H - 50;

                writeText(
                        c,
                        "WATER MASTER",
                        BOLD,
                        18,
                        NAVY,
                        LEFT,
                        y
                );

                y -= 35;

                writeSectionTitle(
                        c,
                        "Monthly Billing Summary",
                        y
                );

                y -= 22;
            }

            // =========================
            // TABLE HEADER
            // =========================

            fillRect(
                    c,
                    tableX,
                    y - rowHeight,
                    tableWidth,
                    rowHeight,
                    LIGHT_BLUE
            );

            writeText(
                    c,
                    "Period",
                    BOLD,
                    8,
                    NAVY,
                    tableX + 8,
                    y - 16
            );

            writeText(
                    c,
                    "Consumption",
                    BOLD,
                    8,
                    NAVY,
                    tableX + col1 + 8,
                    y - 16
            );

            writeText(
                    c,
                    "Amount",
                    BOLD,
                    8,
                    NAVY,
                    tableX + col1 + col2 + 8,
                    y - 16
            );

            writeText(
                    c,
                    "Status",
                    BOLD,
                    8,
                    NAVY,
                    tableX + col1 + col2 + col3 + 8,
                    y - 16
            );

            y -= rowHeight;

            // =========================
            // TABLE ROWS
            // =========================

            for (Invoice invoice : sortedInvoices) {

                if (invoice == null) {
                    continue;
                }

                if (y < 85) {

                    closeQuietly(c);

                    page =
                            new PDPage(PDRectangle.A4);

                    document.addPage(page);

                    c =
                            createContentStream(
                                    document,
                                    page
                            );

                    y = PAGE_H - 50;

                    writeSectionTitle(
                            c,
                            "Monthly Billing Summary",
                            y
                    );

                    y -= 22;

                    fillRect(
                            c,
                            tableX,
                            y - rowHeight,
                            tableWidth,
                            rowHeight,
                            LIGHT_BLUE
                    );

                    writeText(
                            c,
                            "Period",
                            BOLD,
                            8,
                            NAVY,
                            tableX + 8,
                            y - 16
                    );

                    writeText(
                            c,
                            "Consumption",
                            BOLD,
                            8,
                            NAVY,
                            tableX + col1 + 8,
                            y - 16
                    );

                    writeText(
                            c,
                            "Amount",
                            BOLD,
                            8,
                            NAVY,
                            tableX + col1 + col2 + 8,
                            y - 16
                    );

                    writeText(
                            c,
                            "Status",
                            BOLD,
                            8,
                            NAVY,
                            tableX + col1 + col2 + col3 + 8,
                            y - 16
                    );

                    y -= rowHeight;
                }

                String period =
                        invoice.getBillingCycle() != null
                                ? safe(
                                invoice
                                        .getBillingCycle()
                                        .getCycleName()
                        )
                                : "-";

                String consumption =
                        formatNumber(
                                invoice.getConsumptionKl()
                        ) + " kL";

                String amount =
                        "INR "
                                + formatNumber(
                                invoice.getTotalAmount()
                        );

                String status =
                        safe(invoice.getStatus());

                writeText(
                        c,
                        period,
                        NORMAL,
                        8,
                        TEXT,
                        tableX + 8,
                        y - 16
                );

                writeText(
                        c,
                        consumption,
                        NORMAL,
                        8,
                        TEXT,
                        tableX + col1 + 8,
                        y - 16
                );

                writeText(
                        c,
                        amount,
                        NORMAL,
                        8,
                        TEXT,
                        tableX + col1 + col2 + 8,
                        y - 16
                );

                writeText(
                        c,
                        status,
                        NORMAL,
                        8,
                        TEXT,
                        tableX + col1 + col2 + col3 + 8,
                        y - 16
                );

                drawLine(
                        c,
                        tableX,
                        tableX + tableWidth,
                        y - rowHeight,
                        BORDER,
                        0.6f
                );

                y -= rowHeight;
            }

            closeQuietly(c);

            document.save(output);

            return output.toByteArray();

        } catch (Exception e) {

            throw new RuntimeException(
                    "Unable to generate overall resident report PDF",
                    e
            );
        }
    }

    // =========================================================
    // PAYMENT RECEIPT PDF
    // =========================================================

    @Transactional(readOnly = true)
    public byte[] generatePaymentReceiptPdf(
            Long userId,
            Long invoiceId,
            Payment payment,
            BigDecimal remainingAmount) {

        if (payment == null) {
            throw new RuntimeException(
                    "Payment details are required"
            );
        }

        return generateBillPdf(
                userId,
                invoiceId
        );
    }

    // =========================================================
    // PDF CONTENT STREAM HELPERS
    // =========================================================

    private PDPageContentStream createContentStream(
            PDDocument document,
            PDPage page) {

        try {

            return new PDPageContentStream(
                    document,
                    page
            );

        } catch (IOException e) {

            throw new RuntimeException(
                    "Unable to create PDF content stream",
                    e
            );
        }
    }

    private void closeQuietly(
            PDPageContentStream c) {

        if (c == null) {
            return;
        }

        try {

            c.close();

        } catch (IOException ignored) {
            // Ignore close exception.
        }
    }

    // =========================================================
    // DATA HELPERS
    // =========================================================

    private InvoiceItem findItem(
            List<InvoiceItem> items,
            String type) {

        for (InvoiceItem item : items) {

            if (
                    type.equalsIgnoreCase(
                            safe(
                                    item.getItemType()
                            )
                    )
            ) {

                return item;
            }
        }

        return null;
    }



    // =========================================================
    // TEXT HELPERS
    // =========================================================

    private void writeLabelValue(
            PDPageContentStream c,
            String label,
            String value,
            float x,
            float y,
            float width,
            float size) throws Exception {

        writeText(
                c,
                label,
                BOLD,
                size,
                MUTED,
                x,
                y
        );

        float labelWidth =
                textWidth(
                        BOLD,
                        size,
                        label + ":"
                );

        String cleanValue =
                safe(value);

        float valueX =
                x + labelWidth + 7;

        float available =
                Math.max(
                        35,
                        width
                                - labelWidth
                                - 7
                );

        float valueSize =
                size;

        while (
                valueSize > 6.4f
                        && textWidth(
                        NORMAL,
                        valueSize,
                        cleanValue
                ) > available
        ) {

            valueSize -= 0.2f;
        }

        writeText(
                c,
                cleanValue,
                NORMAL,
                valueSize,
                TEXT,
                valueX,
                y
        );
    }

    private void writeLabelValueRight(
            PDPageContentStream c,
            String label,
            String value,
            float x,
            float y,
            float width,
            float size,
            boolean strong) throws Exception {

        writeText(
                c,
                label,
                strong
                        ? BOLD
                        : NORMAL,
                size,
                TEXT,
                x,
                y
        );

        writeRightText(
                c,
                value,
                strong
                        ? BOLD
                        : NORMAL,
                size,
                strong
                        ? NAVY
                        : TEXT,
                x + width,
                y
        );
    }

    private void writeSectionTitle(
            PDPageContentStream c,
            String title,
            float y) throws Exception {

        writeText(
                c,
                title,
                BOLD,
                9.5f,
                NAVY,
                LEFT,
                y
        );
    }

    // =========================================================
    // DRAWING HELPERS
    // =========================================================

    private void drawCard(
            PDPageContentStream c,
            float x,
            float bottom,
            float width,
            float height,
            java.awt.Color fill,
            java.awt.Color border)
            throws Exception {

        c.setNonStrokingColor(fill);

        c.addRect(
                x,
                bottom,
                width,
                height
        );

        c.fill();

        c.setStrokingColor(border);
        c.setLineWidth(0.8f);

        c.addRect(
                x,
                bottom,
                width,
                height
        );

        c.stroke();
    }

    private void fillRect(
            PDPageContentStream c,
            float x,
            float y,
            float width,
            float height,
            java.awt.Color color)
            throws Exception {

        c.setNonStrokingColor(color);

        c.addRect(
                x,
                y,
                width,
                height
        );

        c.fill();
    }

    private void drawLine(
            PDPageContentStream c,
            float x1,
            float x2,
            float y,
            java.awt.Color color,
            float width)
            throws Exception {

        c.setStrokingColor(color);
        c.setLineWidth(width);

        c.moveTo(
                x1,
                y
        );

        c.lineTo(
                x2,
                y
        );

        c.stroke();
    }

    // =========================================================
    // TEXT RENDERING
    // =========================================================

    private void writeText(
            PDPageContentStream c,
            String text,
            PDType1Font font,
            float size,
            java.awt.Color color,
            float x,
            float y)
            throws Exception {

        c.setNonStrokingColor(color);

        c.setFont(
                font,
                size
        );

        c.beginText();

        c.newLineAtOffset(
                x,
                y
        );

        c.showText(
                safe(text)
        );

        c.endText();
    }

    private void writeFittedText(
            PDPageContentStream c,
            String text,
            PDType1Font font,
            float size,
            java.awt.Color color,
            float x,
            float y,
            float width,
            float minSize)
            throws Exception {

        String value =
                safe(text);

        float fitted =
                size;

        while (
                fitted > minSize
                        && textWidth(
                        font,
                        fitted,
                        value
                ) > width
        ) {

            fitted -= 0.2f;
        }

        writeText(
                c,
                value,
                font,
                fitted,
                color,
                x,
                y
        );
    }

    private void writeFittedRightText(
            PDPageContentStream c,
            String text,
            PDType1Font font,
            float size,
            java.awt.Color color,
            float rightX,
            float y,
            float startSize,
            float minSize)
            throws Exception {

        String value =
                safe(text);

        float fitted =
                startSize;

        float available =
                CONTENT_W;

        while (
                fitted > minSize
                        && textWidth(
                        font,
                        fitted,
                        value
                ) > available
        ) {

            fitted -= 0.2f;
        }

        writeRightText(
                c,
                value,
                font,
                fitted,
                color,
                rightX,
                y
        );
    }

    private void writeRightText(
            PDPageContentStream c,
            String text,
            PDType1Font font,
            float size,
            java.awt.Color color,
            float rightX,
            float y)
            throws Exception {

        String value =
                safe(text);

        writeText(
                c,
                value,
                font,
                size,
                color,
                rightX
                        - textWidth(
                        font,
                        size,
                        value
                ),
                y
        );
    }

    private void drawWrappedText(
            PDPageContentStream c,
            String text,
            PDType1Font font,
            float size,
            java.awt.Color color,
            float x,
            float y,
            float width,
            float leading)
            throws Exception {

        String value =
                safe(text);

        String[] words =
                value.split("\\s+");

        StringBuilder line =
                new StringBuilder();

        float currentY =
                y;

        for (String word : words) {

            String candidate =
                    line.length() == 0
                            ? word
                            : line + " " + word;

            if (
                    textWidth(
                            font,
                            size,
                            candidate
                    ) <= width
            ) {

                line.setLength(0);
                line.append(candidate);

            } else {

                if (line.length() > 0) {

                    writeText(
                            c,
                            line.toString(),
                            font,
                            size,
                            color,
                            x,
                            currentY
                    );

                    currentY -= leading;
                }

                line.setLength(0);
                line.append(word);
            }
        }

        if (line.length() > 0) {

            writeText(
                    c,
                    line.toString(),
                    font,
                    size,
                    color,
                    x,
                    currentY
            );
        }
    }

    private float textWidth(
            PDType1Font font,
            float size,
            String text)
            throws Exception {

        return font.getStringWidth(
                safe(text)
        ) / 1000f * size;
    }

    // =========================================================
    // VALUE HELPERS
    // =========================================================

    private String safe(
            String value) {

        if (
                value == null
                        || value.isBlank()
        ) {

            return "-";
        }

        return value
                .replace(
                        "₹",
                        "INR "
                )
                .replace(
                        "–",
                        "-"
                )
                .replace(
                        "—",
                        "-"
                )
                .replace(
                        "•",
                        "-"
                )
                .replace(
                        "\u00A0",
                        " "
                );
    }

    private BigDecimal nz(
            BigDecimal value) {

        return value == null
                ? BigDecimal.ZERO.setScale(2)
                : value.setScale(
                2,
                RoundingMode.HALF_UP
        );
    }

    private String formatNumber(
            BigDecimal value) {

        return nz(value)
                .toPlainString();
    }

    private String formatDate(
            LocalDate value) {

        if (value == null) {
            return "-";
        }

        return value.format(
                DateTimeFormatter.ofPattern(
                        "dd MMM yyyy",
                        Locale.ENGLISH
                )
        );
    }

    private String formatDateTime(
            LocalDateTime value) {

        if (value == null) {
            return "-";
        }

        return value.format(
                DateTimeFormatter.ofPattern(
                        "dd MMM yyyy, HH:mm",
                        Locale.ENGLISH
                )
        );
    }
}

