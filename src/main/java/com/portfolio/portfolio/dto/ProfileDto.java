package com.portfolio.portfolio.dto;

import com.portfolio.portfolio.entity.Profile;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record ProfileDto(
        @NotBlank @Size(max = 255) String fullName,
        @NotBlank @Size(max = 255) String role,
        @NotNull String photo,
        @NotBlank @Email @Size(max = 255) String email,
        @NotNull @Size(max = 255) String phone,
        @NotNull @Size(max = 255) String location,
        @NotNull String description,
        @NotNull String cv,
        @NotNull List<@NotNull @Valid SocialLinkDto> socials) {

    public static ProfileDto from(Profile p) {
        return new ProfileDto(p.getFullName(), p.getRole(), p.getPhoto(), p.getEmail(), p.getPhone(),
                p.getLocation(), p.getDescription(), p.getCv(),
                p.getSocials().stream().map(SocialLinkDto::from).toList());
    }

    public static ProfileDto empty() {
        return new ProfileDto("", "", "", "", "", "", "", "", List.of());
    }
}
