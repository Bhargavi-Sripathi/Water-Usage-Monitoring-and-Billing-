package com.wm.wm.service;

import com.wm.wm.dto.ResidentBillDetailResponse;
import com.wm.wm.dto.ResidentBillResponse;
import com.wm.wm.dto.ResidentBillsResponse;
import com.wm.wm.entity.Invoice;
import com.wm.wm.entity.InvoiceItem;
import com.wm.wm.entity.Payment;
import com.wm.wm.entity.User;
import com.wm.wm.repository.InvoiceItemRepository;
import com.wm.wm.repository.InvoiceRepository;
import com.wm.wm.repository.PaymentRepository;
import com.wm.wm.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ResidentBillingService {

    private final UserRepository userRepository;
    private final InvoiceRepository invoiceRepository;
    private final InvoiceItemRepository invoiceItemRepository;
    private final PaymentRepository paymentRepository;

    public ResidentBillingService(
            UserRepository userRepository,
            InvoiceRepository invoiceRepository,
            InvoiceItemRepository invoiceItemRepository,
            PaymentRepository paymentRepository) {

        this.userRepository = userRepository;
        this.invoiceRepository = invoiceRepository;
        this.invoiceItemRepository = invoiceItemRepository;
        this.paymentRepository = paymentRepository;
    }

    public ResidentBillsResponse getResidentBills(
            Long userId) {

        User resident = getResident(userId);

        List<Invoice> invoices =
                invoiceRepository
                        .findByUserIdOrderByGeneratedAtDesc(
                                userId
                        );

        ResidentBillsResponse response =
                new ResidentBillsResponse();

        response.setFlatNumber(
                resident.getFlatNumber()
        );

        response.setMeterNumber(
                resident.getMeterNumber()
        );

        List<ResidentBillResponse> bills =
                invoices.stream()
                        .map(this::toBillResponse)
                        .collect(Collectors.toList());

        BigDecimal outstanding =
                bills.stream()
                        .map(ResidentBillResponse::getRemainingAmount)
                        .filter(amount -> amount.compareTo(
                                BigDecimal.ZERO) > 0)
                        .reduce(
                                BigDecimal.ZERO,
                                BigDecimal::add
                        );

        int pendingBills =
                (int) bills.stream()
                        .filter(bill ->
                                bill.getRemainingAmount()
                                        .compareTo(BigDecimal.ZERO) > 0)
                        .count();

        response.setOutstandingBalance(outstanding);
        response.setPendingBills(pendingBills);
        response.setBills(bills);

        return response;
    }

    public ResidentBillDetailResponse getBillDetails(
            Long userId,
            Long invoiceId) {

        User resident = getResident(userId);

        Invoice invoice =
                invoiceRepository
                        .findById(invoiceId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Invoice not found"
                                )
                        );

        validateInvoiceOwnership(
                invoice,
                resident
        );

        List<Payment> payments =
                paymentRepository
                        .findByInvoiceIdOrderByPaymentDateDesc(
                                invoiceId
                        );

        BigDecimal paidAmount;

        BigDecimal remainingAmount;

        if ("PAID".equalsIgnoreCase(invoice.getStatus())) {

            paidAmount = invoice.getTotalAmount();

            remainingAmount = BigDecimal.ZERO;

        } else {

            paidAmount = calculatePaidAmount(payments);

            remainingAmount =
                    calculateRemainingAmount(
                            invoice.getTotalAmount(),
                            paidAmount
                    );
        }

        List<InvoiceItem> items =
                invoiceItemRepository
                        .findByInvoiceIdOrderByIdAsc(
                                invoiceId
                        );

        String tariffPlanName = items.stream()
                .filter(item ->
                        "TARIFF_TIER".equalsIgnoreCase(
                                item.getItemType()
                        )
                )
                .map(InvoiceItem::getDescription)
                .filter(description ->
                        description != null &&
                                description.startsWith("Tariff Plan:")
                )
                .map(description -> {

                    String prefix = "Tariff Plan:";
                    String remaining =
                            description.substring(prefix.length()).trim();

                    int separator =
                            remaining.indexOf(" | Tier");

                    if (separator >= 0) {
                        return remaining.substring(
                                0,
                                separator
                        ).trim();
                    }

                    return remaining;
                })
                .findFirst()
                .orElse(null);



        ResidentBillDetailResponse response =
                new ResidentBillDetailResponse();

        response.setInvoiceId(invoice.getId());
        response.setInvoiceNumber(
                invoice.getInvoiceNumber()
        );

        response.setBillingCycle(
                invoice.getBillingCycle().getCycleName()
        );

        response.setFlatNumber(
                invoice.getFlatNumber()
        );

        response.setMeterNumber(
                resident.getMeterNumber()
        );

        response.setConsumptionKl(
                invoice.getConsumptionKl()
        );

        response.setBaseWaterRate(
                invoice.getBaseWaterRate()
        );

        response.setBaseWaterPrice(
                invoice.getBaseWaterPrice()
        );

        response.setWaterCharge(
                invoice.getWaterCharge()
        );

        response.setSharedAreaCharge(
                invoice.getSharedAreaCharge()
        );

        response.setAdjustment(
                invoice.getAdjustment()
        );

        response.setTotalAmount(
                invoice.getTotalAmount()
        );

        response.setPaidAmount(paidAmount);
        response.setRemainingAmount(remainingAmount);

        response.setDueDate(
                invoice.getDueDate()
        );

        response.setStatus(
                "PAID".equalsIgnoreCase(invoice.getStatus())
                        ? "PAID"
                        : "UNPAID"
        );


        response.setGeneratedAt(
                invoice.getGeneratedAt()
        );

        response.setTariffPlanName(
                tariffPlanName
        );

        response.setItems(
                items.stream()
                        .map(this::toItemResponse)
                        .collect(Collectors.toList())
        );

        response.setPayments(
                payments.stream()
                        .map(this::toPaymentResponse)
                        .collect(Collectors.toList())
        );

        return response;
    }

    private ResidentBillResponse toBillResponse(
            Invoice invoice) {

        List<Payment> payments =
                paymentRepository
                        .findByInvoiceIdOrderByPaymentDateDesc(
                                invoice.getId()
                        );

        BigDecimal paidAmount;

        BigDecimal remainingAmount;

        if ("PAID".equalsIgnoreCase(invoice.getStatus())) {

            paidAmount = invoice.getTotalAmount();

            remainingAmount = BigDecimal.ZERO;

        } else {

            paidAmount = calculatePaidAmount(payments);

            remainingAmount =
                    calculateRemainingAmount(
                            invoice.getTotalAmount(),
                            paidAmount
                    );
        }

        ResidentBillResponse response =
                new ResidentBillResponse();

        response.setInvoiceId(invoice.getId());

        response.setInvoiceNumber(
                invoice.getInvoiceNumber()
        );

        response.setBillingCycle(
                invoice.getBillingCycle().getCycleName()
        );

        response.setConsumptionKl(
                invoice.getConsumptionKl()
        );

        response.setWaterCharge(
                invoice.getWaterCharge()
        );

        response.setSharedAreaCharge(
                invoice.getSharedAreaCharge()
        );

        response.setAdjustment(
                invoice.getAdjustment()
        );

        response.setTotalAmount(
                invoice.getTotalAmount()
        );

        response.setPaidAmount(paidAmount);

        response.setRemainingAmount(
                remainingAmount
        );

        response.setDueDate(
                invoice.getDueDate()
        );
        response.setGeneratedAt(
                invoice.getGeneratedAt()
        );

        response.setStatus(
                "PAID".equalsIgnoreCase(invoice.getStatus())
                        ? "PAID"
                        : "UNPAID"
        );

        return response;
    }

    private BigDecimal calculatePaidAmount(
            List<Payment> payments) {

        return payments.stream()
                .map(Payment::getAmount)
                .filter(amount -> amount != null)
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );
    }

    private BigDecimal calculateRemainingAmount(
            BigDecimal totalAmount,
            BigDecimal paidAmount
    ) {
        if (totalAmount == null || totalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        if (paidAmount == null || paidAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return totalAmount;
        }

        BigDecimal remaining = totalAmount.subtract(paidAmount);

        if (remaining.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO;
        }

        return remaining.setScale(2, RoundingMode.HALF_UP);
    }
    private String getPaymentStatus(
            BigDecimal totalAmount,
            BigDecimal paidAmount) {

        if (paidAmount.compareTo(totalAmount) >= 0) {
            return "PAID";
        }

        return "UNPAID";
    }

    private User getResident(Long userId) {

        if (userId == null) {
            throw new RuntimeException(
                    "User ID is required"
            );
        }

        User resident =
                userRepository
                        .findById(userId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Resident not found"
                                )
                        );

        if (!"RESIDENT".equalsIgnoreCase(
                resident.getRole())) {

            throw new RuntimeException(
                    "Only residents can access My Bills"
            );
        }

        return resident;
    }

    private void validateInvoiceOwnership(
            Invoice invoice,
            User resident) {

        if (invoice.getUser() == null ||
                !invoice.getUser().getId()
                        .equals(resident.getId())) {

            throw new RuntimeException(
                    "You are not authorized to view this invoice"
            );
        }

        if (invoice.getBillingCycle() == null ||
                invoice.getBillingCycle().getCommunity() == null ||
                !invoice.getBillingCycle()
                        .getCommunity()
                        .getId()
                        .equals(
                                resident.getCommunity().getId()
                        )) {

            throw new RuntimeException(
                    "Invoice does not belong to your community"
            );
        }
    }

    private ResidentBillDetailResponse.InvoiceItemResponse
    toItemResponse(InvoiceItem item) {

        ResidentBillDetailResponse.InvoiceItemResponse
                response =
                new ResidentBillDetailResponse
                        .InvoiceItemResponse();

        response.setItemType(
                item.getItemType()
        );

        response.setDescription(
                item.getDescription()
        );

        response.setQuantity(
                item.getQuantity()
        );

        response.setRate(
                item.getRate()
        );

        response.setAmount(
                item.getAmount()
        );

        return response;
    }

    private ResidentBillDetailResponse.PaymentResponse
    toPaymentResponse(Payment payment) {

        ResidentBillDetailResponse.PaymentResponse
                response =
                new ResidentBillDetailResponse
                        .PaymentResponse();

        response.setAmount(
                payment.getAmount()
        );

        response.setPaymentDate(
                payment.getPaymentDate()
        );

        response.setPaymentMethod(
                payment.getPaymentMethod()
        );

        response.setReferenceNumber(
                payment.getReferenceNumber()
        );

        response.setNotes(
                payment.getNotes()
        );

        return response;
    }
}