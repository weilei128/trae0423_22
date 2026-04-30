package com.construction.safety.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("check_item")
public class CheckItem extends BaseEntity {
    private Long pointId;
    private String itemName;
    private String itemContent;
    private String standard;
    private Integer sortOrder;
    private Integer status;

    @TableField(exist = false)
    private String pointName;
}
