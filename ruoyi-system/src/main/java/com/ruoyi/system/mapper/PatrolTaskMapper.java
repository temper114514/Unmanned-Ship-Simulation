package com.ruoyi.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.PatrolTask;

/**
 * 巡防任务数据层
 */
public interface PatrolTaskMapper
{
    PatrolTask selectPatrolTaskById(Long taskId);

    List<PatrolTask> selectPatrolTaskList(PatrolTask patrolTask);

    List<PatrolTask> selectRecentPatrolTaskList(@Param("limit") int limit);

    int insertPatrolTask(PatrolTask patrolTask);

    int updatePatrolTask(PatrolTask patrolTask);

    int deletePatrolTaskById(Long taskId);

    int deletePatrolTaskByIds(Long[] taskIds);

    int countTaskByDeviceId(Long deviceId);

    int countRunningTaskByDeviceId(Long deviceId);

    int countActiveTaskByDeviceId(Long deviceId);

    int countActiveTaskByRouteId(Long routeId);

    int countUnfinishedTaskByRouteId(Long routeId);

    int countTaskByRouteId(Long routeId);

    int countPatrolTask();

    int countPatrolTaskByStatus(String status);
}
