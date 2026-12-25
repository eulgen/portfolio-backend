package com.portfolio.portfolio.service;

import com.portfolio.portfolio.exception.BadRequestException;
import com.portfolio.portfolio.exception.ResourceNotFoundException;
import com.portfolio.portfolio.dto.ExperienceDto;
import com.portfolio.portfolio.entity.Experience;
import com.portfolio.portfolio.repository.ExperienceRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ExperienceService {

    private final ExperienceRepository experiences;

    public ExperienceDto create(ExperienceDto dto) {
        Experience experience = new Experience();
        apply(experience, dto);
        return ExperienceDto.from(experiences.save(experience));
    }

    public ExperienceDto update(UUID id, ExperienceDto dto) {
        Experience experience = experiences.findById(id).orElseThrow(ResourceNotFoundException::new);
        apply(experience, dto);
        return ExperienceDto.from(experience);
    }

    public void delete(UUID id) {
        experiences.delete(experiences.findById(id).orElseThrow(ResourceNotFoundException::new));
    }

    private void apply(Experience e, ExperienceDto dto) {
        var end = dto.current() ? null : dto.end();
        if (end != null && end.isBefore(dto.start())) {
            throw new BadRequestException("La fin doit être postérieure au début");
        }
        e.setPosition(dto.position());
        e.setCompany(dto.company());
        e.setUrl(dto.url());
        e.setLogo(dto.logo());
        e.setColor(dto.color());
        e.setStart(dto.start());
        e.setEnd(end);
        e.setCurrent(dto.current());
    }
}
