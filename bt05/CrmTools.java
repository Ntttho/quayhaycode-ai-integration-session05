package com.rhotels.crm.tool;

import com.rhotels.crm.dto.CrmDtos.ApplyVoucherRequest;
import com.rhotels.crm.dto.CrmDtos.ApplyVoucherResponse;
import com.rhotels.crm.dto.CrmDtos.GetCustomerVouchersRequest;
import com.rhotels.crm.dto.CrmDtos.GetCustomerVouchersResponse;
import com.rhotels.crm.service.CrmService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;
import java.util.function.Function;

@Configuration
public class CrmTools {

    private final CrmService crmService;

    public CrmTools(CrmService crmService) {
        this.crmService = crmService;
    }

    @Bean
    @Description("Retrieve valid vouchers and discount codes for a given customer identifier (CustomerID).")
    public Function<GetCustomerVouchersRequest, GetCustomerVouchersResponse> getCustomerVouchers() {
        return request -> crmService.getCustomerVouchers(request.customerId());
    }

    @Bean
    @Description("Apply a specific voucher coupon code to an invoice invoiceId. Updates the invoice database and returns final calculations.")
    public Function<ApplyVoucherRequest, ApplyVoucherResponse> applyVoucherToInvoice() {
        return request -> crmService.applyVoucherToInvoice(request.invoiceId(), request.voucherCode());
    }
}