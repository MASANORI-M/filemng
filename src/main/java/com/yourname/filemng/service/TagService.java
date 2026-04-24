package com.yourname.filemng.service;

import com.yourname.filemng.entity.Project;
import com.yourname.filemng.entity.Tag;
import com.yourname.filemng.repository.ProjectRepository;
import com.yourname.filemng.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class TagService {

    private final TagRepository tagRepository;
    private final ProjectRepository projectRepository;

    public List<Tag> findByProjectId(Long projectId) {
        return tagRepository.findByProjectIdOrderByName(projectId);
    }

    public Tag create(Long projectId, String name, String color) {
        Project project = projectRepository.findById(projectId).orElseThrow();
        Tag tag = new Tag();
        tag.setProject(project);
        tag.setName(name);
        tag.setColor(color != null && !color.isBlank() ? color : "#6B7280");
        return tagRepository.save(tag);
    }

    public void delete(Long tagId) {
        tagRepository.deleteById(tagId);
    }
}
