package com.ruoyi.system.domain;

import java.math.BigDecimal;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 无人船设备对象 patrol_device
 */
public class PatrolDevice extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long deviceId;

    @NotBlank(message = "设备编号不能为空")
    @Size(max = 64, message = "设备编号长度不能超过64个字符")
    private String deviceCode;

    @NotBlank(message = "设备名称不能为空")
    @Size(max = 100, message = "设备名称长度不能超过100个字符")
    private String deviceName;

    @Size(max = 100, message = "设备型号长度不能超过100个字符")
    private String deviceModel;

    @DecimalMin(value = "0.00", message = "续航时长不能小于0")
    @Digits(integer = 4, fraction = 2, message = "续航时长最多4位整数、2位小数")
    private BigDecimal enduranceHours;

    @Size(max = 255, message = "摄像头参数长度不能超过255个字符")
    private String cameraParams;

    @Size(max = 64, message = "归属人长度不能超过64个字符")
    private String ownerName;

    private String status;

    private String delFlag;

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

    public BigDecimal getEnduranceHours()
    {
        return enduranceHours;
    }

    public void setEnduranceHours(BigDecimal enduranceHours)
    {
        this.enduranceHours = enduranceHours;
    }

    public String getCameraParams()
    {
        return cameraParams;
    }

    public void setCameraParams(String cameraParams)
    {
        this.cameraParams = cameraParams;
    }

    public String getOwnerName()
    {
        return ownerName;
    }

    public void setOwnerName(String ownerName)
    {
        this.ownerName = ownerName;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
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
            .append("deviceId", getDeviceId())
            .append("deviceCode", getDeviceCode())
            .append("deviceName", getDeviceName())
            .append("deviceModel", getDeviceModel())
            .append("enduranceHours", getEnduranceHours())
            .append("cameraParams", getCameraParams())
            .append("ownerName", getOwnerName())
            .append("status", getStatus())
            .append("remark", getRemark())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("delFlag", getDelFlag())
            .toString();
    }
}
