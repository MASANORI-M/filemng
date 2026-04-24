package com.yourname.filemng.repository;

import com.yourname.filemng.entity.Image;
import com.yourname.filemng.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ImageRepository extends JpaRepository<Image, Long> {

    long countByProject(Project project);

    long countByProjectAndPosted(Project project, boolean posted);
}
