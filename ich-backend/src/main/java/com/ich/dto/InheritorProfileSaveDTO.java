package com.ich.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 传承人档案新增/修改 DTO
 */
@Data
public class InheritorProfileSaveDTO {

    /** 修改时传入，新增时留空 */
    private Long id;

    private String    realName;
    private Integer   gender;
    private LocalDate birthDate;
    private String    regionCode;
    private String    address;

    /** 传承人级别：NATIONAL/PROVINCIAL/MUNICIPAL/COUNTY */
    private String level;

    private String specialty;
    private String bio;
    private String honor;
    private String certUrl;
}
