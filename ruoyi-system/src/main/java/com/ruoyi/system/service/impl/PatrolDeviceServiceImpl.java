package com.ruoyi.system.service.impl;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.constant.PatrolConstants;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.system.domain.PatrolDevice;
import com.ruoyi.system.mapper.PatrolDeviceMapper;
import com.ruoyi.system.mapper.PatrolTaskMapper;
import com.ruoyi.system.service.IPatrolDeviceService;

/**
 * 无人船设备服务实现
 */
@Service
public class PatrolDeviceServiceImpl implements IPatrolDeviceService
{
    private static final Set<String> DEVICE_STATUSES = new HashSet<>(Arrays.asList(
        PatrolConstants.DEVICE_STATUS_NORMAL,
        PatrolConstants.DEVICE_STATUS_REPAIR,
        PatrolConstants.DEVICE_STATUS_OFFLINE,
        PatrolConstants.DEVICE_STATUS_TASKING,
        PatrolConstants.DEVICE_STATUS_SCRAPPED
    ));

    private static final Set<String> MANUAL_DEVICE_STATUSES = new HashSet<>(Arrays.asList(
        PatrolConstants.DEVICE_STATUS_NORMAL,
        PatrolConstants.DEVICE_STATUS_REPAIR,
        PatrolConstants.DEVICE_STATUS_OFFLINE,
        PatrolConstants.DEVICE_STATUS_TASKING
    ));

    @Autowired
    private PatrolDeviceMapper patrolDeviceMapper;

    @Autowired
    private PatrolTaskMapper patrolTaskMapper;

    @Override
    public PatrolDevice selectPatrolDeviceById(Long deviceId)
    {
        return patrolDeviceMapper.selectPatrolDeviceById(deviceId);
    }

    @Override
    public List<PatrolDevice> selectPatrolDeviceList(PatrolDevice patrolDevice)
    {
        return patrolDeviceMapper.selectPatrolDeviceList(patrolDevice);
    }

    @Override
    public List<PatrolDevice> selectAvailableDeviceList()
    {
        return patrolDeviceMapper.selectAvailableDeviceList();
    }

    @Override
    public int insertPatrolDevice(PatrolDevice patrolDevice)
    {
        patrolDevice.setStatus(StringUtils.defaultIfBlank(patrolDevice.getStatus(), PatrolConstants.DEVICE_STATUS_NORMAL));
        trimDeviceFields(patrolDevice);
        validatePatrolDevice(patrolDevice, false);
        patrolDevice.setStatus(StringUtils.defaultIfBlank(patrolDevice.getStatus(), PatrolConstants.DEVICE_STATUS_NORMAL));
        patrolDevice.setCreateBy(SecurityUtils.getUsername());
        patrolDevice.setCreateTime(DateUtils.getNowDate());
        patrolDevice.setUpdateBy(SecurityUtils.getUsername());
        patrolDevice.setUpdateTime(DateUtils.getNowDate());
        patrolDevice.setDelFlag("0");
        return patrolDeviceMapper.insertPatrolDevice(patrolDevice);
    }

    @Override
    public int updatePatrolDevice(PatrolDevice patrolDevice)
    {
        PatrolDevice dbDevice = patrolDeviceMapper.selectPatrolDeviceById(patrolDevice.getDeviceId());
        if (dbDevice == null)
        {
            throw new ServiceException("无人船设备不存在");
        }
        trimDeviceFields(patrolDevice);
        if (StringUtils.isBlank(patrolDevice.getDeviceCode()))
        {
            patrolDevice.setDeviceCode(dbDevice.getDeviceCode());
        }
        if (!dbDevice.getDeviceCode().equals(patrolDevice.getDeviceCode()))
        {
            throw new ServiceException("设备编号为唯一标识，不允许修改");
        }
        patrolDevice.setStatus(StringUtils.defaultIfBlank(patrolDevice.getStatus(), dbDevice.getStatus()));
        validatePatrolDevice(patrolDevice, true);
        if (patrolTaskMapper.countRunningTaskByDeviceId(patrolDevice.getDeviceId()) > 0
            && !PatrolConstants.DEVICE_STATUS_TASKING.equals(patrolDevice.getStatus()))
        {
            throw new ServiceException("设备正在执行巡防任务，状态必须保持为任务中");
        }
        patrolDevice.setUpdateBy(SecurityUtils.getUsername());
        patrolDevice.setUpdateTime(DateUtils.getNowDate());
        return patrolDeviceMapper.updatePatrolDevice(patrolDevice);
    }

    @Override
    public int changeDeviceStatus(Long deviceId, String status)
    {
        PatrolDevice patrolDevice = patrolDeviceMapper.selectPatrolDeviceById(deviceId);
        if (patrolDevice == null)
        {
            throw new ServiceException("无人船设备不存在");
        }
        status = StringUtils.trim(status);
        if (!MANUAL_DEVICE_STATUSES.contains(status))
        {
            throw new ServiceException("设备状态模拟仅支持正常、维修中、离线、任务中");
        }
        if (patrolTaskMapper.countRunningTaskByDeviceId(deviceId) > 0
            && !PatrolConstants.DEVICE_STATUS_TASKING.equals(status))
        {
            throw new ServiceException("设备正在执行巡防任务，状态必须保持为任务中");
        }
        return patrolDeviceMapper.updateDeviceStatus(deviceId, status, SecurityUtils.getUsername());
    }

    @Override
    public int deletePatrolDeviceByIds(Long[] deviceIds)
    {
        for (Long deviceId : deviceIds)
        {
            if (patrolTaskMapper.countTaskByDeviceId(deviceId) > 0)
            {
                throw new ServiceException("设备已绑定巡防任务，无法直接删除，请先取消或删除关联任务");
            }
        }
        return patrolDeviceMapper.deletePatrolDeviceByIds(deviceIds);
    }

    private void validatePatrolDevice(PatrolDevice patrolDevice, boolean update)
    {
        if (StringUtils.isBlank(patrolDevice.getDeviceCode()))
        {
            throw new ServiceException("设备编号不能为空");
        }
        if (StringUtils.isBlank(patrolDevice.getDeviceName()))
        {
            throw new ServiceException("设备名称不能为空");
        }
        if (!DEVICE_STATUSES.contains(patrolDevice.getStatus()))
        {
            throw new ServiceException("设备状态不正确");
        }
        if (patrolDevice.getEnduranceHours() != null && patrolDevice.getEnduranceHours().signum() < 0)
        {
            throw new ServiceException("续航时长不能小于0");
        }
        if (StringUtils.length(patrolDevice.getDeviceCode()) > 64)
        {
            throw new ServiceException("设备编号长度不能超过64个字符");
        }
        if (StringUtils.length(patrolDevice.getDeviceName()) > 100)
        {
            throw new ServiceException("设备名称长度不能超过100个字符");
        }
        if (StringUtils.length(patrolDevice.getDeviceModel()) > 100)
        {
            throw new ServiceException("设备型号长度不能超过100个字符");
        }
        if (StringUtils.length(patrolDevice.getCameraParams()) > 255)
        {
            throw new ServiceException("摄像头参数长度不能超过255个字符");
        }
        if (StringUtils.length(patrolDevice.getOwnerName()) > 64)
        {
            throw new ServiceException("归属人长度不能超过64个字符");
        }
        if (StringUtils.length(patrolDevice.getRemark()) > 500)
        {
            throw new ServiceException("备注信息长度不能超过500个字符");
        }
        PatrolDevice unique = patrolDeviceMapper.checkDeviceCodeUnique(patrolDevice.getDeviceCode());
        if (unique != null && (!update || !unique.getDeviceId().equals(patrolDevice.getDeviceId())))
        {
            throw new ServiceException("设备编号已存在");
        }
    }

    private void trimDeviceFields(PatrolDevice patrolDevice)
    {
        patrolDevice.setDeviceCode(StringUtils.trim(patrolDevice.getDeviceCode()));
        patrolDevice.setDeviceName(StringUtils.trim(patrolDevice.getDeviceName()));
        patrolDevice.setDeviceModel(StringUtils.trimToEmpty(patrolDevice.getDeviceModel()));
        patrolDevice.setCameraParams(StringUtils.trimToEmpty(patrolDevice.getCameraParams()));
        patrolDevice.setOwnerName(StringUtils.trimToEmpty(patrolDevice.getOwnerName()));
        patrolDevice.setStatus(StringUtils.trim(patrolDevice.getStatus()));
        patrolDevice.setRemark(StringUtils.trimToNull(patrolDevice.getRemark()));
    }
}
