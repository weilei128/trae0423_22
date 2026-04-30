package com.construction.safety.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("training")
public class Training extends BaseEntity {
    private String trainingName;
    private String trainingType;
    private LocalDate startDate;
    private LocalDate endDate;
    private String location;
    private String trainer;
    private String content;
    private Integer duration;
    private Integer status;
}
