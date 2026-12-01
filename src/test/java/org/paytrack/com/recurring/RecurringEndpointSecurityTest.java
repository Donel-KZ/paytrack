package org.paytrack.com.recurring;

import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.paytrack.com.common.exception.GlobalExceptionHandler;
import org.paytrack.com.invoicing.controller.InvoiceController;
import org.paytrack.com.invoicing.dto.InvoiceResponse;
import org.paytrack.com.invoicing.service.InvoiceService;
import org.paytrack.com.recurring.controller.RecurringTemplateController;
import org.paytrack.com.recurring.dto.RecurringTemplateRequest;
import org.paytrack.com.recurring.dto.RecurringTemplateResponse;
import org.paytrack.com.recurring.service.RecurringInvoiceService;
import org.paytrack.com.security.SecurityConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({RecurringTemplateController.class, InvoiceController.class})
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
public class RecurringEndpointSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private RecurringInvoiceService recurringInvoiceService;

    @MockitoBean
    private InvoiceService invoiceService;

    private static final UUID TEMPLATE_ID = UUID.randomUUID();
    private static final UUID CUSTOMER_ID = UUID.randomUUID();
    private static final UUID INVOICE_ID = UUID.randomUUID();

    private RecurringTemplateRequest validRequest() {
        RecurringTemplateRequest req = new RecurringTemplateRequest();
        req.setCustomerId(CUSTOMER_ID);
        req.setSeriesKey("DEFAULT");
        req.setScheduleDay(15);
        req.setTimezone("Asia/Kolkata");
        req.setSupplierState("Maharashtra");
        req.setPlaceOfSupply("Maharashtra");
        req.setCurrency("INR");
        req.setDescription("Monthly Subscription");
        req.setQuantity(new BigDecimal("1"));
        req.setUnitPrice(new BigDecimal("5000.00"));
        req.setTaxRate(new BigDecimal("18.00"));
        req.setPaymentTermsDays(30);
        return req;
    }

    @Nested
    @DisplayName("POST /api/v1/recurring-templates")
    class CreateTemplateSecurity {

        @Test
        @WithMockUser(roles = "FINANCE_MANAGER")
        void financeManagerCanCreateTemplate() throws Exception {
            when(recurringInvoiceService.createTemplate(any(), any())).thenReturn(new RecurringTemplateResponse());

            mockMvc.perform(post("/api/v1/recurring-templates")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validRequest())))
                    .andExpect(status().isCreated());
        }

        @Test
        @WithMockUser(roles = "ACCOUNTANT")
        void accountantCannotCreateTemplate() throws Exception {
            mockMvc.perform(post("/api/v1/recurring-templates")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validRequest())))
                    .andExpect(status().isForbidden());
        }

        @Test
        @WithMockUser(roles = "OWNER")
        void invalidScheduleDayReturns400() throws Exception {
            RecurringTemplateRequest bad = validRequest();
            bad.setScheduleDay(32);

            mockMvc.perform(post("/api/v1/recurring-templates")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(bad)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                    .andExpect(jsonPath("$.fieldErrors[0].field").value("scheduleDay"));
        }
    }

    @Nested
    @DisplayName("GET /api/v1/recurring-templates")
    class ListTemplatesSecurity {

        @Test
        @WithMockUser(roles = "ACCOUNTANT")
        void accountantCanListTemplates() throws Exception {
            when(recurringInvoiceService.listTemplates(any())).thenReturn(List.of(new RecurringTemplateResponse()));

            mockMvc.perform(get("/api/v1/recurring-templates"))
                    .andExpect(status().isOk());
        }

        @Test
        @WithMockUser(roles = "COLLECTOR")
        void collectorCannotListTemplates() throws Exception {
            mockMvc.perform(get("/api/v1/recurring-templates"))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("GET /api/v1/recurring-templates/{id}")
    class GetTemplateSecurity {

        @Test
        @WithMockUser(roles = "READ_ONLY")
        void readOnlyCanViewTemplate() throws Exception {
            when(recurringInvoiceService.getTemplate(any(), eq(TEMPLATE_ID))).thenReturn(new RecurringTemplateResponse());

            mockMvc.perform(get("/api/v1/recurring-templates/" + TEMPLATE_ID))
                    .andExpect(status().isOk());
        }

        @Test
        @WithMockUser(roles = "COLLECTOR")
        void collectorCannotViewTemplate() throws Exception {
            mockMvc.perform(get("/api/v1/recurring-templates/" + TEMPLATE_ID))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("PUT /api/v1/recurring-templates/{id}")
    class UpdateTemplateSecurity {

        @Test
        @WithMockUser(roles = "OWNER")
        void ownerCanUpdateTemplate() throws Exception {
            when(recurringInvoiceService.updateTemplate(any(), eq(TEMPLATE_ID), any())).thenReturn(new RecurringTemplateResponse());

            mockMvc.perform(put("/api/v1/recurring-templates/" + TEMPLATE_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validRequest())))
                    .andExpect(status().isOk());
        }

        @Test
        @WithMockUser(roles = "ACCOUNTANT")
        void accountantCannotUpdateTemplate() throws Exception {
            mockMvc.perform(put("/api/v1/recurring-templates/" + TEMPLATE_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validRequest())))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("DELETE /api/v1/recurring-templates/{id}")
    class DeleteTemplateSecurity {

        @Test
        @WithMockUser(roles = "FINANCE_MANAGER")
        void financeManagerCanDeleteTemplate() throws Exception {
            doNothing().when(recurringInvoiceService).deleteTemplate(any(), eq(TEMPLATE_ID));

            mockMvc.perform(delete("/api/v1/recurring-templates/" + TEMPLATE_ID))
                    .andExpect(status().isNoContent());
        }

        @Test
        @WithMockUser(roles = "READ_ONLY")
        void readOnlyCannotDeleteTemplate() throws Exception {
            mockMvc.perform(delete("/api/v1/recurring-templates/" + TEMPLATE_ID))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("POST /api/v1/recurring-templates/{id}/activate & deactivate")
    class ActivateTemplateSecurity {

        @Test
        @WithMockUser(roles = "OWNER")
        void ownerCanActivateTemplate() throws Exception {
            when(recurringInvoiceService.activateTemplate(any(), eq(TEMPLATE_ID))).thenReturn(new RecurringTemplateResponse());

            mockMvc.perform(post("/api/v1/recurring-templates/" + TEMPLATE_ID + "/activate"))
                    .andExpect(status().isOk());
        }

        @Test
        @WithMockUser(roles = "ACCOUNTANT")
        void accountantCannotActivateTemplate() throws Exception {
            mockMvc.perform(post("/api/v1/recurring-templates/" + TEMPLATE_ID + "/activate"))
                    .andExpect(status().isForbidden());
        }

        @Test
        @WithMockUser(roles = "FINANCE_MANAGER")
        void financeManagerCanDeactivateTemplate() throws Exception {
            when(recurringInvoiceService.deactivateTemplate(any(), eq(TEMPLATE_ID))).thenReturn(new RecurringTemplateResponse());

            mockMvc.perform(post("/api/v1/recurring-templates/" + TEMPLATE_ID + "/deactivate"))
                    .andExpect(status().isOk());
        }

        @Test
        @WithMockUser(roles = "COLLECTOR")
        void collectorCannotDeactivateTemplate() throws Exception {
            mockMvc.perform(post("/api/v1/recurring-templates/" + TEMPLATE_ID + "/deactivate"))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("GET /api/v1/invoices & GET /api/v1/invoices/{id}")
    class InvoicesReadSecurity {

        @Test
        @WithMockUser(roles = "COLLECTOR")
        void collectorCanListInvoices() throws Exception {
            when(invoiceService.listInvoices(any())).thenReturn(List.of(new InvoiceResponse()));

            mockMvc.perform(get("/api/v1/invoices"))
                    .andExpect(status().isOk());
        }

        @Test
        void unauthenticatedCannotListInvoices() throws Exception {
            mockMvc.perform(get("/api/v1/invoices"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @WithMockUser(roles = "READ_ONLY")
        void readOnlyCanViewInvoice() throws Exception {
            when(invoiceService.getInvoice(any(), eq(INVOICE_ID))).thenReturn(new InvoiceResponse());

            mockMvc.perform(get("/api/v1/invoices/" + INVOICE_ID))
                    .andExpect(status().isOk());
        }

        @Test
        void unauthenticatedCannotViewInvoice() throws Exception {
            mockMvc.perform(get("/api/v1/invoices/" + INVOICE_ID))
                    .andExpect(status().isUnauthorized());
        }
    }
}
