package com.construction.safety.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("inspection_task")
public class InspectionTask extends BaseEntity {
    private String taskName;
    private String taskCode;
    private Long pointId;
    private Long inspectorId;
    private Long workerId;
    private LocalDate planDate;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer status;
    private String remark;

    @TableField(exist = false)
    private String pointName;
    @TableField(exist = false)
    private String inspectorName;
    @TableField(exist = false)
    private String workerName;
}
