package com.portfolio.portfolio.service;

import com.portfolio.portfolio.exception.BadRequestException;
import com.portfolio.portfolio.exception.ResourceNotFoundException;
import com.portfolio.portfolio.dto.ProjectDto;
import com.portfolio.portfolio.entity.Project;
import com.portfolio.portfolio.repository.ProjectRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ProjectService {

    private final ProjectRepository projects;

    public ProjectDto create(ProjectDto dto) {
        Project project = new Project();
        apply(project, dto);
        return ProjectDto.from(projects.save(project));
    }

    public ProjectDto update(UUID id, ProjectDto dto) {
        Project project = projects.findById(id).orElseThrow(ResourceNotFoundException::new);
        apply(project, dto);
        return ProjectDto.from(project);
    }

    public void delete(UUID id) {
        projects.delete(projects.findById(id).orElseThrow(ResourceNotFoundException::new));
    }

    private void apply(Project p, ProjectDto dto) {
        if (dto.end() != null && dto.end().isBefore(dto.start())) {
            throw new BadRequestException("La fin doit être postérieure au début");
        }
        p.setTitle(dto.title());
        p.setDescription(dto.description());
        p.setImage(dto.image());
        p.setCategory(dto.category());
        p.getTags().clear();
        p.getTags().addAll(dto.tags());
        p.setGithub(dto.github());
        p.setDemo(dto.demo());
        p.setPlatform(dto.demo().isBlank() ? "" : dto.platform());
        p.setStart(dto.start());
        p.setEnd(dto.end());
    }
}
