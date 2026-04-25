package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.PatrolTask;
import com.ruoyi.system.domain.PatrolTaskLog;

/**
 * 巡防任务服务接口
 */
public interface IPatrolTaskService
{
    PatrolTask selectPatrolTaskById(Long taskId);

    List<PatrolTask> selectPatrolTaskList(PatrolTask patrolTask);

    List<PatrolTask> selectRecentPatrolTaskList(int limit);

    List<PatrolTaskLog> selectPatrolTaskLogs(Long taskId);

    int insertPatrolTask(PatrolTask patrolTask);

    int updatePatrolTask(PatrolTask patrolTask);

    int startPatrolTask(Long taskId);

    int updatePatrolProgress(PatrolTask patrolTask);

    int completePatrolTask(Long taskId);

    int cancelPatrolTask(Long taskId);

    int deletePatrolTaskByIds(Long[] taskIds);
}
