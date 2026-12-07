package com.example.backendexample.task.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.backendexample.task.infrastructure.persistence.entity.TaskRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface TaskMapper extends BaseMapper<TaskRow> {
    /** 保存已通过领域校验的任务，主键由领域模型生成，返回受影响的行数。 */
    int insertTask(@Param("task") TaskRow task);

    /** 按任务主键查询，查不到时返回 null，由仓储转换成 Optional.empty()。 */
    TaskRow selectTaskById(@Param("id") String id);
}
