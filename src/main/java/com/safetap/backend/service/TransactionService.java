package com.safetap.backend.service;

import com.safetap.backend.dto.RiskResponse;
import com.safetap.backend.dto.SignalsDto;
import com.safetap.backend.dto.TransactionRequest;
import com.safetap.backend.dto.TransactionView;
import com.safetap.backend.model.RiskLevel;
import com.safetap.backend.model.Transaction;
import com.safetap.backend.model.TransactionStatus;
import com.safetap.backend.model.User;
import com.safetap.backend.repository.TransactionRepository;
import com.safetap.backend.repository.UserRepository;
import com.safetap.backend.service.risk.RiskAssessment;
import com.safetap.backend.service.risk.RiskScoringService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

@Service
public class TransactionService {

    /** Demo only: the step-up OTP is always this value. */
    static final String DEMO_OTP = "123456";

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final RiskScoringService riskScoringService;

    public TransactionService(UserRepository userRepository,
                              TransactionRepository transactionRepository,
                              RiskScoringService riskScoringService) {
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
        this.riskScoringService = riskScoringService;
    }

    @Transactional
    public RiskResponse submit(TransactionRequest request) {
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if (request.amount() > user.getBalance()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insufficient balance");
        }

        Instant now = Instant.now();
        // Assess BEFORE saving so this transaction does not count against itself.
        RiskAssessment assessment = riskScoringService.assess(user, request, now);

        SignalsDto signals = request.signals();
        Transaction tx = new Transaction();
        tx.setUserId(user.getId());
        tx.setAmount(request.amount());
        tx.setRecipient(request.recipient());
        tx.setCreatedAt(now);
        tx.setLatitude(signals.latitude());
        tx.setLongitude(signals.longitude());
        tx.setDeviceId(signals.deviceId());
        tx.setRiskScore(assessment.score());
        tx.setRiskLevel(assessment.level());
        tx.setReasons(String.join("|", assessment.reasons()));

        if (assessment.level() == RiskLevel.LOW) {
            tx.setStatus(TransactionStatus.COMPLETED);
            user.setBalance(user.getBalance() - request.amount());
            userRepository.save(user);
        } else if (assessment.level() == RiskLevel.MEDIUM) {
            tx.setStatus(TransactionStatus.PENDING_OTP);
        } else {
            tx.setStatus(TransactionStatus.HELD);
        }

        tx = transactionRepository.save(tx);
        return toResponse(tx);
    }

    @Transactional
    public RiskResponse verifyOtp(Long transactionId, String otp) {
        Transaction tx = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction not found"));

        if (tx.getStatus() != TransactionStatus.PENDING_OTP) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Transaction is not awaiting OTP");
        }
        if (!DEMO_OTP.equals(otp)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid OTP");
        }

        User user = userRepository.findById(tx.getUserId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        if (tx.getAmount() > user.getBalance()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insufficient balance");
        }

        user.setBalance(user.getBalance() - tx.getAmount());
        userRepository.save(user);
        tx.setStatus(TransactionStatus.COMPLETED);
        tx = transactionRepository.save(tx);
        return toResponse(tx);
    }

    @Transactional(readOnly = true)
    public List<TransactionView> list(Long userId) {
        List<Transaction> transactions = (userId == null)
                ? transactionRepository.findTop50ByOrderByIdDesc()
                : transactionRepository.findTop50ByUserIdOrderByIdDesc(userId);
        return transactions.stream().map(this::toView).toList();
    }

    private RiskResponse toResponse(Transaction tx) {
        return new RiskResponse(tx.getId(), tx.getRiskScore(), tx.getRiskLevel(),
                tx.getStatus(), splitReasons(tx.getReasons()));
    }

    private TransactionView toView(Transaction tx) {
        return new TransactionView(tx.getId(), tx.getUserId(), tx.getAmount(), tx.getRecipient(),
                tx.getCreatedAt(), tx.getLatitude(), tx.getLongitude(), tx.getDeviceId(),
                tx.getRiskScore(), tx.getRiskLevel(), tx.getStatus(), splitReasons(tx.getReasons()));
    }

    private List<String> splitReasons(String reasons) {
        if (reasons == null || reasons.isBlank()) {
            return List.of();
        }
        return Arrays.asList(reasons.split("\\|"));
    }
}
