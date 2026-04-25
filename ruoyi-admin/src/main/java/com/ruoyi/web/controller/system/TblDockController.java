package com.ruoyi.web.controller.system;

import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.system.domain.TblDock;
import com.ruoyi.system.service.ITblDockService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 无人机场Controller
 * 
 * @author ruoyi
 * @date 2026-04-18
 */
@RestController
@RequestMapping("/system/dock")
public class TblDockController extends BaseController
{
    @Autowired
    private ITblDockService tblDockService;

    /**
     * 查询无人机场列表
     */
    @PreAuthorize("@ss.hasPermi('system:dock:list')")
    @GetMapping("/list")
    public TableDataInfo list(TblDock tblDock)
    {
        startPage();
        List<TblDock> list = tblDockService.selectTblDockList(tblDock);
        return getDataTable(list);
    }

    /**
     * 导出无人机场列表
     */
    @PreAuthorize("@ss.hasPermi('system:dock:export')")
    @Log(title = "无人机场", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, TblDock tblDock)
    {
        List<TblDock> list = tblDockService.selectTblDockList(tblDock);
        ExcelUtil<TblDock> util = new ExcelUtil<TblDock>(TblDock.class);
        util.exportExcel(response, list, "无人机场数据");
    }

    /**
     * 获取无人机场详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:dock:query')")
    @GetMapping(value = "/{dockId}")
    public AjaxResult getInfo(@PathVariable("dockId") Long dockId)
    {
        return success(tblDockService.selectTblDockByDockId(dockId));
    }

    /**
     * 新增无人机场
     */
    @PreAuthorize("@ss.hasPermi('system:dock:add')")
    @Log(title = "无人机场", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody TblDock tblDock)
    {
        return toAjax(tblDockService.insertTblDock(tblDock));
    }

    /**
     * 修改无人机场
     */
    @PreAuthorize("@ss.hasPermi('system:dock:edit')")
    @Log(title = "无人机场", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody TblDock tblDock)
    {
        return toAjax(tblDockService.updateTblDock(tblDock));
    }

    /**
     * 删除无人机场
     */
    @PreAuthorize("@ss.hasPermi('system:dock:remove')")
    @Log(title = "无人机场", businessType = BusinessType.DELETE)
	@DeleteMapping("/{dockIds}")
    public AjaxResult remove(@PathVariable Long[] dockIds)
    {
        return toAjax(tblDockService.deleteTblDockByDockIds(dockIds));
    }
}
