package com.yourname.filemng.repository;

import com.yourname.filemng.entity.Project;
import com.yourname.filemng.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findByUserOrderByCreatedAtDesc(User user);

    List<Project> findByUserOrderByGeneratedDateDesc(User user);

    List<Project> findAllByOrderByCreatedAtDesc();
}
