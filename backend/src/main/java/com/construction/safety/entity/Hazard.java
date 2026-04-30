package com.construction.safety.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("hazard")
public class Hazard extends BaseEntity {
    private String hazardNo;
    private Long inspectionRecordId;
    private Long taskId;
    private Long pointId;
    private Long reporterId;
    private Integer hazardLevel;
    private String hazardType;
    private String description;
    private String imageUrls;
    private String location;
    private Integer status;
    private Long rectifyOwnerId;
    private LocalDate rectifyDeadline;
    private LocalDateTime findTime;
    private LocalDateTime closeTime;

    @TableField(exist = false)
    private String reporterName;
    @TableField(exist = false)
    private String rectifyOwnerName;
    @TableField(exist = false)
    private String pointName;
    @TableField(exist = false)
    private String hazardLevelName;
}
