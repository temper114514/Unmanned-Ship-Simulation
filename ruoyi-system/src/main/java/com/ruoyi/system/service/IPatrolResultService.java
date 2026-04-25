package com.ruoyi.system.service;

import java.util.List;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.system.domain.PatrolResult;

/**
 * 巡防结果服务接口
 */
public interface IPatrolResultService
{
    PatrolResult selectPatrolResultById(Long resultId);

    List<PatrolResult> selectPatrolResultList(PatrolResult patrolResult);

    List<PatrolResult> selectRecentPatrolResultList(int limit);

    int updatePatrolResult(PatrolResult patrolResult);

    int deletePatrolResultByIds(Long[] resultIds);

    PatrolResult recognizePatrolResult(Long resultId, MultipartFile imageFile);
}
