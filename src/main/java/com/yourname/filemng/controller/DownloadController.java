package com.yourname.filemng.controller;

import com.yourname.filemng.form.DownloadForm;
import com.yourname.filemng.service.DownloadService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class DownloadController {

    private final DownloadService downloadService;

    @PostMapping("/{projectId}/download")
    public ResponseEntity<byte[]> download(@PathVariable Long projectId,
                                           @RequestBody DownloadForm form) throws IOException {
        byte[] zip = downloadService.createZip(form);

        String zipName = (form.getPrefix() == null || form.getPrefix().isBlank())
                ? "images.zip"
                : form.getPrefix() + ".zip";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + zipName + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(zip);
    }
}
