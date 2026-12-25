package com.portfolio.portfolio.dto;

import com.portfolio.portfolio.entity.SocialLink;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SocialLinkDto(String id, @NotBlank @Size(max = 255) String network, @NotBlank String url) {

    public static SocialLinkDto from(SocialLink link) {
        return new SocialLinkDto(link.getId().toString(), link.getNetwork(), link.getUrl());
    }
}
