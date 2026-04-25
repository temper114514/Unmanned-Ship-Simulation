package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.PatrolRoute;

/**
 * 巡防航线数据层
 */
public interface PatrolRouteMapper
{
    PatrolRoute selectPatrolRouteById(Long routeId);

    List<PatrolRoute> selectPatrolRouteList(PatrolRoute patrolRoute);

    List<PatrolRoute> selectRouteOptions();

    int insertPatrolRoute(PatrolRoute patrolRoute);

    int updatePatrolRoute(PatrolRoute patrolRoute);

    int deletePatrolRouteById(Long routeId);

    int deletePatrolRouteByIds(Long[] routeIds);

    long countPatrolRoute();
}
