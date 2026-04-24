package com.yourname.filemng.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public interface StorageService {

    Path getProjectDir(Long projectId);

    Path getImagesDir(Long projectId);

    Path saveZip(Long projectId, MultipartFile file) throws IOException;

    List<Path> extractZip(Long projectId, Path zipPath) throws IOException;

    Path saveThumbnail(Long projectId, MultipartFile file) throws IOException;

    Path generateThumbnail(Long projectId, Path firstImagePath) throws IOException;

    void deleteProjectDirectory(Long projectId) throws IOException;
}
