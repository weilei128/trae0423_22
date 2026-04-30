package com.construction.safety.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("team")
public class Team extends BaseEntity {
    private String teamName;
    private String teamLeader;
    private String leaderPhone;
    private String description;
    private Integer status;
}
