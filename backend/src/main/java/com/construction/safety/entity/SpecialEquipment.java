package com.construction.safety.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("special_equipment")
public class SpecialEquipment extends BaseEntity {
    private String equipmentName;
    private String equipmentType;
    private String equipmentNo;
    private String model;
    private String manufacturer;
    private LocalDate manufactureDate;
    private LocalDate installDate;
    private String inspectionCertNo;
    private LocalDate inspectionValidDate;
    private Integer certStatus;
    private String responsiblePerson;
    private String responsiblePhone;
    private String location;
    private Integer status;
    private String remark;
}
