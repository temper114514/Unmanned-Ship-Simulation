package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.TblDrone;

/**
 * 无人机Service接口
 * 
 * @author ruoyi
 * @date 2026-04-18
 */
public interface ITblDroneService 
{
    /**
     * 查询无人机
     * 
     * @param droneId 无人机主键
     * @return 无人机
     */
    public TblDrone selectTblDroneByDroneId(Long droneId);

    /**
     * 查询无人机列表
     * 
     * @param tblDrone 无人机
     * @return 无人机集合
     */
    public List<TblDrone> selectTblDroneList(TblDrone tblDrone);

    /**
     * 新增无人机
     * 
     * @param tblDrone 无人机
     * @return 结果
     */
    public int insertTblDrone(TblDrone tblDrone);

    /**
     * 修改无人机
     * 
     * @param tblDrone 无人机
     * @return 结果
     */
    public int updateTblDrone(TblDrone tblDrone);

    /**
     * 批量删除无人机
     * 
     * @param droneIds 需要删除的无人机主键集合
     * @return 结果
     */
    public int deleteTblDroneByDroneIds(Long[] droneIds);

    /**
     * 删除无人机信息
     * 
     * @param droneId 无人机主键
     * @return 结果
     */
    public int deleteTblDroneByDroneId(Long droneId);
}
