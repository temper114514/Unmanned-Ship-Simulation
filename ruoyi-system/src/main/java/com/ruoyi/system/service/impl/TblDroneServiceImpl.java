package com.ruoyi.system.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.TblDroneMapper;
import com.ruoyi.system.domain.TblDrone;
import com.ruoyi.system.service.ITblDroneService;

/**
 * 无人机Service业务层处理
 * 
 * @author ruoyi
 * @date 2026-04-18
 */
@Service
public class TblDroneServiceImpl implements ITblDroneService 
{
    @Autowired
    private TblDroneMapper tblDroneMapper;

    /**
     * 查询无人机
     * 
     * @param droneId 无人机主键
     * @return 无人机
     */
    @Override
    public TblDrone selectTblDroneByDroneId(Long droneId)
    {
        return tblDroneMapper.selectTblDroneByDroneId(droneId);
    }

    /**
     * 查询无人机列表
     * 
     * @param tblDrone 无人机
     * @return 无人机
     */
    @Override
    public List<TblDrone> selectTblDroneList(TblDrone tblDrone)
    {
        return tblDroneMapper.selectTblDroneList(tblDrone);
    }

    /**
     * 新增无人机
     * 
     * @param tblDrone 无人机
     * @return 结果
     */
    @Override
    public int insertTblDrone(TblDrone tblDrone)
    {
        tblDrone.setCreateTime(DateUtils.getNowDate());
        return tblDroneMapper.insertTblDrone(tblDrone);
    }

    /**
     * 修改无人机
     * 
     * @param tblDrone 无人机
     * @return 结果
     */
    @Override
    public int updateTblDrone(TblDrone tblDrone)
    {
        tblDrone.setUpdateTime(DateUtils.getNowDate());
        return tblDroneMapper.updateTblDrone(tblDrone);
    }

    /**
     * 批量删除无人机
     * 
     * @param droneIds 需要删除的无人机主键
     * @return 结果
     */
    @Override
    public int deleteTblDroneByDroneIds(Long[] droneIds)
    {
        return tblDroneMapper.deleteTblDroneByDroneIds(droneIds);
    }

    /**
     * 删除无人机信息
     * 
     * @param droneId 无人机主键
     * @return 结果
     */
    @Override
    public int deleteTblDroneByDroneId(Long droneId)
    {
        return tblDroneMapper.deleteTblDroneByDroneId(droneId);
    }
}
