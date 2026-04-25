package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.PatrolRoute;

/**
 * 巡防航线服务接口
 */
public interface IPatrolRouteService
{
    PatrolRoute selectPatrolRouteById(Long routeId);

    List<PatrolRoute> selectPatrolRouteList(PatrolRoute patrolRoute);

    List<PatrolRoute> selectRouteOptions();

    int insertPatrolRoute(PatrolRoute patrolRoute);

    int updatePatrolRoute(PatrolRoute patrolRoute);

    int deletePatrolRouteByIds(Long[] routeIds);
}
