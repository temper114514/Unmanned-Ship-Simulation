package com.ruoyi.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.PatrolDevice;

/**
 * 无人船设备数据层
 */
public interface PatrolDeviceMapper
{
    PatrolDevice selectPatrolDeviceById(Long deviceId);

    List<PatrolDevice> selectPatrolDeviceList(PatrolDevice patrolDevice);

    List<PatrolDevice> selectAvailableDeviceList();

    PatrolDevice checkDeviceCodeUnique(String deviceCode);

    int insertPatrolDevice(PatrolDevice patrolDevice);

    int updatePatrolDevice(PatrolDevice patrolDevice);

    int updateDeviceStatus(@Param("deviceId") Long deviceId, @Param("status") String status, @Param("updateBy") String updateBy);

    int deletePatrolDeviceById(Long deviceId);

    int deletePatrolDeviceByIds(Long[] deviceIds);

    long countPatrolDevice();

    int countPatrolDeviceByStatus(String status);
}
