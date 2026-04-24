package com.yourname.filemng.controller;

import com.yourname.filemng.entity.Image;
import com.yourname.filemng.service.ImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/images")
@RequiredArgsConstructor
public class ImageController {

    private final ImageService imageService;

    @PostMapping("/{id}/rating")
    public Map<String, Object> updateRating(@PathVariable Long id,
                                            @RequestBody Map<String, Object> body) {
        Object raw = body.get("rating");
        Integer rating = raw != null ? ((Number) raw).intValue() : null;
        imageService.updateRating(id, rating);
        return Map.of("success", true);
    }

    @PostMapping("/{id}/posted")
    public Map<String, Object> togglePosted(@PathVariable Long id) {
        Image image = imageService.togglePosted(id);
        return Map.of("success", true, "posted", image.isPosted());
    }

    @PostMapping("/{id}/tags/{tagId}")
    public Map<String, Object> addTag(@PathVariable Long id, @PathVariable Long tagId) {
        imageService.addTag(id, tagId);
        return Map.of("success", true);
    }

    @DeleteMapping("/{id}/tags/{tagId}")
    public Map<String, Object> removeTag(@PathVariable Long id, @PathVariable Long tagId) {
        imageService.removeTag(id, tagId);
        return Map.of("success", true);
    }
}
