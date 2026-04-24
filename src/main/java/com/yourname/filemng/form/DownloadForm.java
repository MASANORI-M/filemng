package com.yourname.filemng.form;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class DownloadForm {

    private List<Long> imageIds;
    private String prefix = "";
    private int startNumber = 1;
    private int digits = 3;
    private String format = "jpg";
    private int jpgQuality = 85;
}
