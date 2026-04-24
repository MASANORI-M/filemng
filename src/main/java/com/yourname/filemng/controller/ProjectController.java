package com.yourname.filemng.controller;

import com.yourname.filemng.entity.Project;
import com.yourname.filemng.entity.Tag;
import com.yourname.filemng.entity.User;
import com.yourname.filemng.form.ProjectForm;
import com.yourname.filemng.repository.UserRepository;
import com.yourname.filemng.service.ProjectService;
import com.yourname.filemng.service.TagService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;
    private final TagService tagService;
    private final UserRepository userRepository;

    @GetMapping("/dashboard")
    public String dashboard(Model model,
                            @AuthenticationPrincipal UserDetails userDetails,
                            @RequestParam(defaultValue = "created") String sort) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        model.addAttribute("projects", projectService.findByUser(user, sort));
        model.addAttribute("sort", sort);
        return "dashboard";
    }

    @GetMapping("/projects/new")
    public String newForm(Model model) {
        model.addAttribute("projectForm", new ProjectForm());
        return "project/new";
    }

    @PostMapping("/projects")
    public String create(@Valid @ModelAttribute ProjectForm form,
                         BindingResult result,
                         @AuthenticationPrincipal UserDetails userDetails,
                         Model model) {
        if (form.getZipFile() == null || form.getZipFile().isEmpty()) {
            result.rejectValue("zipFile", "error.zipFile", "ZIPファイルを選択してください");
        }
        if (result.hasErrors()) {
            return "project/new";
        }
        try {
            projectService.create(form, userDetails.getUsername());
        } catch (IOException e) {
            model.addAttribute("errorMessage", "ファイルの保存中にエラーが発生しました: " + e.getMessage());
            return "project/new";
        }
        return "redirect:/dashboard";
    }

    @GetMapping("/projects/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Project project = projectService.findById(id);
        List<Tag> tags = tagService.findByProjectId(id);

        List<Map<String, Object>> imagesData = project.getImages().stream().map(img -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", img.getId());
            m.put("url", "/uploads/" + img.getFilePath());
            m.put("fileName", img.getFileName());
            m.put("rating", img.getRating());
            m.put("posted", img.isPosted());
            m.put("tagIds", img.getTags().stream().map(Tag::getId).collect(Collectors.toList()));
            return m;
        }).collect(Collectors.toList());

        List<Map<String, Object>> tagsData = tags.stream().map(tag -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", tag.getId());
            m.put("name", tag.getName());
            m.put("color", tag.getColor());
            return m;
        }).collect(Collectors.toList());

        model.addAttribute("project", project);
        model.addAttribute("imagesData", imagesData);
        model.addAttribute("tagsData", tagsData);
        return "project/detail";
    }

    @GetMapping("/projects/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Project project = projectService.findById(id);
        ProjectForm form = new ProjectForm();
        form.setThemeName(project.getThemeName());
        form.setGeneratedDate(project.getGeneratedDate());
        form.setMemo(project.getMemo());
        model.addAttribute("projectForm", form);
        model.addAttribute("projectId", id);
        return "project/edit";
    }

    @PostMapping("/projects/{id}/edit")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute ProjectForm form,
                         BindingResult result,
                         Model model) {
        if (result.hasErrors()) {
            model.addAttribute("projectId", id);
            return "project/edit";
        }
        projectService.update(id, form);
        return "redirect:/projects/" + id;
    }

    @PostMapping("/projects/{id}/delete")
    public String delete(@PathVariable Long id) {
        try {
            projectService.delete(id);
        } catch (IOException e) {
            // ファイル削除失敗はログのみ。DBレコードは削除済み。
        }
        return "redirect:/dashboard";
    }
}
