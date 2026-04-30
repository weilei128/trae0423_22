package com.construction.safety.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.construction.safety.entity.Worker;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface WorkerMapper extends BaseMapper<Worker> {
    
    @Select("SELECT w.*, t.team_name FROM worker w LEFT JOIN team t ON w.team_id = t.id WHERE w.deleted = 0")
    List<Worker> selectWithTeamName();
}
