package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.PatrolTaskLog;

/**
 * 任务日志数据层
 */
public interface PatrolTaskLogMapper
{
    List<PatrolTaskLog> selectPatrolTaskLogListByTaskId(Long taskId);

    int insertPatrolTaskLog(PatrolTaskLog patrolTaskLog);

    int deletePatrolTaskLogByTaskId(Long taskId);

    int deletePatrolTaskLogByTaskIds(Long[] taskIds);
}
