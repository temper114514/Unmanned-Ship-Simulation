package com.ruoyi.system.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.TblDroneTypeMapper;
import com.ruoyi.system.domain.TblDroneType;
import com.ruoyi.system.service.ITblDroneTypeService;

/**
 * 无人机类型Service业务层处理
 * 
 * @author ruoyi
 * @date 2026-04-18
 */
@Service
public class TblDroneTypeServiceImpl implements ITblDroneTypeService 
{
    @Autowired
    private TblDroneTypeMapper tblDroneTypeMapper;

    /**
     * 查询无人机类型
     * 
     * @param typeId 无人机类型主键
     * @return 无人机类型
     */
    @Override
    public TblDroneType selectTblDroneTypeByTypeId(Long typeId)
    {
        return tblDroneTypeMapper.selectTblDroneTypeByTypeId(typeId);
    }

    /**
     * 查询无人机类型列表
     * 
     * @param tblDroneType 无人机类型
     * @return 无人机类型
     */
    @Override
    public List<TblDroneType> selectTblDroneTypeList(TblDroneType tblDroneType)
    {
        return tblDroneTypeMapper.selectTblDroneTypeList(tblDroneType);
    }

    /**
     * 新增无人机类型
     * 
     * @param tblDroneType 无人机类型
     * @return 结果
     */
    @Override
    public int insertTblDroneType(TblDroneType tblDroneType)
    {
        tblDroneType.setCreateTime(DateUtils.getNowDate());
        return tblDroneTypeMapper.insertTblDroneType(tblDroneType);
    }

    /**
     * 修改无人机类型
     * 
     * @param tblDroneType 无人机类型
     * @return 结果
     */
    @Override
    public int updateTblDroneType(TblDroneType tblDroneType)
    {
        tblDroneType.setUpdateTime(DateUtils.getNowDate());
        return tblDroneTypeMapper.updateTblDroneType(tblDroneType);
    }

    /**
     * 批量删除无人机类型
     * 
     * @param typeIds 需要删除的无人机类型主键
     * @return 结果
     */
    @Override
    public int deleteTblDroneTypeByTypeIds(Long[] typeIds)
    {
        return tblDroneTypeMapper.deleteTblDroneTypeByTypeIds(typeIds);
    }

    /**
     * 删除无人机类型信息
     * 
     * @param typeId 无人机类型主键
     * @return 结果
     */
    @Override
    public int deleteTblDroneTypeByTypeId(Long typeId)
    {
        return tblDroneTypeMapper.deleteTblDroneTypeByTypeId(typeId);
    }
}
