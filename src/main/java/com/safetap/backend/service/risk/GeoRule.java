package com.safetap.backend.service.risk;

import com.safetap.backend.dto.SignalsDto;
import com.safetap.backend.dto.TransactionRequest;
import com.safetap.backend.model.User;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Distance from the user's home location. 0 points under 10 km,
 * scaling linearly to 30 points at 100 km or more.
 */
@Component
public class GeoRule {

    static final double SAFE_KM = 10.0;
    static final double MAX_KM = 100.0;
    static final int MAX_POINTS = 30;
    static final int MISSING_LOCATION_POINTS = 10;

    public List<RuleResult> evaluate(User user, TransactionRequest request) {
        SignalsDto signals = request.signals();
        if (signals == null || signals.latitude() == null || signals.longitude() == null) {
            return List.of(new RuleResult(MISSING_LOCATION_POINTS, "Location signal missing"));
        }

        double km = distanceKm(user.getHomeLat(), user.getHomeLng(),
                signals.latitude(), signals.longitude());
        if (km < SAFE_KM) {
            return List.of();
        }

        double fraction = Math.min(1.0, (km - SAFE_KM) / (MAX_KM - SAFE_KM));
        int points = (int) Math.round(MAX_POINTS * fraction);
        return List.of(new RuleResult(points,
                String.format("Transaction is %.0f km from the usual location", km)));
    }

    /** Haversine distance in kilometres. */
    static double distanceKm(double lat1, double lng1, double lat2, double lng2) {
        double earthRadiusKm = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        return 2 * earthRadiusKm * Math.asin(Math.sqrt(a));
    }
}
