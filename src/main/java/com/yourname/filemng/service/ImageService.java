package com.yourname.filemng.service;

import com.yourname.filemng.entity.Image;
import com.yourname.filemng.entity.Tag;
import com.yourname.filemng.repository.ImageRepository;
import com.yourname.filemng.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ImageService {

    private final ImageRepository imageRepository;
    private final TagRepository tagRepository;

    public Image updateRating(Long imageId, Integer rating) {
        Image image = imageRepository.findById(imageId).orElseThrow();
        image.setRating(rating);
        return imageRepository.save(image);
    }

    public Image togglePosted(Long imageId) {
        Image image = imageRepository.findById(imageId).orElseThrow();
        image.setPosted(!image.isPosted());
        return imageRepository.save(image);
    }

    public void addTag(Long imageId, Long tagId) {
        Image image = imageRepository.findById(imageId).orElseThrow();
        Tag tag = tagRepository.findById(tagId).orElseThrow();
        if (!image.getTags().contains(tag)) {
            image.getTags().add(tag);
        }
        imageRepository.save(image);
    }

    public void removeTag(Long imageId, Long tagId) {
        Image image = imageRepository.findById(imageId).orElseThrow();
        image.getTags().removeIf(t -> t.getId().equals(tagId));
        imageRepository.save(image);
    }
}
