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
import com.ruoyi.system.domain.TblDroneType;
import com.ruoyi.system.service.ITblDroneTypeService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 无人机类型Controller
 * 
 * @author ruoyi
 * @date 2026-04-18
 */
@RestController
@RequestMapping("/system/type")
public class TblDroneTypeController extends BaseController
{
    @Autowired
    private ITblDroneTypeService tblDroneTypeService;

    /**
     * 查询无人机类型列表
     */
    @PreAuthorize("@ss.hasPermi('system:type:list')")
    @GetMapping("/list")
    public TableDataInfo list(TblDroneType tblDroneType)
    {
        startPage();
        List<TblDroneType> list = tblDroneTypeService.selectTblDroneTypeList(tblDroneType);
        return getDataTable(list);
    }

    /**
     * 导出无人机类型列表
     */
    @PreAuthorize("@ss.hasPermi('system:type:export')")
    @Log(title = "无人机类型", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, TblDroneType tblDroneType)
    {
        List<TblDroneType> list = tblDroneTypeService.selectTblDroneTypeList(tblDroneType);
        ExcelUtil<TblDroneType> util = new ExcelUtil<TblDroneType>(TblDroneType.class);
        util.exportExcel(response, list, "无人机类型数据");
    }

    /**
     * 获取无人机类型详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:type:query')")
    @GetMapping(value = "/{typeId}")
    public AjaxResult getInfo(@PathVariable("typeId") Long typeId)
    {
        return success(tblDroneTypeService.selectTblDroneTypeByTypeId(typeId));
    }

    /**
     * 新增无人机类型
     */
    @PreAuthorize("@ss.hasPermi('system:type:add')")
    @Log(title = "无人机类型", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody TblDroneType tblDroneType)
    {
        return toAjax(tblDroneTypeService.insertTblDroneType(tblDroneType));
    }

    /**
     * 修改无人机类型
     */
    @PreAuthorize("@ss.hasPermi('system:type:edit')")
    @Log(title = "无人机类型", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody TblDroneType tblDroneType)
    {
        return toAjax(tblDroneTypeService.updateTblDroneType(tblDroneType));
    }

    /**
     * 删除无人机类型
     */
    @PreAuthorize("@ss.hasPermi('system:type:remove')")
    @Log(title = "无人机类型", businessType = BusinessType.DELETE)
	@DeleteMapping("/{typeIds}")
    public AjaxResult remove(@PathVariable Long[] typeIds)
    {
        return toAjax(tblDroneTypeService.deleteTblDroneTypeByTypeIds(typeIds));
    }
}
