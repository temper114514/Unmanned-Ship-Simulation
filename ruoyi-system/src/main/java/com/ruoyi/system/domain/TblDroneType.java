package com.ruoyi.system.domain;

import java.math.BigDecimal;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 无人机类型对象 tbl_drone_type
 * 
 * @author ruoyi
 * @date 2026-04-18
 */
public class TblDroneType extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 类型ID */
    private Long typeId;

    /** 类型编号 */
    @Excel(name = "类型编号")
    private String typeCode;

    /** 类型名称 */
    @Excel(name = "类型名称")
    private String typeName;

    /** 制造商 */
    @Excel(name = "制造商")
    private String manufacturer;

    /** 最大载重(kg) */
    @Excel(name = "最大载重(kg)")
    private BigDecimal maxLoad;

    /** 最大速度(km/h) */
    @Excel(name = "最大速度(km/h)")
    private BigDecimal maxSpeed;

    /** 最大续航(min) */
    @Excel(name = "最大续航(min)")
    private Long maxEndurance;

    /** 状态（0正常 1停用） */
    @Excel(name = "状态", readConverterExp = "0=正常,1=停用")
    private String status;

    /** 删除标志（0存在 2删除） */
    private String delFlag;

    public void setTypeId(Long typeId) 
    {
        this.typeId = typeId;
    }

    public Long getTypeId() 
    {
        return typeId;
    }

    public void setTypeCode(String typeCode) 
    {
        this.typeCode = typeCode;
    }

    public String getTypeCode() 
    {
        return typeCode;
    }

    public void setTypeName(String typeName) 
    {
        this.typeName = typeName;
    }

    public String getTypeName() 
    {
        return typeName;
    }

    public void setManufacturer(String manufacturer) 
    {
        this.manufacturer = manufacturer;
    }

    public String getManufacturer() 
    {
        return manufacturer;
    }

    public void setMaxLoad(BigDecimal maxLoad) 
    {
        this.maxLoad = maxLoad;
    }

    public BigDecimal getMaxLoad() 
    {
        return maxLoad;
    }

    public void setMaxSpeed(BigDecimal maxSpeed) 
    {
        this.maxSpeed = maxSpeed;
    }

    public BigDecimal getMaxSpeed() 
    {
        return maxSpeed;
    }

    public void setMaxEndurance(Long maxEndurance) 
    {
        this.maxEndurance = maxEndurance;
    }

    public Long getMaxEndurance() 
    {
        return maxEndurance;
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
            .append("typeId", getTypeId())
            .append("typeCode", getTypeCode())
            .append("typeName", getTypeName())
            .append("manufacturer", getManufacturer())
            .append("maxLoad", getMaxLoad())
            .append("maxSpeed", getMaxSpeed())
            .append("maxEndurance", getMaxEndurance())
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
