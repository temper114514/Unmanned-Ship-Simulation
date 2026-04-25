package com.ruoyi.system.service.impl;

import java.util.Date;
import java.util.List;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.constant.PatrolConstants;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.system.domain.PatrolDevice;
import com.ruoyi.system.domain.PatrolResult;
import com.ruoyi.system.domain.PatrolRoute;
import com.ruoyi.system.domain.PatrolTask;
import com.ruoyi.system.domain.PatrolTaskLog;
import com.ruoyi.system.mapper.PatrolDeviceMapper;
import com.ruoyi.system.mapper.PatrolResultMapper;
import com.ruoyi.system.mapper.PatrolRouteMapper;
import com.ruoyi.system.mapper.PatrolTaskLogMapper;
import com.ruoyi.system.mapper.PatrolTaskMapper;
import com.ruoyi.system.service.IPatrolTaskService;

/**
 * 巡防任务服务实现
 */
@Service
public class PatrolTaskServiceImpl implements IPatrolTaskService
{
    @Autowired
    private PatrolTaskMapper patrolTaskMapper;

    @Autowired
    private PatrolTaskLogMapper patrolTaskLogMapper;

    @Autowired
    private PatrolDeviceMapper patrolDeviceMapper;

    @Autowired
    private PatrolRouteMapper patrolRouteMapper;

    @Autowired
    private PatrolResultMapper patrolResultMapper;

    @Override
    public PatrolTask selectPatrolTaskById(Long taskId)
    {
        return patrolTaskMapper.selectPatrolTaskById(taskId);
    }

    @Override
    public List<PatrolTask> selectPatrolTaskList(PatrolTask patrolTask)
    {
        return patrolTaskMapper.selectPatrolTaskList(patrolTask);
    }

    @Override
    public List<PatrolTask> selectRecentPatrolTaskList(int limit)
    {
        return patrolTaskMapper.selectRecentPatrolTaskList(limit);
    }

    @Override
    public List<PatrolTaskLog> selectPatrolTaskLogs(Long taskId)
    {
        return patrolTaskLogMapper.selectPatrolTaskLogListByTaskId(taskId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertPatrolTask(PatrolTask patrolTask)
    {
        trimTaskFields(patrolTask);
        PatrolDevice patrolDevice = validateTaskCreate(patrolTask);
        PatrolRoute patrolRoute = patrolRouteMapper.selectPatrolRouteById(patrolTask.getRouteId());
        copyTaskSnapshot(patrolTask, patrolDevice, patrolRoute);
        patrolTask.setTaskNo(generateBusinessNo("TASK"));
        patrolTask.setStatus(PatrolConstants.TASK_STATUS_PENDING);
        patrolTask.setProgress(0);
        patrolTask.setRemainingDuration(patrolRoute.getEstimatedDuration());
        patrolTask.setCreateBy(SecurityUtils.getUsername());
        patrolTask.setCreateTime(DateUtils.getNowDate());
        patrolTask.setUpdateBy(SecurityUtils.getUsername());
        patrolTask.setUpdateTime(DateUtils.getNowDate());
        patrolTask.setDelFlag("0");
        int rows = patrolTaskMapper.insertPatrolTask(patrolTask);
        insertTaskLog(patrolTask.getTaskId(), null, PatrolConstants.TASK_STATUS_PENDING, "创建任务", "任务创建完成");
        return rows;
    }

    @Override
    public int updatePatrolTask(PatrolTask patrolTask)
    {
        PatrolTask dbTask = getRequiredTask(patrolTask.getTaskId());
        if (!PatrolConstants.TASK_STATUS_PENDING.equals(dbTask.getStatus()))
        {
            throw new ServiceException("仅待执行任务允许编辑");
        }
        trimTaskFields(patrolTask);
        validateTaskBaseFields(patrolTask);
        dbTask.setTaskName(patrolTask.getTaskName());
        dbTask.setExecutorName(patrolTask.getExecutorName());
        dbTask.setPlannedStartTime(patrolTask.getPlannedStartTime());
        dbTask.setTaskDescription(patrolTask.getTaskDescription());
        dbTask.setRemark(patrolTask.getRemark());
        dbTask.setUpdateBy(SecurityUtils.getUsername());
        dbTask.setUpdateTime(DateUtils.getNowDate());
        return patrolTaskMapper.updatePatrolTask(dbTask);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int startPatrolTask(Long taskId)
    {
        PatrolTask patrolTask = getRequiredTask(taskId);
        if (!PatrolConstants.TASK_STATUS_PENDING.equals(patrolTask.getStatus()))
        {
            throw new ServiceException("仅待执行任务允许开始");
        }
        PatrolDevice patrolDevice = patrolDeviceMapper.selectPatrolDeviceById(patrolTask.getDeviceId());
        if (patrolDevice == null)
        {
            throw new ServiceException("绑定的设备不存在");
        }
        if (!PatrolConstants.DEVICE_STATUS_NORMAL.equals(patrolDevice.getStatus()))
        {
            throw new ServiceException("仅正常状态设备允许开始任务");
        }
        patrolTask.setStatus(PatrolConstants.TASK_STATUS_RUNNING);
        patrolTask.setActualStartTime(DateUtils.getNowDate());
        patrolTask.setProgress(Math.max(patrolTask.getProgress() == null ? 0 : patrolTask.getProgress(), 10));
        patrolTask.setRemainingDuration(calcRemainingDuration(patrolTask.getEstimatedDuration(), patrolTask.getProgress()));
        patrolTask.setUpdateBy(SecurityUtils.getUsername());
        patrolTask.setUpdateTime(DateUtils.getNowDate());
        patrolDeviceMapper.updateDeviceStatus(patrolTask.getDeviceId(), PatrolConstants.DEVICE_STATUS_TASKING,
                SecurityUtils.getUsername());
        insertTaskLog(taskId, PatrolConstants.TASK_STATUS_PENDING, PatrolConstants.TASK_STATUS_RUNNING, "开始任务", "任务进入执行中");
        return patrolTaskMapper.updatePatrolTask(patrolTask);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updatePatrolProgress(PatrolTask patrolTask)
    {
        PatrolTask dbTask = getRequiredTask(patrolTask.getTaskId());
        if (!PatrolConstants.TASK_STATUS_RUNNING.equals(dbTask.getStatus()))
        {
            throw new ServiceException("仅执行中任务允许更新进度");
        }
        Integer progress = patrolTask.getProgress();
        if (progress == null || progress < 0 || progress > 99)
        {
            throw new ServiceException("任务进度必须在0到99之间");
        }
        dbTask.setProgress(progress);
        dbTask.setRemainingDuration(calcRemainingDuration(dbTask.getEstimatedDuration(), progress));
        dbTask.setUpdateBy(SecurityUtils.getUsername());
        dbTask.setUpdateTime(DateUtils.getNowDate());
        return patrolTaskMapper.updatePatrolTask(dbTask);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int completePatrolTask(Long taskId)
    {
        PatrolTask patrolTask = getRequiredTask(taskId);
        if (!PatrolConstants.TASK_STATUS_RUNNING.equals(patrolTask.getStatus()))
        {
            throw new ServiceException("仅执行中任务允许完成");
        }
        patrolTask.setStatus(PatrolConstants.TASK_STATUS_COMPLETED);
        patrolTask.setProgress(100);
        patrolTask.setRemainingDuration(0);
        patrolTask.setFinishTime(DateUtils.getNowDate());
        patrolTask.setUpdateBy(SecurityUtils.getUsername());
        patrolTask.setUpdateTime(DateUtils.getNowDate());
        patrolDeviceMapper.updateDeviceStatus(patrolTask.getDeviceId(), PatrolConstants.DEVICE_STATUS_NORMAL,
                SecurityUtils.getUsername());
        patrolTaskMapper.updatePatrolTask(patrolTask);
        insertTaskLog(taskId, PatrolConstants.TASK_STATUS_RUNNING, PatrolConstants.TASK_STATUS_COMPLETED, "模拟完成",
                "任务模拟完成并自动生成巡防结果");
        createResultIfNeeded(patrolTask);
        return 1;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int cancelPatrolTask(Long taskId)
    {
        PatrolTask patrolTask = getRequiredTask(taskId);
        if (!PatrolConstants.TASK_STATUS_PENDING.equals(patrolTask.getStatus())
            && !PatrolConstants.TASK_STATUS_RUNNING.equals(patrolTask.getStatus()))
        {
            throw new ServiceException("仅待执行或执行中任务允许取消");
        }
        String oldStatus = patrolTask.getStatus();
        patrolTask.setStatus(PatrolConstants.TASK_STATUS_CANCELLED);
        patrolTask.setFinishTime(DateUtils.getNowDate());
        patrolTask.setUpdateBy(SecurityUtils.getUsername());
        patrolTask.setUpdateTime(DateUtils.getNowDate());
        patrolDeviceMapper.updateDeviceStatus(patrolTask.getDeviceId(), PatrolConstants.DEVICE_STATUS_NORMAL,
                SecurityUtils.getUsername());
        patrolTaskMapper.updatePatrolTask(patrolTask);
        insertTaskLog(taskId, oldStatus, PatrolConstants.TASK_STATUS_CANCELLED, "取消任务", "任务已取消");
        return 1;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deletePatrolTaskByIds(Long[] taskIds)
    {
        for (Long taskId : taskIds)
        {
            PatrolTask patrolTask = getRequiredTask(taskId);
            if (!PatrolConstants.TASK_STATUS_COMPLETED.equals(patrolTask.getStatus())
                && !PatrolConstants.TASK_STATUS_CANCELLED.equals(patrolTask.getStatus()))
            {
                throw new ServiceException("仅已完成或已取消任务允许删除");
            }
        }
        patrolTaskLogMapper.deletePatrolTaskLogByTaskIds(taskIds);
        return patrolTaskMapper.deletePatrolTaskByIds(taskIds);
    }

    private PatrolTask getRequiredTask(Long taskId)
    {
        PatrolTask patrolTask = patrolTaskMapper.selectPatrolTaskById(taskId);
        if (patrolTask == null)
        {
            throw new ServiceException("巡防任务不存在");
        }
        return patrolTask;
    }

    private PatrolDevice validateTaskCreate(PatrolTask patrolTask)
    {
        validateTaskBaseFields(patrolTask);
        if (patrolTask.getDeviceId() == null)
        {
            throw new ServiceException("请选择无人船设备");
        }
        if (patrolTask.getRouteId() == null)
        {
            throw new ServiceException("请选择巡防航线");
        }
        PatrolDevice patrolDevice = patrolDeviceMapper.selectPatrolDeviceById(patrolTask.getDeviceId());
        if (patrolDevice == null)
        {
            throw new ServiceException("绑定设备不存在");
        }
        if (!PatrolConstants.DEVICE_STATUS_NORMAL.equals(patrolDevice.getStatus()))
        {
            throw new ServiceException("设备必须处于正常状态");
        }
        if (patrolTaskMapper.countActiveTaskByDeviceId(patrolTask.getDeviceId()) > 0)
        {
            throw new ServiceException("该设备已绑定未完成任务");
        }
        PatrolRoute patrolRoute = patrolRouteMapper.selectPatrolRouteById(patrolTask.getRouteId());
        if (patrolRoute == null)
        {
            throw new ServiceException("绑定航线不存在");
        }
        if (patrolTaskMapper.countUnfinishedTaskByRouteId(patrolTask.getRouteId()) > 0)
        {
            throw new ServiceException("该航线已绑定未完成任务");
        }
        return patrolDevice;
    }

    private void validateTaskBaseFields(PatrolTask patrolTask)
    {
        if (StringUtils.isBlank(patrolTask.getTaskName()))
        {
            throw new ServiceException("任务名称不能为空");
        }
        if (StringUtils.length(patrolTask.getTaskName()) > 100)
        {
            throw new ServiceException("任务名称长度不能超过100个字符");
        }
        if (StringUtils.length(patrolTask.getExecutorName()) > 64)
        {
            throw new ServiceException("执行人长度不能超过64个字符");
        }
        if (patrolTask.getPlannedStartTime() == null || patrolTask.getPlannedStartTime().before(DateUtils.getNowDate()))
        {
            throw new ServiceException("任务开始时间不能早于当前时间");
        }
        if (StringUtils.length(patrolTask.getTaskDescription()) > 1000)
        {
            throw new ServiceException("任务描述长度不能超过1000个字符");
        }
        if (StringUtils.length(patrolTask.getRemark()) > 500)
        {
            throw new ServiceException("备注信息长度不能超过500个字符");
        }
    }

    private void trimTaskFields(PatrolTask patrolTask)
    {
        patrolTask.setTaskName(StringUtils.trim(patrolTask.getTaskName()));
        patrolTask.setExecutorName(StringUtils.trimToEmpty(patrolTask.getExecutorName()));
        patrolTask.setTaskDescription(StringUtils.trimToEmpty(patrolTask.getTaskDescription()));
        patrolTask.setRemark(StringUtils.trimToEmpty(patrolTask.getRemark()));
    }

    private void copyTaskSnapshot(PatrolTask patrolTask, PatrolDevice patrolDevice, PatrolRoute patrolRoute)
    {
        patrolTask.setDeviceCode(patrolDevice.getDeviceCode());
        patrolTask.setDeviceName(patrolDevice.getDeviceName());
        patrolTask.setDeviceModel(patrolDevice.getDeviceModel());
        patrolTask.setRouteName(patrolRoute.getRouteName());
        patrolTask.setRoutePointsJson(patrolRoute.getRoutePointsJson());
        patrolTask.setEstimatedDuration(patrolRoute.getEstimatedDuration());
        patrolTask.setNavigationHeight(patrolRoute.getNavigationHeight());
    }

    private void createResultIfNeeded(PatrolTask patrolTask)
    {
        if (patrolResultMapper.selectPatrolResultByTaskId(patrolTask.getTaskId()) != null)
        {
            return;
        }
        PatrolResult patrolResult = new PatrolResult();
        patrolResult.setResultNo(generateBusinessNo("RES"));
        patrolResult.setTaskId(patrolTask.getTaskId());
        patrolResult.setTaskName(patrolTask.getTaskName());
        patrolResult.setExecutorName(patrolTask.getExecutorName());
        patrolResult.setDeviceId(patrolTask.getDeviceId());
        patrolResult.setDeviceCode(patrolTask.getDeviceCode());
        patrolResult.setDeviceName(patrolTask.getDeviceName());
        patrolResult.setDeviceModel(patrolTask.getDeviceModel());
        patrolResult.setRouteId(patrolTask.getRouteId());
        patrolResult.setRouteName(patrolTask.getRouteName());
        patrolResult.setRoutePointsJson(patrolTask.getRoutePointsJson());
        patrolResult.setPatrolDuration(patrolTask.getEstimatedDuration());
        patrolResult.setFinishTime(patrolTask.getFinishTime());
        patrolResult.setPatrolSummary(PatrolConstants.DEFAULT_RESULT_SUMMARY);
        patrolResult.setFindings(PatrolConstants.DEFAULT_RESULT_FINDINGS);
        patrolResult.setActionsTaken(PatrolConstants.DEFAULT_RESULT_ACTIONS_TAKEN);
        patrolResult.setAiRecognitionJson(buildEmptyAiRecognitionJson(patrolResult));
        patrolResult.setCreateBy(SecurityUtils.getUsername());
        patrolResult.setCreateTime(DateUtils.getNowDate());
        patrolResult.setUpdateBy(SecurityUtils.getUsername());
        patrolResult.setUpdateTime(DateUtils.getNowDate());
        patrolResult.setDelFlag("0");
        patrolResultMapper.insertPatrolResult(patrolResult);
    }

    private int calcRemainingDuration(Integer duration, Integer progress)
    {
        if (duration == null || duration <= 0)
        {
            return 0;
        }
        int safeProgress = progress == null ? 0 : progress;
        return Math.max(duration - (int) Math.round(duration * (safeProgress / 100.0)), 0);
    }

    private void insertTaskLog(Long taskId, String fromStatus, String toStatus, String actionName, String actionRemark)
    {
        PatrolTaskLog patrolTaskLog = new PatrolTaskLog();
        patrolTaskLog.setTaskId(taskId);
        patrolTaskLog.setFromStatus(fromStatus);
        patrolTaskLog.setToStatus(toStatus);
        patrolTaskLog.setActionName(actionName);
        patrolTaskLog.setActionRemark(actionRemark);
        patrolTaskLog.setOperatorName(SecurityUtils.getUsername());
        patrolTaskLog.setActionTime(DateUtils.getNowDate());
        patrolTaskLogMapper.insertPatrolTaskLog(patrolTaskLog);
    }

    private String generateBusinessNo(String prefix)
    {
        return prefix + DateUtils.dateTimeNow() + String.valueOf(System.currentTimeMillis()).substring(9);
    }

    private String buildEmptyAiRecognitionJson(PatrolResult patrolResult)
    {
        JSONObject scene = new JSONObject();
        scene.put("title", patrolResult.getTaskName());
        scene.put("boxes", new JSONArray());
        scene.put("summary", "待上传巡防图片后进行YOLO识别");
        scene.put("source", "local-yolo");
        scene.put("generatedAt", DateUtils.getTime());
        return scene.toJSONString();
    }
}
