package com.wm.wm.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wm.wm.entity.Invoice;
import com.wm.wm.entity.InvoiceItem;
import com.wm.wm.entity.MeterReading;
import com.wm.wm.entity.Payment;
import com.wm.wm.entity.Recommendation;
import com.wm.wm.entity.User;
import com.wm.wm.repository.InvoiceItemRepository;
import com.wm.wm.repository.InvoiceRepository;
import com.wm.wm.repository.MeterReadingRepository;
import com.wm.wm.repository.PaymentRepository;
import com.wm.wm.repository.RecommendationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class RecommendationService {

    private final RecommendationRepository recommendationRepository;
    private final MeterReadingRepository meterReadingRepository;
    private final InvoiceRepository invoiceRepository;
    private final InvoiceItemRepository invoiceItemRepository;
    private final PaymentRepository paymentRepository;
    private final AuthenticationService authenticationService;
    private final GroqService groqService;
    private final ObjectMapper objectMapper;

    public RecommendationService(
            RecommendationRepository recommendationRepository,
            MeterReadingRepository meterReadingRepository,
            InvoiceRepository invoiceRepository,
            InvoiceItemRepository invoiceItemRepository,
            PaymentRepository paymentRepository,
            AuthenticationService authenticationService,
            GroqService groqService
    ) {

        this.recommendationRepository =
                recommendationRepository;

        this.meterReadingRepository =
                meterReadingRepository;

        this.invoiceRepository =
                invoiceRepository;

        this.invoiceItemRepository =
                invoiceItemRepository;

        this.paymentRepository =
                paymentRepository;

        this.authenticationService =
                authenticationService;

        this.groqService =
                groqService;

        this.objectMapper =
                new ObjectMapper();
    }

    // =========================================================
    // GET LATEST 3 RECOMMENDATIONS
    // =========================================================

    public List<Recommendation> getMyRecommendations() {

        User currentUser =
                authenticationService.getCurrentUser();

        if (!"RESIDENT".equalsIgnoreCase(
                currentUser.getRole()
        )) {

            throw new RuntimeException(
                    "Only residents can access recommendations"
            );
        }

        return recommendationRepository
                .findTop3ByResidentIdOrderByCreatedAtDescIdDesc(
                        currentUser.getId()
                );
    }

    // =========================================================
    // GENERATE AFTER METER READING
    // =========================================================

    @Transactional
    public void generateAfterMeterReading(
            MeterReading savedReading
    ) {

        if (savedReading == null ||
                savedReading.getResident() == null) {

            return;
        }

        User resident =
                savedReading.getResident();

        if (!"RESIDENT".equalsIgnoreCase(
                resident.getRole()
        )) {

            return;
        }

        try {

            String residentData =
                    buildMeterReadingContext(
                            resident,
                            savedReading
                    );

            String aiResponse =
                    groqService.generateRecommendations(
                            residentData
                    );

            List<RecommendationData> recommendations =
                    parseRecommendations(aiResponse);

            if (recommendations.size() != 3) {

                System.out.println(
                        "Groq did not return exactly 3 recommendations."
                );

                return;
            }

            saveRecommendations(
                    resident,
                    "METER_READING",
                    recommendations
            );

        } catch (Exception e) {

            /*
             * Recommendation failure must NEVER
             * break meter reading functionality.
             */

            System.out.println(
                    "Recommendation generation after meter reading failed: "
                            + e.getMessage()
            );
        }
    }

    // =========================================================
    // GENERATE AFTER BILL GENERATION
    // =========================================================

    @Transactional
    public void generateAfterBillGeneration(
            Invoice invoice
    ) {

        if (invoice == null ||
                invoice.getUser() == null) {

            return;
        }

        User resident =
                invoice.getUser();

        if (!"RESIDENT".equalsIgnoreCase(
                resident.getRole()
        )) {

            return;
        }

        try {

            String residentData =
                    buildInvoiceContext(
                            resident,
                            invoice
                    );

            String aiResponse =
                    groqService.generateRecommendations(
                            residentData
                    );

            List<RecommendationData> recommendations =
                    parseRecommendations(aiResponse);

            if (recommendations.size() != 3) {

                System.out.println(
                        "Groq did not return exactly 3 recommendations."
                );

                return;
            }

            saveRecommendations(
                    resident,
                    "BILL",
                    recommendations
            );

        } catch (Exception e) {

            /*
             * Recommendation failure must NEVER
             * break invoice generation.
             */

            System.out.println(
                    "Recommendation generation after bill generation failed: "
                            + e.getMessage()
            );
        }
    }

    // =========================================================
    // BUILD METER READING CONTEXT
    // =========================================================

    private String buildMeterReadingContext(
            User resident,
            MeterReading savedReading
    ) {

        StringBuilder context =
                new StringBuilder();

        context.append(
                "Resident water usage information:\n"
        );

        context.append(
                "Current monthly usage: "
        ).append(
                safe(savedReading.getMonthlyUsage())
        ).append(
                " KL\n"
        );

        context.append(
                "Current meter reading: "
        ).append(
                safe(savedReading.getCurrentReading())
        ).append(
                "\n"
        );

        context.append(
                "Previous meter reading: "
        ).append(
                safe(savedReading.getPreviousReading())
        ).append(
                "\n"
        );

        context.append(
                "Reading date: "
        ).append(
                savedReading.getReadingDate() == null
                        ? "Not available"
                        : savedReading.getReadingDate()
        ).append(
                "\n"
        );

        context.append(
                "Meter number: "
        ).append(
                savedReading.getMeterNumber() == null
                        ? "Not available"
                        : savedReading.getMeterNumber()
        ).append(
                "\n"
        );

        // -----------------------------------------------------
        // RECENT HISTORY
        // -----------------------------------------------------

        List<MeterReading> history =
                meterReadingRepository
                        .findByResidentIdOrderByReadingDateDescIdDesc(
                                resident.getId()
                        );

        context.append(
                "\nRecent water usage history:\n"
        );

        int limit =
                Math.min(
                        history.size(),
                        6
                );

        for (int i = 0; i < limit; i++) {

            MeterReading reading =
                    history.get(i);

            context.append(
                    "- Date: "
            ).append(
                    reading.getReadingDate()
            ).append(
                    ", Monthly usage: "
            ).append(
                    safe(reading.getMonthlyUsage())
            ).append(
                    " KL\n"
            );
        }

        return context.toString();
    }

    // =========================================================
    // BUILD BILL CONTEXT
    // =========================================================

    private String buildInvoiceContext(
            User resident,
            Invoice invoice
    ) {

        StringBuilder context =
                new StringBuilder();

        context.append(
                "Resident billing information:\n"
        );

        context.append(
                "Billing cycle: "
        ).append(
                invoice.getBillingCycle() == null
                        ? "Not available"
                        : invoice.getBillingCycle().getId()
        ).append(
                "\n"
        );

        context.append(
                "Consumption: "
        ).append(
                safe(invoice.getConsumptionKl())
        ).append(
                " KL\n"
        );

        context.append(
                "Water charge: "
        ).append(
                safe(invoice.getWaterCharge())
        ).append(
                "\n"
        );

        context.append(
                "Community water cost allocation: "
        ).append(
                safe(invoice.getSharedAreaCharge())
        ).append(
                "\n"
        );

        context.append(
                "Adjustment: "
        ).append(
                safe(invoice.getAdjustment())
        ).append(
                "\n"
        );

        context.append(
                "Total bill amount: "
        ).append(
                safe(invoice.getTotalAmount())
        ).append(
                "\n"
        );

        context.append(
                "Due date: "
        ).append(
                invoice.getDueDate() == null
                        ? "Not available"
                        : invoice.getDueDate()
        ).append(
                "\n"
        );

        context.append(
                "Invoice status: "
        ).append(
                invoice.getStatus()
        ).append(
                "\n"
        );

        context.append(
                "Flat number: "
        ).append(
                invoice.getFlatNumber() == null
                        ? "Not available"
                        : invoice.getFlatNumber()
        ).append(
                "\n"
        );

        // -----------------------------------------------------
        // INVOICE ITEMS
        // -----------------------------------------------------

        List<InvoiceItem> items =
                invoiceItemRepository
                        .findByInvoiceId(
                                invoice.getId()
                        );

        context.append(
                "\nBill breakdown:\n"
        );

        for (InvoiceItem item : items) {

            context.append(
                    "- Type: "
            ).append(
                    item.getItemType()
            ).append(
                    ", Description: "
            ).append(
                    item.getDescription()
            ).append(
                    ", Amount: "
            ).append(
                    safe(item.getAmount())
            ).append(
                    "\n"
            );
        }

        // -----------------------------------------------------
// PAYMENTS
// -----------------------------------------------------

        List<Payment> payments =
                paymentRepository
                        .findByInvoiceIdOrderByPaymentDateDesc(
                                invoice.getId()
                        );

        BigDecimal totalPaid =
                BigDecimal.ZERO;

        for (Payment payment : payments) {

            if (payment.getAmount() != null) {

                totalPaid =
                        totalPaid.add(
                                payment.getAmount()
                        );
            }
        }

        BigDecimal totalAmount =
                invoice.getTotalAmount() == null
                        ? BigDecimal.ZERO
                        : invoice.getTotalAmount();

        BigDecimal remaining =
                totalAmount.subtract(totalPaid);

        if (remaining.compareTo(
                BigDecimal.ZERO
        ) < 0) {

            remaining = BigDecimal.ZERO;
        }

        context.append(
                "\nPayment information:\n"
        );

        context.append(
                "Total paid amount: "
        ).append(
                totalPaid
        ).append(
                "\n"
        );

        context.append(
                "Remaining amount: "
        ).append(
                remaining
        ).append(
                "\n"
        );

        context.append(
                "Number of payments: "
        ).append(
                payments.size()
        ).append(
                "\n"
        );

        return context.toString();
    }

    // =========================================================
    // SAVE EXACTLY 3 RECOMMENDATIONS
    // =========================================================

    private void saveRecommendations(
            User resident,
            String sourceType,
            List<RecommendationData> data
    ) {

        /*
         * Keep only the latest recommendation set.
         *
         * Every generation creates exactly 3 new recommendations.
         */

        recommendationRepository
                .deleteByResidentId(
                        resident.getId()
                );

        for (RecommendationData item : data) {

            Recommendation recommendation =
                    new Recommendation();

            recommendation.setResident(
                    resident
            );

            recommendation.setSourceType(
                    sourceType
            );

            recommendation.setTitle(
                    item.title()
            );

            recommendation.setDescription(
                    item.description()
            );

            recommendationRepository.save(
                    recommendation
            );
        }
    }

    // =========================================================
    // PARSE GROQ JSON
    // =========================================================

    private List<RecommendationData> parseRecommendations(
            String aiResponse
    ) {

        List<RecommendationData> result =
                new ArrayList<>();

        try {

            if (aiResponse == null ||
                    aiResponse.isBlank()) {

                return result;
            }

            String json =
                    cleanJsonResponse(
                            aiResponse
                    );

            JsonNode root =
                    objectMapper.readTree(
                            json
                    );

            JsonNode recommendations =
                    root.path(
                            "recommendations"
                    );

            if (!recommendations.isArray()) {

                return result;
            }

            for (JsonNode node : recommendations) {

                String title =
                        node.path(
                                "title"
                        ).asText(
                                ""
                        ).trim();

                String description =
                        node.path(
                                "description"
                        ).asText(
                                ""
                        ).trim();

                if (title.isBlank() ||
                        description.isBlank()) {

                    continue;
                }

                result.add(
                        new RecommendationData(
                                title,
                                description
                        )
                );

                if (result.size() == 3) {
                    break;
                }
            }

        } catch (Exception e) {

            System.out.println(
                    "Recommendation JSON parsing error: "
                            + e.getMessage()
            );
        }

        return result;
    }

    // =========================================================
    // CLEAN JSON RESPONSE
    // =========================================================

    private String cleanJsonResponse(
            String response
    ) {

        String cleaned =
                response.trim();

        if (cleaned.startsWith("```")) {

            int firstNewLine =
                    cleaned.indexOf('\n');

            if (firstNewLine >= 0) {

                cleaned =
                        cleaned.substring(
                                firstNewLine + 1
                        );
            }

            int lastFence =
                    cleaned.lastIndexOf(
                            "```"
                    );

            if (lastFence >= 0) {

                cleaned =
                        cleaned.substring(
                                0,
                                lastFence
                        );
            }
        }

        return cleaned.trim();
    }

    // =========================================================
    // SAFE BIG DECIMAL
    // =========================================================

    private String safe(Object value) {

        return value == null
                ? "0"
                : value.toString();
    }

    // =========================================================
    // INTERNAL RECORD
    // =========================================================

    private record RecommendationData(
            String title,
            String description
    ) {
    }
}