package com.rhotels.crm.service;

import com.rhotels.crm.dto.CrmDtos.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CrmService {
    private static final Logger log = LoggerFactory.getLogger(CrmService.class);

    // In-memory simulated databases
    private final Map<String, List<Voucher>> customerVouchersDb = new ConcurrentHashMap<>();
    private final Map<String, Invoice> invoiceDb = new ConcurrentHashMap<>();

    public CrmService() {
        initializeMockData();
    }

    private void initializeMockData() {
        // Setup mock vouchers for Customer KH888
        List<Voucher> vouchers = new ArrayList<>();
        vouchers.add(new Voucher("VIP20", 20.0, LocalDate.now().plusDays(10).toString()));
        vouchers.add(new Voucher("WELCOME10", 10.0, LocalDate.now().plusDays(30).toString()));
        vouchers.add(new Voucher("EXPIRED5", 5.0, LocalDate.now().minusDays(2).toString())); // Expired
        customerVouchersDb.put("KH888", vouchers);

        // Setup mock invoices
        invoiceDb.put("HD999", new Invoice("HD999", 1000.0, "UNPAID"));
        invoiceDb.put("HD777", new Invoice("HD777", 500.0, "PAID")); // Already paid invoice
    }

    /**
     * Safe tool implementation to retrieve customer vouchers.
     * Prevents system failure if Customer ID is invalid or missing.
     */
    public GetCustomerVouchersResponse getCustomerVouchers(String customerId) {
        log.info("Tool: Fetching vouchers for customerId: {}", customerId);
        if (customerId == null || customerId.trim().isEmpty()) {
            return new GetCustomerVouchersResponse(List.of(), false, "Customer ID is missing or invalid.");
        }

        List<Voucher> vouchers = customerVouchersDb.get(customerId);
        if (vouchers == null || vouchers.isEmpty()) {
            return new GetCustomerVouchersResponse(List.of(), false, "No active vouchers found for Customer " + customerId);
        }

        return new GetCustomerVouchersResponse(vouchers, true, null);
    }

    /**
     * Safe tool implementation to apply a voucher to an invoice with robust business checks.
     * Validates paid status, voucher expiry, and prevents runtime exceptions.
     */
    public ApplyVoucherResponse applyVoucherToInvoice(String invoiceId, String voucherCode) {
        log.info("Tool: Applying voucher {} to invoice {}", voucherCode, invoiceId);

        if (invoiceId == null || invoiceId.trim().isEmpty()) {
            return new ApplyVoucherResponse(false, "Invoice ID must not be empty.", null, null, null, null);
        }
        if (voucherCode == null || voucherCode.trim().isEmpty()) {
            return new ApplyVoucherResponse(false, "Voucher code must not be empty.", invoiceId, null, null, null);
        }

        Invoice invoice = invoiceDb.get(invoiceId);
        if (invoice == null) {
            return new ApplyVoucherResponse(false, "Invoice with ID " + invoiceId + " does not exist in our database.", invoiceId, voucherCode, null, null);
        }

        // Defensive Guard: Check if invoice is already paid
        if ("PAID".equalsIgnoreCase(invoice.getStatus())) {
            return new ApplyVoucherResponse(false, "Cannot apply voucher. Invoice " + invoiceId + " has already been paid.", invoiceId, voucherCode, invoice.getOriginalAmount(), invoice.getDiscountedAmount());
        }

        // Resolve voucher configuration discount percentage
        double discountPercentage = 0.0;
        boolean voucherFound = false;
        boolean expired = false;

        // Find voucher definition to validate it
        for (Map.Entry<String, List<Voucher>> entry : customerVouchersDb.entrySet()) {
            for (Voucher v : entry.getValue()) {
                if (v.code().equalsIgnoreCase(voucherCode)) {
                    voucherFound = true;
                    LocalDate expiry = LocalDate.parse(v.expiryDate());
                    if (expiry.isBefore(LocalDate.now())) {
                        expired = true;
                    } else {
                        discountPercentage = v.discountPercentage();
                    }
                    break;
                }
            }
        }

        if (!voucherFound) {
            return new ApplyVoucherResponse(false, "Voucher " + voucherCode + " is invalid or does not exist in CRM.", invoiceId, voucherCode, invoice.getOriginalAmount(), invoice.getDiscountedAmount());
        }

        if (expired) {
            return new ApplyVoucherResponse(false, "Voucher " + voucherCode + " has expired.", invoiceId, voucherCode, invoice.getOriginalAmount(), invoice.getDiscountedAmount());
        }

        // Calculations and State persistence
        double originalAmount = invoice.getOriginalAmount();
        double finalAmount = originalAmount * (1.0 - (discountPercentage / 100.0));
        
        invoice.setDiscountedAmount(finalAmount);
        invoice.setAppliedVoucher(voucherCode);

        log.info("Voucher applied successfully. Original: {}, Final: {}", originalAmount, finalAmount);
        return new ApplyVoucherResponse(
                true,
                "Voucher " + voucherCode + " successfully applied! Discount of " + discountPercentage + "% has been processed.",
                invoiceId,
                voucherCode,
                originalAmount,
                finalAmount
        );
    }
}