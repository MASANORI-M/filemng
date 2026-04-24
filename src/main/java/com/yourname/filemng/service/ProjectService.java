package com.yourname.filemng.service;

import com.yourname.filemng.entity.Image;
import com.yourname.filemng.entity.Project;
import com.yourname.filemng.entity.User;
import com.yourname.filemng.form.ProjectForm;
import com.yourname.filemng.repository.ImageRepository;
import com.yourname.filemng.repository.ProjectRepository;
import com.yourname.filemng.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ImageRepository imageRepository;
    private final UserRepository userRepository;
    private final StorageService storageService;

    @Transactional(readOnly = true)
    public List<Project> findByUser(User user, String sort) {
        if ("generated".equals(sort)) {
            return projectRepository.findByUserOrderByGeneratedDateDesc(user);
        }
        return projectRepository.findByUserOrderByCreatedAtDesc(user);
    }

    @Transactional(readOnly = true)
    public Project findById(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("プロジェクトが見つかりません: " + id));
    }

    public Project create(ProjectForm form, String email) throws IOException {
        User user = userRepository.findByEmail(email).orElseThrow();

        Project project = new Project();
        project.setUser(user);
        project.setThemeName(form.getThemeName());
        project.setGeneratedDate(form.getGeneratedDate());
        project.setMemo(form.getMemo());
        project = projectRepository.save(project);

        Long pid = project.getId();

        // ZIPをローカルに保存し展開
        Path zipPath = storageService.saveZip(pid, form.getZipFile());
        project.setZipPath("projects/" + pid + "/original.zip");

        List<Path> imagePaths = storageService.extractZip(pid, zipPath);
        project.setImageDirPath("projects/" + pid + "/images");

        // 画像名をDBに登録
        for (int i = 0; i < imagePaths.size(); i++) {
            Path p = imagePaths.get(i);
            Image image = new Image();
            image.setProject(project);
            image.setFileName(p.getFileName().toString());
            image.setFilePath("projects/" + pid + "/images/" + p.getFileName());
            image.setSortOrder(i);
            imageRepository.save(image);
        }

        // プロジェクトのサムネイル生成
        if (form.getThumbnail() != null && !form.getThumbnail().isEmpty()) {
            storageService.saveThumbnail(pid, form.getThumbnail());
        } else if (!imagePaths.isEmpty()) {
            storageService.generateThumbnail(pid, imagePaths.get(0));
        }
        project.setThumbnailPath("projects/" + pid + "/thumbnail.jpg");

        return projectRepository.save(project);
    }

    public Project update(Long id, ProjectForm form) {
        Project project = findById(id);
        project.setThemeName(form.getThemeName());
        project.setGeneratedDate(form.getGeneratedDate());
        project.setMemo(form.getMemo());
        return projectRepository.save(project);
    }

    public void delete(Long id) throws IOException {
        Project project = findById(id);
        storageService.deleteProjectDirectory(id);
        projectRepository.delete(project);
    }
}
