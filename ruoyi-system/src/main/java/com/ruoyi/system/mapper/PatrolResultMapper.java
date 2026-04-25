package com.ruoyi.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.PatrolResult;

/**
 * 巡防结果数据层
 */
public interface PatrolResultMapper
{
    PatrolResult selectPatrolResultById(Long resultId);

    PatrolResult selectPatrolResultByTaskId(Long taskId);

    List<PatrolResult> selectPatrolResultList(PatrolResult patrolResult);

    List<PatrolResult> selectRecentPatrolResultList(@Param("limit") int limit);

    int insertPatrolResult(PatrolResult patrolResult);

    int updatePatrolResult(PatrolResult patrolResult);

    int deletePatrolResultById(Long resultId);

    int deletePatrolResultByIds(Long[] resultIds);

    long countPatrolResult();
}
