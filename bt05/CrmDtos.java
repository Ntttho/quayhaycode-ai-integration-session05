package com.rhotels.crm.dto;

import java.util.List;

public class CrmDtos {

    // Customer Vouchers Request and Response
    public record GetCustomerVouchersRequest(String customerId) {}

    public record Voucher(String code, double discountPercentage, String expiryDate) {}

    public record GetCustomerVouchersResponse(
            List<Voucher> vouchers,
            boolean success,
            String errorMessage
    ) {}

    // Apply Voucher Request and Response
    public record ApplyVoucherRequest(String invoiceId, String voucherCode) {}

    public record ApplyVoucherResponse(
            boolean success,
            String message,
            String invoiceId,
            String voucherApplied,
            Double originalAmount,
            Double finalAmount
    ) {}

    // Model Class representation
    public static class Invoice {
        private final String id;
        private final double originalAmount;
        private double discountedAmount;
        private String status; // "UNPAID", "PAID"
        private String appliedVoucher;

        public Invoice(String id, double originalAmount, String status) {
            this.id = id;
            this.originalAmount = originalAmount;
            this.discountedAmount = originalAmount;
            this.status = status;
            this.appliedVoucher = null;
        }

        public String getId() { return id; }
        public double getOriginalAmount() { return originalAmount; }
        public double getDiscountedAmount() { return discountedAmount; }
        public void setDiscountedAmount(double discountedAmount) { this.discountedAmount = discountedAmount; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getAppliedVoucher() { return appliedVoucher; }
        public void setAppliedVoucher(String appliedVoucher) { this.appliedVoucher = appliedVoucher; }
    }
}