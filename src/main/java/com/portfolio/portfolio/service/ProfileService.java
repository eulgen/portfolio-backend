package com.portfolio.portfolio.service;

import com.portfolio.portfolio.dto.*;
import com.portfolio.portfolio.entity.Profile;
import com.portfolio.portfolio.entity.SocialLink;
import com.portfolio.portfolio.repository.ProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ProfileService {

    private final ProfileRepository profiles;

    /** Remplace le profil et ses réseaux sociaux (le formulaire envoie l'ensemble). */
    public ProfileDto update(ProfileDto dto) {
        Profile profile = profiles.findAll().stream().findFirst().orElseGet(Profile::new);
        profile.setFullName(dto.fullName());
        profile.setRole(dto.role());
        profile.setPhoto(dto.photo());
        profile.setEmail(dto.email());
        profile.setPhone(dto.phone());
        profile.setLocation(dto.location());
        profile.setDescription(dto.description());
        profile.setCv(dto.cv());

        profile.getSocials().clear();
        for (int i = 0; i < dto.socials().size(); i++) {
            SocialLink link = new SocialLink();
            link.setNetwork(dto.socials().get(i).network());
            link.setUrl(dto.socials().get(i).url());
            link.setDisplayOrder(i);
            link.setProfile(profile);
            profile.getSocials().add(link);
        }
        return ProfileDto.from(profiles.saveAndFlush(profile));
    }
}
