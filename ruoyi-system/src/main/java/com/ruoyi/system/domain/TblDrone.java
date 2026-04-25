package com.ruoyi.system.domain;

import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 无人机对象 tbl_drone
 * 
 * @author ruoyi
 * @date 2026-04-18
 */
public class TblDrone extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 无人机ID */
    private Long droneId;

    /** 无人机编号 */
    @Excel(name = "无人机编号")
    private String droneCode;

    /** 无人机名称 */
    @Excel(name = "无人机名称")
    private String droneName;

    /** 序列号 */
    @Excel(name = "序列号")
    private String serialNo;

    /** 无人机类型ID */
    @Excel(name = "无人机类型ID")
    private Long typeId;

    /** 所属机场ID */
    @Excel(name = "所属机场ID")
    private Long dockId;

    /** 采购日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "采购日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date purchaseDate;

    /** 电池健康度(%) */
    @Excel(name = "电池健康度(%)")
    private BigDecimal batteryHealth;

    /** 累计飞行时长(h) */
    @Excel(name = "累计飞行时长(h)")
    private BigDecimal flightHours;

    /** 最近维护时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "最近维护时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date lastMaintainTime;

    /** 状态（0正常 1维修 2停用） */
    @Excel(name = "状态", readConverterExp = "0=正常,1=维修,2=停用")
    private String status;

    /** 删除标志（0存在 2删除） */
    private String delFlag;

    public void setDroneId(Long droneId) 
    {
        this.droneId = droneId;
    }

    public Long getDroneId() 
    {
        return droneId;
    }

    public void setDroneCode(String droneCode) 
    {
        this.droneCode = droneCode;
    }

    public String getDroneCode() 
    {
        return droneCode;
    }

    public void setDroneName(String droneName) 
    {
        this.droneName = droneName;
    }

    public String getDroneName() 
    {
        return droneName;
    }

    public void setSerialNo(String serialNo) 
    {
        this.serialNo = serialNo;
    }

    public String getSerialNo() 
    {
        return serialNo;
    }

    public void setTypeId(Long typeId) 
    {
        this.typeId = typeId;
    }

    public Long getTypeId() 
    {
        return typeId;
    }

    public void setDockId(Long dockId) 
    {
        this.dockId = dockId;
    }

    public Long getDockId() 
    {
        return dockId;
    }

    public void setPurchaseDate(Date purchaseDate) 
    {
        this.purchaseDate = purchaseDate;
    }

    public Date getPurchaseDate() 
    {
        return purchaseDate;
    }

    public void setBatteryHealth(BigDecimal batteryHealth) 
    {
        this.batteryHealth = batteryHealth;
    }

    public BigDecimal getBatteryHealth() 
    {
        return batteryHealth;
    }

    public void setFlightHours(BigDecimal flightHours) 
    {
        this.flightHours = flightHours;
    }

    public BigDecimal getFlightHours() 
    {
        return flightHours;
    }

    public void setLastMaintainTime(Date lastMaintainTime) 
    {
        this.lastMaintainTime = lastMaintainTime;
    }

    public Date getLastMaintainTime() 
    {
        return lastMaintainTime;
    }

    public void setStatus(String status) 
    {
        this.status = status;
    }

    public String getStatus() 
    {
        return status;
    }

    public void setDelFlag(String delFlag) 
    {
        this.delFlag = delFlag;
    }

    public String getDelFlag() 
    {
        return delFlag;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("droneId", getDroneId())
            .append("droneCode", getDroneCode())
            .append("droneName", getDroneName())
            .append("serialNo", getSerialNo())
            .append("typeId", getTypeId())
            .append("dockId", getDockId())
            .append("purchaseDate", getPurchaseDate())
            .append("batteryHealth", getBatteryHealth())
            .append("flightHours", getFlightHours())
            .append("lastMaintainTime", getLastMaintainTime())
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
