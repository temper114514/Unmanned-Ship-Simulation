package com.ruoyi.system.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 无人机场对象 tbl_dock
 * 
 * @author ruoyi
 * @date 2026-04-18
 */
public class TblDock extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 机场ID */
    private Long dockId;

    /** 机场编号 */
    @Excel(name = "机场编号")
    private String dockCode;

    /** 机场名称 */
    @Excel(name = "机场名称")
    private String dockName;

    /** 机场位置 */
    @Excel(name = "机场位置")
    private String location;

    /** 负责人 */
    @Excel(name = "负责人")
    private String managerName;

    /** 联系电话 */
    @Excel(name = "联系电话")
    private String managerPhone;

    /** 停放容量 */
    @Excel(name = "停放容量")
    private Long capacity;

    /** 状态（0正常 1停用） */
    @Excel(name = "状态", readConverterExp = "0=正常,1=停用")
    private String status;

    /** 删除标志（0存在 2删除） */
    private String delFlag;

    public void setDockId(Long dockId) 
    {
        this.dockId = dockId;
    }

    public Long getDockId() 
    {
        return dockId;
    }

    public void setDockCode(String dockCode) 
    {
        this.dockCode = dockCode;
    }

    public String getDockCode() 
    {
        return dockCode;
    }

    public void setDockName(String dockName) 
    {
        this.dockName = dockName;
    }

    public String getDockName() 
    {
        return dockName;
    }

    public void setLocation(String location) 
    {
        this.location = location;
    }

    public String getLocation() 
    {
        return location;
    }

    public void setManagerName(String managerName) 
    {
        this.managerName = managerName;
    }

    public String getManagerName() 
    {
        return managerName;
    }

    public void setManagerPhone(String managerPhone) 
    {
        this.managerPhone = managerPhone;
    }

    public String getManagerPhone() 
    {
        return managerPhone;
    }

    public void setCapacity(Long capacity) 
    {
        this.capacity = capacity;
    }

    public Long getCapacity() 
    {
        return capacity;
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
            .append("dockId", getDockId())
            .append("dockCode", getDockCode())
            .append("dockName", getDockName())
            .append("location", getLocation())
            .append("managerName", getManagerName())
            .append("managerPhone", getManagerPhone())
            .append("capacity", getCapacity())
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
