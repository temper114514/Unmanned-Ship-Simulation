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
import com.ruoyi.system.domain.TblDrone;
import com.ruoyi.system.service.ITblDroneService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 无人机Controller
 * 
 * @author ruoyi
 * @date 2026-04-18
 */
@RestController
@RequestMapping("/system/drone")
public class TblDroneController extends BaseController
{
    @Autowired
    private ITblDroneService tblDroneService;

    /**
     * 查询无人机列表
     */
    @PreAuthorize("@ss.hasPermi('system:drone:list')")
    @GetMapping("/list")
    public TableDataInfo list(TblDrone tblDrone)
    {
        startPage();
        List<TblDrone> list = tblDroneService.selectTblDroneList(tblDrone);
        return getDataTable(list);
    }

    /**
     * 导出无人机列表
     */
    @PreAuthorize("@ss.hasPermi('system:drone:export')")
    @Log(title = "无人机", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, TblDrone tblDrone)
    {
        List<TblDrone> list = tblDroneService.selectTblDroneList(tblDrone);
        ExcelUtil<TblDrone> util = new ExcelUtil<TblDrone>(TblDrone.class);
        util.exportExcel(response, list, "无人机数据");
    }

    /**
     * 获取无人机详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:drone:query')")
    @GetMapping(value = "/{droneId}")
    public AjaxResult getInfo(@PathVariable("droneId") Long droneId)
    {
        return success(tblDroneService.selectTblDroneByDroneId(droneId));
    }

    /**
     * 新增无人机
     */
    @PreAuthorize("@ss.hasPermi('system:drone:add')")
    @Log(title = "无人机", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody TblDrone tblDrone)
    {
        return toAjax(tblDroneService.insertTblDrone(tblDrone));
    }

    /**
     * 修改无人机
     */
    @PreAuthorize("@ss.hasPermi('system:drone:edit')")
    @Log(title = "无人机", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody TblDrone tblDrone)
    {
        return toAjax(tblDroneService.updateTblDrone(tblDrone));
    }

    /**
     * 删除无人机
     */
    @PreAuthorize("@ss.hasPermi('system:drone:remove')")
    @Log(title = "无人机", businessType = BusinessType.DELETE)
	@DeleteMapping("/{droneIds}")
    public AjaxResult remove(@PathVariable Long[] droneIds)
    {
        return toAjax(tblDroneService.deleteTblDroneByDroneIds(droneIds));
    }
}
