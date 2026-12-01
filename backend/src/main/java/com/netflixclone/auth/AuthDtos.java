package com.netflixclone.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDtos {
    private AuthDtos() {}

    public record RegisterRequest(
            @NotBlank @Email String email,
            @NotBlank @Size(min = 6, max = 100) String password,
            String profileName
    ) {}

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String password
    ) {}

    public record UserInfo(Long id, String email, String role) {}

    public record AuthResponse(String accessToken, UserInfo user) {}

    public record CreateProfileRequest(
            @NotBlank @Size(max = 64) String name,
            boolean kids,
            String maturityRating
    ) {}

    public record ProfileResponse(
            Long id,
            String name,
            String avatarUrl,
            String maturityRating,
            boolean kids
    ) {
        public static ProfileResponse from(Profile p) {
            return new ProfileResponse(p.getId(), p.getName(), p.getAvatarUrl(), p.getMaturityRating(), p.isKids());
        }
    }
}
