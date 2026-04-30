package com.construction.safety.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("inspection_point")
public class InspectionPoint extends BaseEntity {
    private String pointName;
    private String pointCode;
    private String location;
    private String description;
    private Integer status;
}
