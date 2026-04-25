package com.ruoyi.system.domain;

import java.math.BigDecimal;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 巡防航线对象 patrol_route
 */
public class PatrolRoute extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long routeId;

    @NotBlank(message = "航线名称不能为空")
    @Size(max = 100, message = "航线名称长度不能超过100个字符")
    private String routeName;

    @Min(value = 1, message = "预计巡防时长不能小于1分钟")
    @Max(value = 999, message = "预计巡防时长不能超过999分钟")
    private Integer estimatedDuration;

    @DecimalMin(value = "0.00", message = "航行高度不能小于0")
    @Digits(integer = 4, fraction = 2, message = "航行高度最多4位整数、2位小数")
    private BigDecimal navigationHeight;

    private Integer pointCount;

    private String routePointsJson;

    private String delFlag;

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

    public Integer getEstimatedDuration()
    {
        return estimatedDuration;
    }

    public void setEstimatedDuration(Integer estimatedDuration)
    {
        this.estimatedDuration = estimatedDuration;
    }

    public BigDecimal getNavigationHeight()
    {
        return navigationHeight;
    }

    public void setNavigationHeight(BigDecimal navigationHeight)
    {
        this.navigationHeight = navigationHeight;
    }

    public Integer getPointCount()
    {
        return pointCount;
    }

    public void setPointCount(Integer pointCount)
    {
        this.pointCount = pointCount;
    }

    public String getRoutePointsJson()
    {
        return routePointsJson;
    }

    public void setRoutePointsJson(String routePointsJson)
    {
        this.routePointsJson = routePointsJson;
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
            .append("routeId", getRouteId())
            .append("routeName", getRouteName())
            .append("estimatedDuration", getEstimatedDuration())
            .append("navigationHeight", getNavigationHeight())
            .append("pointCount", getPointCount())
            .append("routePointsJson", getRoutePointsJson())
            .append("remark", getRemark())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("delFlag", getDelFlag())
            .toString();
    }
}
