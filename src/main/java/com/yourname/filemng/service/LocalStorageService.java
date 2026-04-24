package com.yourname.filemng.service;

import net.coobird.thumbnailator.Thumbnails;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

@Service
public class LocalStorageService implements StorageService {

    @Value("${app.upload-dir}")
    private String uploadDir;

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("png", "jpg", "jpeg", "webp");

    @Override
    public Path getProjectDir(Long projectId) {
        return Paths.get(uploadDir).toAbsolutePath().resolve("projects").resolve(projectId.toString());
    }

    @Override
    public Path getImagesDir(Long projectId) {
        return getProjectDir(projectId).resolve("images");
    }

    @Override
    public Path saveZip(Long projectId, MultipartFile file) throws IOException {
        Path projectDir = getProjectDir(projectId);
        Files.createDirectories(projectDir);
        Path zipPath = projectDir.resolve("original.zip");
        file.transferTo(zipPath.toFile());
        return zipPath;
    }

    @Override
    public List<Path> extractZip(Long projectId, Path zipPath) throws IOException {
        Path imagesDir = getImagesDir(projectId);
        Files.createDirectories(imagesDir);

        List<Path> extracted = new ArrayList<>();
        try (ZipFile zip = new ZipFile(zipPath.toFile())) {
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                if (entry.isDirectory()) continue;

                String name = Paths.get(entry.getName()).getFileName().toString();
                if (name.startsWith(".")) continue;
                if (!ALLOWED_EXTENSIONS.contains(extension(name).toLowerCase())) continue;

                Path dest = imagesDir.resolve(name);
                try (InputStream in = zip.getInputStream(entry)) {
                    Files.copy(in, dest, StandardCopyOption.REPLACE_EXISTING);
                }
                extracted.add(dest);
            }
        }
        extracted.sort(Comparator.comparing(p -> p.getFileName().toString()));
        return extracted;
    }

    @Override
    public Path saveThumbnail(Long projectId, MultipartFile file) throws IOException {
        Path projectDir = getProjectDir(projectId);
        Files.createDirectories(projectDir);
        Path thumbPath = projectDir.resolve("thumbnail.jpg");
        Thumbnails.of(file.getInputStream())
                .size(300, 300)
                .outputFormat("jpg")
                .toFile(thumbPath.toFile());
        return thumbPath;
    }

    @Override
    public Path generateThumbnail(Long projectId, Path firstImagePath) throws IOException {
        Path thumbPath = getProjectDir(projectId).resolve("thumbnail.jpg");
        Thumbnails.of(firstImagePath.toFile())
                .size(300, 300)
                .outputFormat("jpg")
                .toFile(thumbPath.toFile());
        return thumbPath;
    }

    @Override
    public void deleteProjectDirectory(Long projectId) throws IOException {
        Path projectDir = getProjectDir(projectId);
        if (Files.exists(projectDir)) {
            Files.walk(projectDir)
                    .sorted(Comparator.reverseOrder())
                    .map(Path::toFile)
                    .forEach(File::delete);
        }
    }

    private String extension(String filename) {
        int i = filename.lastIndexOf('.');
        return i >= 0 ? filename.substring(i + 1) : "";
    }
}
