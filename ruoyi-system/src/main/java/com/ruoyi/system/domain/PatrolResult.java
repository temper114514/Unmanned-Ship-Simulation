package com.ruoyi.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 巡防结果对象 patrol_result
 */
public class PatrolResult extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long resultId;

    @Excel(name = "结果编号")
    private String resultNo;

    private Long taskId;

    @Excel(name = "任务名称")
    private String taskName;

    private String executorName;

    private Long deviceId;

    private String deviceCode;

    @Excel(name = "无人船设备")
    private String deviceName;

    private String deviceModel;

    private Long routeId;

    @Excel(name = "航线名称")
    private String routeName;

    private String routePointsJson;

    @Excel(name = "巡防时长(分钟)")
    private Integer patrolDuration;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "完成时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date finishTime;

    @Excel(name = "执行人")
    private String executorDisplayName;

    @Excel(name = "巡防概述")
    private String patrolSummary;

    @Excel(name = "发现情况")
    private String findings;

    private String actionsTaken;

    private String aiRecognitionJson;

    private String delFlag;

    public Long getResultId()
    {
        return resultId;
    }

    public void setResultId(Long resultId)
    {
        this.resultId = resultId;
    }

    public String getResultNo()
    {
        return resultNo;
    }

    public void setResultNo(String resultNo)
    {
        this.resultNo = resultNo;
    }

    public Long getTaskId()
    {
        return taskId;
    }

    public void setTaskId(Long taskId)
    {
        this.taskId = taskId;
    }

    public String getTaskName()
    {
        return taskName;
    }

    public void setTaskName(String taskName)
    {
        this.taskName = taskName;
    }

    public String getExecutorName()
    {
        return executorName;
    }

    public void setExecutorName(String executorName)
    {
        this.executorName = executorName;
        this.executorDisplayName = executorName;
    }

    public Long getDeviceId()
    {
        return deviceId;
    }

    public void setDeviceId(Long deviceId)
    {
        this.deviceId = deviceId;
    }

    public String getDeviceCode()
    {
        return deviceCode;
    }

    public void setDeviceCode(String deviceCode)
    {
        this.deviceCode = deviceCode;
    }

    public String getDeviceName()
    {
        return deviceName;
    }

    public void setDeviceName(String deviceName)
    {
        this.deviceName = deviceName;
    }

    public String getDeviceModel()
    {
        return deviceModel;
    }

    public void setDeviceModel(String deviceModel)
    {
        this.deviceModel = deviceModel;
    }

    public Long getRouteId()
    {
        return routeId;
    }

    public void setRouteId(Long routeId)
    {
        this.routeId = routeId;
    }

    public String getRouteName()
    {
        return routeName;
    }

    public void setRouteName(String routeName)
    {
        this.routeName = routeName;
    }

    public String getRoutePointsJson()
    {
        return routePointsJson;
    }

    public void setRoutePointsJson(String routePointsJson)
    {
        this.routePointsJson = routePointsJson;
    }

    public Integer getPatrolDuration()
    {
        return patrolDuration;
    }

    public void setPatrolDuration(Integer patrolDuration)
    {
        this.patrolDuration = patrolDuration;
    }

    public Date getFinishTime()
    {
        return finishTime;
    }

    public void setFinishTime(Date finishTime)
    {
        this.finishTime = finishTime;
    }

    public String getExecutorDisplayName()
    {
        if (executorDisplayName == null || executorDisplayName.length() == 0)
        {
            return executorName;
        }
        return executorDisplayName;
    }

    public void setExecutorDisplayName(String executorDisplayName)
    {
        this.executorDisplayName = executorDisplayName;
    }

    public String getPatrolSummary()
    {
        return patrolSummary;
    }

    public void setPatrolSummary(String patrolSummary)
    {
        this.patrolSummary = patrolSummary;
    }

    public String getFindings()
    {
        return findings;
    }

    public void setFindings(String findings)
    {
        this.findings = findings;
    }

    public String getActionsTaken()
    {
        return actionsTaken;
    }

    public void setActionsTaken(String actionsTaken)
    {
        this.actionsTaken = actionsTaken;
    }

    public String getAiRecognitionJson()
    {
        return aiRecognitionJson;
    }

    public void setAiRecognitionJson(String aiRecognitionJson)
    {
        this.aiRecognitionJson = aiRecognitionJson;
    }

    public String getDelFlag()
    {
        return delFlag;
    }

    public void setDelFlag(String delFlag)
    {
        this.delFlag = delFlag;
    }

    @Override
    public String toString()
    {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("resultId", getResultId())
            .append("resultNo", getResultNo())
            .append("taskId", getTaskId())
            .append("taskName", getTaskName())
            .append("executorName", getExecutorName())
            .append("deviceId", getDeviceId())
            .append("deviceCode", getDeviceCode())
            .append("deviceName", getDeviceName())
            .append("deviceModel", getDeviceModel())
            .append("routeId", getRouteId())
            .append("routeName", getRouteName())
            .append("patrolDuration", getPatrolDuration())
            .append("finishTime", getFinishTime())
            .append("patrolSummary", getPatrolSummary())
            .append("findings", getFindings())
            .append("actionsTaken", getActionsTaken())
            .append("aiRecognitionJson", getAiRecognitionJson())
            .append("remark", getRemark())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("delFlag", getDelFlag())
            .toString();
    }
}
