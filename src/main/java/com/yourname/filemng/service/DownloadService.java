package com.yourname.filemng.service;

import com.yourname.filemng.entity.Image;
import com.yourname.filemng.form.DownloadForm;
import com.yourname.filemng.repository.ImageRepository;
import lombok.RequiredArgsConstructor;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Service
@RequiredArgsConstructor
public class DownloadService {

    private final ImageRepository imageRepository;

    @Value("${app.upload-dir}")
    private String uploadDir;

    public byte[] createZip(DownloadForm form) throws IOException {
        List<Image> all = imageRepository.findAllById(form.getImageIds());
        Map<Long, Image> map = all.stream().collect(Collectors.toMap(Image::getId, i -> i));
        List<Image> images = form.getImageIds().stream()
                .map(map::get).filter(Objects::nonNull).collect(Collectors.toList());

        String fmt = form.getFormat();
        double quality = Math.min(100, Math.max(1, form.getJpgQuality())) / 100.0;
        int digits = Math.max(1, form.getDigits());
        String numberPattern = "%0" + digits + "d";

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ZipOutputStream zos = new ZipOutputStream(baos)) {
            for (int i = 0; i < images.size(); i++) {
                Image image = images.get(i);
                String number   = String.format(numberPattern, form.getStartNumber() + i);
                String fileName = form.getPrefix() + number + "." + fmt;

                var sourcePath = Paths.get(uploadDir).toAbsolutePath()
                        .resolve(image.getFilePath()).toFile();

                ByteArrayOutputStream imgOut = new ByteArrayOutputStream();
                var builder = Thumbnails.of(sourcePath).scale(1.0).outputFormat(fmt);
                if (fmt.equals("jpg") || fmt.equals("jpeg")) {
                    builder = builder.outputQuality(quality);
                }
                builder.toOutputStream(imgOut);

                zos.putNextEntry(new ZipEntry(fileName));
                zos.write(imgOut.toByteArray());
                zos.closeEntry();
            }
        }
        return baos.toByteArray();
    }
}
