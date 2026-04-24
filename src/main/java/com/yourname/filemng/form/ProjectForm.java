package com.yourname.filemng.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

@Getter
@Setter
public class ProjectForm {

    @NotBlank(message = "テーマ名を入力してください")
    @Size(max = 100, message = "テーマ名は100文字以内で入力してください")
    private String themeName;

    @NotNull(message = "生成日を入力してください")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate generatedDate;

    private String memo;

    private MultipartFile thumbnail;

    private MultipartFile zipFile;
}
