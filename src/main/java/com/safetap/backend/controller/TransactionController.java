package com.safetap.backend.controller;

import com.safetap.backend.dto.OtpRequest;
import com.safetap.backend.dto.RiskResponse;
import com.safetap.backend.dto.TransactionRequest;
import com.safetap.backend.dto.TransactionView;
import com.safetap.backend.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    /** Submit a transaction with its signals; returns the risk decision. */
    @PostMapping
    public RiskResponse submit(@Valid @RequestBody TransactionRequest request) {
        return transactionService.submit(request);
    }

    /** Step-up verification for MEDIUM risk transactions (demo OTP: 123456). */
    @PostMapping("/{id}/verify-otp")
    public RiskResponse verifyOtp(@PathVariable Long id, @RequestBody OtpRequest request) {
        return transactionService.verifyOtp(id, request.otp());
    }

    /** Latest 50 transactions, newest first. Optional ?userId= filter. */
    @GetMapping
    public List<TransactionView> list(@RequestParam(required = false) Long userId) {
        return transactionService.list(userId);
    }
}
