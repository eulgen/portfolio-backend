package com.portfolio.portfolio.service;

import com.portfolio.portfolio.exception.BadRequestException;
import com.portfolio.portfolio.exception.ResourceNotFoundException;
import com.portfolio.portfolio.dto.*;
import com.portfolio.portfolio.entity.Skill;
import com.portfolio.portfolio.entity.SkillCategory;
import com.portfolio.portfolio.repository.SkillCategoryRepository;
import com.portfolio.portfolio.repository.SkillRepository;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class SkillService {

    private final SkillCategoryRepository categories;
    private final SkillRepository skills;

    public SkillCategoryDto createCategory(SkillCategoryDto dto) {
        SkillCategory category = new SkillCategory();
        category.setDisplayOrder(categories.findAll().stream()
                .mapToInt(SkillCategory::getDisplayOrder).max().orElse(-1) + 1);
        apply(category, dto);
        return SkillCategoryDto.from(categories.save(category));
    }

    public SkillCategoryDto updateCategory(UUID id, SkillCategoryDto dto) {
        SkillCategory category = category(id);
        apply(category, dto);
        return SkillCategoryDto.from(category);
    }

    public void deleteCategory(UUID id) {
        categories.delete(category(id));
    }

    public void reorder(List<UUID> ids) {
        List<SkillCategory> all = categories.findAll();
        if (ids.size() != all.size() || new HashSet<>(ids).size() != ids.size()
                || !all.stream().allMatch(c -> ids.contains(c.getId()))) {
            throw new BadRequestException("La liste doit contenir chaque catégorie une seule fois");
        }
        all.forEach(c -> c.setDisplayOrder(ids.indexOf(c.getId())));
    }

    public SkillDto createSkill(UUID categoryId, SkillDto dto) {
        SkillCategory category = category(categoryId);
        Skill skill = new Skill();
        skill.setCategory(category);
        skill.setDisplayOrder(category.getSkills().stream()
                .mapToInt(Skill::getDisplayOrder).max().orElse(-1) + 1);
        apply(skill, dto);
        return SkillDto.from(skills.save(skill));
    }

    public SkillDto updateSkill(UUID id, SkillDto dto) {
        Skill skill = skills.findById(id).orElseThrow(ResourceNotFoundException::new);
        apply(skill, dto);
        return SkillDto.from(skill);
    }

    public void deleteSkill(UUID id) {
        skills.delete(skills.findById(id).orElseThrow(ResourceNotFoundException::new));
    }

    private SkillCategory category(UUID id) {
        return categories.findById(id).orElseThrow(ResourceNotFoundException::new);
    }

    private void apply(SkillCategory category, SkillCategoryDto dto) {
        category.setTitle(dto.title());
        category.setDescription(dto.description());
        category.setIcon(dto.icon());
    }

    private void apply(Skill skill, SkillDto dto) {
        skill.setName(dto.name());
        skill.setIcon(dto.icon());
        skill.setHighlight(dto.highlight());
    }
}
