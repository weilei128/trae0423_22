package com.construction.safety.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("worker")
public class Worker extends BaseEntity {
    private String name;
    private String idCard;
    private String phone;
    private Long teamId;
    private LocalDate entryDate;
    private String workType;
    private String certificateType;
    private String certificateNo;
    private LocalDate certificateExpireDate;
    private Integer certificateStatus;
    private String avatarUrl;
    private Integer status;

    @TableField(exist = false)
    private String teamName;
}
