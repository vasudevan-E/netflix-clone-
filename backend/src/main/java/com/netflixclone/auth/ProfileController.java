package com.netflixclone.auth;

import com.netflixclone.common.ApiException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/profiles")
public class ProfileController {
    private static final int MAX_PROFILES = 5;
    private final ProfileRepository profileRepository;

    public ProfileController(ProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    @GetMapping
    public List<AuthDtos.ProfileResponse> list(@AuthenticationPrincipal User user) {
        return profileRepository.findByUserIdOrderByIdAsc(user.getId())
                .stream()
                .map(AuthDtos.ProfileResponse::from)
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AuthDtos.ProfileResponse create(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody AuthDtos.CreateProfileRequest req
    ) {
        if (profileRepository.countByUserId(user.getId()) >= MAX_PROFILES) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Maximum of 5 profiles allowed per account");
        }
        Profile profile = new Profile();
        profile.setUserId(user.getId());
        profile.setName(req.name().trim());
        profile.setKids(req.kids());
        profile.setMaturityRating(req.kids() ? "PG" : (req.maturityRating() != null ? req.maturityRating() : "R"));
        return AuthDtos.ProfileResponse.from(profileRepository.save(profile));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal User user, @PathVariable Long id) {
        Profile profile = profileRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Profile not found"));
        if (profileRepository.countByUserId(user.getId()) <= 1) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Cannot delete the last remaining profile");
        }
        profileRepository.delete(profile);
    }
}
