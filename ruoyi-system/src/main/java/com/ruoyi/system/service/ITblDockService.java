package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.TblDock;

/**
 * 无人机场Service接口
 * 
 * @author ruoyi
 * @date 2026-04-18
 */
public interface ITblDockService 
{
    /**
     * 查询无人机场
     * 
     * @param dockId 无人机场主键
     * @return 无人机场
     */
    public TblDock selectTblDockByDockId(Long dockId);

    /**
     * 查询无人机场列表
     * 
     * @param tblDock 无人机场
     * @return 无人机场集合
     */
    public List<TblDock> selectTblDockList(TblDock tblDock);

    /**
     * 新增无人机场
     * 
     * @param tblDock 无人机场
     * @return 结果
     */
    public int insertTblDock(TblDock tblDock);

    /**
     * 修改无人机场
     * 
     * @param tblDock 无人机场
     * @return 结果
     */
    public int updateTblDock(TblDock tblDock);

    /**
     * 批量删除无人机场
     * 
     * @param dockIds 需要删除的无人机场主键集合
     * @return 结果
     */
    public int deleteTblDockByDockIds(Long[] dockIds);

    /**
     * 删除无人机场信息
     * 
     * @param dockId 无人机场主键
     * @return 结果
     */
    public int deleteTblDockByDockId(Long dockId);
}
