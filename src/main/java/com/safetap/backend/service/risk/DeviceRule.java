package com.safetap.backend.service.risk;

import com.safetap.backend.dto.TransactionRequest;
import com.safetap.backend.model.User;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * +20 if the transaction comes from a device other than the trusted one.
 */
@Component
public class DeviceRule {

    static final int POINTS = 20;

    public List<RuleResult> evaluate(User user, TransactionRequest request) {
        String trusted = user.getTrustedDeviceId();
        if (trusted == null) {
            return List.of(); // no baseline yet
        }
        String current = request.signals() == null ? null : request.signals().deviceId();
        if (current == null || !trusted.equals(current)) {
            return List.of(new RuleResult(POINTS, "Unrecognised device"));
        }
        return List.of();
    }
}
