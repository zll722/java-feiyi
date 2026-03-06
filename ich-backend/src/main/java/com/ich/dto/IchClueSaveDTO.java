package com.ich.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@Data
public class IchClueSaveDTO {
    private String name;
    private Long categoryId;
    private String regionCode;
    private String description;
    private String contactInfo;
    private List<String> images; // From frontend
}
