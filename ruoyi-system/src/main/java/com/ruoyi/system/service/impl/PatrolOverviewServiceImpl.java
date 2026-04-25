package com.ruoyi.system.service.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.constant.PatrolConstants;
import com.ruoyi.system.domain.PatrolDevice;
import com.ruoyi.system.mapper.PatrolDeviceMapper;
import com.ruoyi.system.mapper.PatrolResultMapper;
import com.ruoyi.system.mapper.PatrolRouteMapper;
import com.ruoyi.system.mapper.PatrolTaskMapper;
import com.ruoyi.system.service.IPatrolOverviewService;

/**
 * 首页总览服务实现
 */
@Service
public class PatrolOverviewServiceImpl implements IPatrolOverviewService
{
    @Autowired
    private PatrolDeviceMapper patrolDeviceMapper;

    @Autowired
    private PatrolRouteMapper patrolRouteMapper;

    @Autowired
    private PatrolTaskMapper patrolTaskMapper;

    @Autowired
    private PatrolResultMapper patrolResultMapper;

    @Override
    public Map<String, Object> getOverviewData()
    {
        Map<String, Object> result = new HashMap<>();
        result.put("deviceCount", patrolDeviceMapper.countPatrolDevice());
        result.put("routeCount", patrolRouteMapper.countPatrolRoute());
        result.put("taskCount", patrolTaskMapper.countPatrolTask());
        result.put("resultCount", patrolResultMapper.countPatrolResult());

        Map<String, Object> taskStatus = new HashMap<>();
        taskStatus.put("pending", patrolTaskMapper.countPatrolTaskByStatus(PatrolConstants.TASK_STATUS_PENDING));
        taskStatus.put("running", patrolTaskMapper.countPatrolTaskByStatus(PatrolConstants.TASK_STATUS_RUNNING));
        taskStatus.put("completed", patrolTaskMapper.countPatrolTaskByStatus(PatrolConstants.TASK_STATUS_COMPLETED));
        taskStatus.put("cancelled", patrolTaskMapper.countPatrolTaskByStatus(PatrolConstants.TASK_STATUS_CANCELLED));
        result.put("taskStatus", taskStatus);

        Map<String, Object> deviceStatus = new HashMap<>();
        deviceStatus.put("normal", patrolDeviceMapper.countPatrolDeviceByStatus(PatrolConstants.DEVICE_STATUS_NORMAL));
        deviceStatus.put("repair", patrolDeviceMapper.countPatrolDeviceByStatus(PatrolConstants.DEVICE_STATUS_REPAIR));
        deviceStatus.put("offline", patrolDeviceMapper.countPatrolDeviceByStatus(PatrolConstants.DEVICE_STATUS_OFFLINE));
        deviceStatus.put("tasking", patrolDeviceMapper.countPatrolDeviceByStatus(PatrolConstants.DEVICE_STATUS_TASKING));
        deviceStatus.put("scrapped", patrolDeviceMapper.countPatrolDeviceByStatus(PatrolConstants.DEVICE_STATUS_SCRAPPED));
        result.put("deviceStatus", deviceStatus);

        result.put("recentTasks", patrolTaskMapper.selectRecentPatrolTaskList(6));
        result.put("recentResults", patrolResultMapper.selectRecentPatrolResultList(6));

        List<PatrolDevice> availableDevices = patrolDeviceMapper.selectAvailableDeviceList();
        result.put("availableDeviceCount", availableDevices.size());
        return result;
    }
}
