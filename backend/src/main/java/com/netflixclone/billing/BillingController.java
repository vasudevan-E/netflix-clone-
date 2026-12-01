package com.netflixclone.billing;

import com.netflixclone.auth.User;
import com.netflixclone.common.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class BillingController {
    private final PlanRepository planRepository;
    private final SubscriptionRepository subscriptionRepository;

    public BillingController(PlanRepository planRepository, SubscriptionRepository subscriptionRepository) {
        this.planRepository = planRepository;
        this.subscriptionRepository = subscriptionRepository;
    }

    @GetMapping("/plans")
    public List<Plan> listPlans() {
        return planRepository.findAll();
    }

    @GetMapping("/subscriptions/me")
    public Map<String, Object> mySubscription(@AuthenticationPrincipal User user) {
        Subscription sub = subscriptionRepository.findFirstByUserIdAndStatusOrderByIdDesc(user.getId(), "ACTIVE")
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No active subscription"));
        return Map.of(
                "id", sub.getId(),
                "status", sub.getStatus(),
                "currentPeriodEnd", sub.getCurrentPeriodEnd(),
                "plan", sub.getPlan()
        );
    }

    @PostMapping("/subscriptions")
    public Map<String, Object> switchPlan(
            @AuthenticationPrincipal User user,
            @RequestBody Map<String, Long> body
    ) {
        Long planId = body.get("planId");
        Plan plan = planRepository.findById(planId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Plan not found"));
        subscriptionRepository.findFirstByUserIdAndStatusOrderByIdDesc(user.getId(), "ACTIVE")
                .ifPresent(existing -> {
                    existing.setStatus("CANCELLED");
                    subscriptionRepository.save(existing);
                });
        Subscription sub = new Subscription();
        sub.setUserId(user.getId());
        sub.setPlan(plan);
        sub.setStatus("ACTIVE");
        sub.setCurrentPeriodEnd(Instant.now().plus(30, ChronoUnit.DAYS));
        sub = subscriptionRepository.save(sub);
        return Map.of(
                "id", sub.getId(),
                "status", sub.getStatus(),
                "currentPeriodEnd", sub.getCurrentPeriodEnd(),
                "plan", sub.getPlan()
        );
    }
}
