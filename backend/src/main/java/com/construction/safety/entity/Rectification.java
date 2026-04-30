package com.construction.safety.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("rectification")
public class Rectification extends BaseEntity {
    private Long hazardId;
    private Long rectifierId;
    private LocalDateTime rectifyTime;
    private String rectifyContent;
    private String imageUrls;
    private Long reviewerId;
    private LocalDateTime reviewTime;
    private Integer reviewResult;
    private String reviewRemark;
    private Integer status;

    @TableField(exist = false)
    private String rectifierName;
    @TableField(exist = false)
    private String reviewerName;
    @TableField(exist = false)
    private String hazardDescription;
}
