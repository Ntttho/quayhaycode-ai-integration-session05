package com.rhotels.crm.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.PromptChatMemoryAdvisor;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.web.bind.annotation.*;

import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_CONVERSATION_ID_KEY;
import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_RETRIEVE_SIZE_KEY;

@RestController
@RequestMapping("/api/crm")
@CrossOrigin(origins = "*")
public class CrmChatController {

    private final ChatClient chatClient;

    public CrmChatController(ChatClient.Builder chatClientBuilder) {
        // Configure standard chat client with default system instructions and safe tools execution context.
        this.chatClient = chatClientBuilder
                .defaultSystem("""
                        You are an expert CRM Support Agent for R-Hotels.
                        Your objective is to assist customers with applying promotional vouchers to their invoice tickets.
                        
                        BUSINESS PROTOCOLS:
                        1. Before retrieving vouchers or executing transactions, you MUST identify the Customer ID (e.g. KH888) and the Invoice ID (e.g. HD999).
                        2. Read the chat history to see if the customer has provided their identity. If not, politely ask for it first!
                        3. Once the Customer ID is available, call 'getCustomerVouchers' to retrieve available discounts.
                        4. Analyze and select the ABSOLUTE BEST voucher (i.e. highest percentage rate) that is still valid.
                        5. Apply that best voucher automatically to the target invoice using 'applyVoucherToInvoice'.
                        6. If any tool call reports an error (e.g. already paid invoice, expired vouchers), translate the response details back to the user clearly. Do NOT crash, make up voucher codes or simulate calculations manually.
                        """)
                .defaultAdvisors(new PromptChatMemoryAdvisor(new InMemoryChatMemory()))
                .defaultFunctions("getCustomerVouchers", "applyVoucherToInvoice")
                .build();
    }

    @GetMapping("/chat")
    public String chat(
            @RequestParam("message") String message,
            @RequestParam(value = "sessionId", defaultValue = "default-session") String sessionId
    ) {
        return this.chatClient.prompt()
                .user(message)
                .advisors(advisorSpec -> advisorSpec
                        .param(CHAT_MEMORY_CONVERSATION_ID_KEY, sessionId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 100))
                .call()
                .content();
    }
}