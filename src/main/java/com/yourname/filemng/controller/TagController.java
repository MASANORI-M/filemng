package com.yourname.filemng.controller;

import com.yourname.filemng.entity.Tag;
import com.yourname.filemng.service.TagService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/projects/{projectId}/tags")
@RequiredArgsConstructor
public class TagController {

    private final TagService tagService;

    @PostMapping
    public Map<String, Object> create(@PathVariable Long projectId,
                                      @RequestBody Map<String, String> body) {
        Tag tag = tagService.create(projectId, body.get("name"), body.get("color"));
        return Map.of("id", tag.getId(), "name", tag.getName(), "color", tag.getColor());
    }

    @DeleteMapping("/{tagId}")
    public Map<String, Object> delete(@PathVariable Long projectId,
                                      @PathVariable Long tagId) {
        tagService.delete(tagId);
        return Map.of("success", true);
    }
}
