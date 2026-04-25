package com.ruoyi.system.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.TblDockMapper;
import com.ruoyi.system.domain.TblDock;
import com.ruoyi.system.service.ITblDockService;

/**
 * 无人机场Service业务层处理
 * 
 * @author ruoyi
 * @date 2026-04-18
 */
@Service
public class TblDockServiceImpl implements ITblDockService 
{
    @Autowired
    private TblDockMapper tblDockMapper;

    /**
     * 查询无人机场
     * 
     * @param dockId 无人机场主键
     * @return 无人机场
     */
    @Override
    public TblDock selectTblDockByDockId(Long dockId)
    {
        return tblDockMapper.selectTblDockByDockId(dockId);
    }

    /**
     * 查询无人机场列表
     * 
     * @param tblDock 无人机场
     * @return 无人机场
     */
    @Override
    public List<TblDock> selectTblDockList(TblDock tblDock)
    {
        return tblDockMapper.selectTblDockList(tblDock);
    }

    /**
     * 新增无人机场
     * 
     * @param tblDock 无人机场
     * @return 结果
     */
    @Override
    public int insertTblDock(TblDock tblDock)
    {
        tblDock.setCreateTime(DateUtils.getNowDate());
        return tblDockMapper.insertTblDock(tblDock);
    }

    /**
     * 修改无人机场
     * 
     * @param tblDock 无人机场
     * @return 结果
     */
    @Override
    public int updateTblDock(TblDock tblDock)
    {
        tblDock.setUpdateTime(DateUtils.getNowDate());
        return tblDockMapper.updateTblDock(tblDock);
    }

    /**
     * 批量删除无人机场
     * 
     * @param dockIds 需要删除的无人机场主键
     * @return 结果
     */
    @Override
    public int deleteTblDockByDockIds(Long[] dockIds)
    {
        return tblDockMapper.deleteTblDockByDockIds(dockIds);
    }

    /**
     * 删除无人机场信息
     * 
     * @param dockId 无人机场主键
     * @return 结果
     */
    @Override
    public int deleteTblDockByDockId(Long dockId)
    {
        return tblDockMapper.deleteTblDockByDockId(dockId);
    }
}
