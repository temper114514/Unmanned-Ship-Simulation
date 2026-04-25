package com.ruoyi.system.service.impl;

import java.math.BigDecimal;
import java.util.List;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.system.domain.PatrolRoute;
import com.ruoyi.system.mapper.PatrolRouteMapper;
import com.ruoyi.system.mapper.PatrolTaskMapper;
import com.ruoyi.system.service.IPatrolRouteService;

/**
 * 巡防航线服务实现
 */
@Service
public class PatrolRouteServiceImpl implements IPatrolRouteService
{
    private static final int DEFAULT_ESTIMATED_DURATION = 30;

    private static final BigDecimal MIN_PERCENT = BigDecimal.ZERO;

    private static final BigDecimal MAX_PERCENT = new BigDecimal("100");

    private static final BigDecimal MIN_LNG = new BigDecimal("-180");

    private static final BigDecimal MAX_LNG = new BigDecimal("180");

    private static final BigDecimal MIN_LAT = new BigDecimal("-90");

    private static final BigDecimal MAX_LAT = new BigDecimal("90");

    private static final BigDecimal MAX_NAVIGATION_HEIGHT = new BigDecimal("9999.99");

    @Autowired
    private PatrolRouteMapper patrolRouteMapper;

    @Autowired
    private PatrolTaskMapper patrolTaskMapper;

    @Override
    public PatrolRoute selectPatrolRouteById(Long routeId)
    {
        return patrolRouteMapper.selectPatrolRouteById(routeId);
    }

    @Override
    public List<PatrolRoute> selectPatrolRouteList(PatrolRoute patrolRoute)
    {
        return patrolRouteMapper.selectPatrolRouteList(patrolRoute);
    }

    @Override
    public List<PatrolRoute> selectRouteOptions()
    {
        return patrolRouteMapper.selectRouteOptions();
    }

    @Override
    public int insertPatrolRoute(PatrolRoute patrolRoute)
    {
        trimRouteFields(patrolRoute);
        validatePatrolRoute(patrolRoute);
        patrolRoute.setPointCount(parsePointCount(patrolRoute.getRoutePointsJson()));
        patrolRoute.setCreateBy(SecurityUtils.getUsername());
        patrolRoute.setCreateTime(DateUtils.getNowDate());
        patrolRoute.setUpdateBy(SecurityUtils.getUsername());
        patrolRoute.setUpdateTime(DateUtils.getNowDate());
        patrolRoute.setDelFlag("0");
        return patrolRouteMapper.insertPatrolRoute(patrolRoute);
    }

    @Override
    public int updatePatrolRoute(PatrolRoute patrolRoute)
    {
        if (patrolRouteMapper.selectPatrolRouteById(patrolRoute.getRouteId()) == null)
        {
            throw new ServiceException("航线不存在");
        }
        trimRouteFields(patrolRoute);
        validatePatrolRoute(patrolRoute);
        patrolRoute.setPointCount(parsePointCount(patrolRoute.getRoutePointsJson()));
        patrolRoute.setUpdateBy(SecurityUtils.getUsername());
        patrolRoute.setUpdateTime(DateUtils.getNowDate());
        return patrolRouteMapper.updatePatrolRoute(patrolRoute);
    }

    @Override
    public int deletePatrolRouteByIds(Long[] routeIds)
    {
        for (Long routeId : routeIds)
        {
            if (patrolTaskMapper.countTaskByRouteId(routeId) > 0)
            {
                throw new ServiceException("航线已绑定巡防任务，无法删除");
            }
        }
        return patrolRouteMapper.deletePatrolRouteByIds(routeIds);
    }

    private void validatePatrolRoute(PatrolRoute patrolRoute)
    {
        if (StringUtils.isBlank(patrolRoute.getRouteName()))
        {
            throw new ServiceException("航线名称不能为空");
        }
        if (StringUtils.length(patrolRoute.getRouteName()) > 100)
        {
            throw new ServiceException("航线名称长度不能超过100个字符");
        }
        if (patrolRoute.getEstimatedDuration() == null)
        {
            patrolRoute.setEstimatedDuration(DEFAULT_ESTIMATED_DURATION);
        }
        if (patrolRoute.getEstimatedDuration() < 1 || patrolRoute.getEstimatedDuration() > 999)
        {
            throw new ServiceException("预计巡防时长需在1到999分钟之间");
        }
        if (patrolRoute.getNavigationHeight() != null
            && (patrolRoute.getNavigationHeight().signum() < 0
                || patrolRoute.getNavigationHeight().compareTo(MAX_NAVIGATION_HEIGHT) > 0))
        {
            throw new ServiceException("航行高度需在0到9999.99之间");
        }
        if (StringUtils.length(patrolRoute.getRemark()) > 500)
        {
            throw new ServiceException("备注信息长度不能超过500个字符");
        }
        if (parsePointCount(patrolRoute.getRoutePointsJson()) < 2)
        {
            throw new ServiceException("请至少绘制两个航线点位");
        }
    }

    private int parsePointCount(String routePointsJson)
    {
        if (StringUtils.isBlank(routePointsJson))
        {
            return 0;
        }
        try
        {
            JSONArray array = JSON.parseArray(routePointsJson);
            if (array == null)
            {
                return 0;
            }
            for (int i = 0; i < array.size(); i++)
            {
                validateRoutePoint(array.getJSONObject(i), i);
            }
            return array.size();
        }
        catch (ServiceException e)
        {
            throw e;
        }
        catch (Exception e)
        {
            throw new ServiceException("航线点位数据格式不正确");
        }
    }

    private void validateRoutePoint(JSONObject point, int index)
    {
        if (point == null)
        {
            throw new ServiceException("第" + (index + 1) + "个航线点位数据格式不正确");
        }
        BigDecimal lng = getPointDecimal(point, "lng");
        BigDecimal lat = getPointDecimal(point, "lat");
        BigDecimal x = getPointDecimal(point, "x");
        BigDecimal y = getPointDecimal(point, "y");
        boolean geoPoint = lng != null && lat != null;
        boolean simPoint = x != null && y != null;
        if (!geoPoint && !simPoint)
        {
            throw new ServiceException("第" + (index + 1) + "个航线点位缺少坐标");
        }
        if (geoPoint)
        {
            validateRange(lng, MIN_LNG, MAX_LNG, "第" + (index + 1) + "个航线点位经度超出范围");
            validateRange(lat, MIN_LAT, MAX_LAT, "第" + (index + 1) + "个航线点位纬度超出范围");
            return;
        }
        validateRange(x, MIN_PERCENT, MAX_PERCENT, "第" + (index + 1) + "个航线点位X坐标超出范围");
        validateRange(y, MIN_PERCENT, MAX_PERCENT, "第" + (index + 1) + "个航线点位Y坐标超出范围");
    }

    private BigDecimal getPointDecimal(JSONObject point, String field)
    {
        Object value = point.get(field);
        if (value == null || StringUtils.isBlank(String.valueOf(value)))
        {
            return null;
        }
        try
        {
            return new BigDecimal(String.valueOf(value));
        }
        catch (NumberFormatException e)
        {
            throw new ServiceException("航线点位坐标必须为数字");
        }
    }

    private void validateRange(BigDecimal value, BigDecimal min, BigDecimal max, String message)
    {
        if (value.compareTo(min) < 0 || value.compareTo(max) > 0)
        {
            throw new ServiceException(message);
        }
    }

    private void trimRouteFields(PatrolRoute patrolRoute)
    {
        patrolRoute.setRouteName(StringUtils.trim(patrolRoute.getRouteName()));
        patrolRoute.setRemark(StringUtils.trimToNull(patrolRoute.getRemark()));
    }
}
