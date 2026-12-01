package com.netflixclone.auth;

import com.netflixclone.billing.Plan;
import com.netflixclone.billing.PlanRepository;
import com.netflixclone.billing.Subscription;
import com.netflixclone.billing.SubscriptionRepository;
import com.netflixclone.common.ApiException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserRepository userRepository;
    private final ProfileRepository profileRepository;
    private final PlanRepository planRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(
            UserRepository userRepository,
            ProfileRepository profileRepository,
            PlanRepository planRepository,
            SubscriptionRepository subscriptionRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.planRepository = planRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public AuthDtos.AuthResponse register(@Valid @RequestBody AuthDtos.RegisterRequest req) {
        if (userRepository.existsByEmailIgnoreCase(req.email())) {
            throw new ApiException(HttpStatus.CONFLICT, "Email is already registered");
        }
        User user = new User();
        user.setEmail(req.email().trim().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user = userRepository.save(user);

        Profile profile = new Profile();
        profile.setUserId(user.getId());
        profile.setName((req.profileName() != null && !req.profileName().isBlank()) ? req.profileName().trim() : "Member");
        profileRepository.save(profile);

        Plan defaultPlan = planRepository.findByNameIgnoreCase("Standard")
                .orElseGet(() -> planRepository.findAll().stream().findFirst().orElse(null));
        if (defaultPlan != null) {
            Subscription sub = new Subscription();
            sub.setUserId(user.getId());
            sub.setPlan(defaultPlan);
            sub.setStatus("ACTIVE");
            sub.setCurrentPeriodEnd(Instant.now().plus(30, ChronoUnit.DAYS));
            subscriptionRepository.save(sub);
        }

        String token = jwtService.generateToken(user);
        return new AuthDtos.AuthResponse(token, new AuthDtos.UserInfo(user.getId(), user.getEmail(), user.getRole()));
    }

    @PostMapping("/login")
    public AuthDtos.AuthResponse login(@Valid @RequestBody AuthDtos.LoginRequest req) {
        User user = userRepository.findByEmailIgnoreCase(req.email().trim())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        if (!passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
        String token = jwtService.generateToken(user);
        return new AuthDtos.AuthResponse(token, new AuthDtos.UserInfo(user.getId(), user.getEmail(), user.getRole()));
    }

    @GetMapping("/me")
    public AuthDtos.UserInfo me(@AuthenticationPrincipal User user) {
        if (user == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Not authenticated");
        }
        return new AuthDtos.UserInfo(user.getId(), user.getEmail(), user.getRole());
    }
}
