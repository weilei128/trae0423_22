package com.construction.safety.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("training_worker")
public class TrainingWorker extends BaseEntity {
    private Long trainingId;
    private Long workerId;
    private Integer attendance;
    private Integer score;
    private Integer passed;
    private String certificateUrl;

    @TableField(exist = false)
    private String workerName;
    @TableField(exist = false)
    private String trainingName;
    @TableField(exist = false)
    private String workType;
    @TableField(exist = false)
    private String teamName;
}
