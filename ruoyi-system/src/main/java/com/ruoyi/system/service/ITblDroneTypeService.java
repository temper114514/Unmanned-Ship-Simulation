package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.TblDroneType;

/**
 * 无人机类型Service接口
 * 
 * @author ruoyi
 * @date 2026-04-18
 */
public interface ITblDroneTypeService 
{
    /**
     * 查询无人机类型
     * 
     * @param typeId 无人机类型主键
     * @return 无人机类型
     */
    public TblDroneType selectTblDroneTypeByTypeId(Long typeId);

    /**
     * 查询无人机类型列表
     * 
     * @param tblDroneType 无人机类型
     * @return 无人机类型集合
     */
    public List<TblDroneType> selectTblDroneTypeList(TblDroneType tblDroneType);

    /**
     * 新增无人机类型
     * 
     * @param tblDroneType 无人机类型
     * @return 结果
     */
    public int insertTblDroneType(TblDroneType tblDroneType);

    /**
     * 修改无人机类型
     * 
     * @param tblDroneType 无人机类型
     * @return 结果
     */
    public int updateTblDroneType(TblDroneType tblDroneType);

    /**
     * 批量删除无人机类型
     * 
     * @param typeIds 需要删除的无人机类型主键集合
     * @return 结果
     */
    public int deleteTblDroneTypeByTypeIds(Long[] typeIds);

    /**
     * 删除无人机类型信息
     * 
     * @param typeId 无人机类型主键
     * @return 结果
     */
    public int deleteTblDroneTypeByTypeId(Long typeId);
}
