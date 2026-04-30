package com.construction.safety.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("inspection_record")
public class InspectionRecord extends BaseEntity {
    private Long taskId;
    private Long pointId;
    private Long inspectorId;
    private LocalDateTime checkTime;
    private Integer result;
    private String remark;
    private String imageUrls;

    @TableField(exist = false)
    private String pointName;
    @TableField(exist = false)
    private String inspectorName;
    @TableField(exist = false)
    private String taskName;
}
