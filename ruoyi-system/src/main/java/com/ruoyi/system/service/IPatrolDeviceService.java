package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.PatrolDevice;

/**
 * 无人船设备服务接口
 */
public interface IPatrolDeviceService
{
    PatrolDevice selectPatrolDeviceById(Long deviceId);

    List<PatrolDevice> selectPatrolDeviceList(PatrolDevice patrolDevice);

    List<PatrolDevice> selectAvailableDeviceList();

    int insertPatrolDevice(PatrolDevice patrolDevice);

    int updatePatrolDevice(PatrolDevice patrolDevice);

    int changeDeviceStatus(Long deviceId, String status);

    int deletePatrolDeviceByIds(Long[] deviceIds);
}
