package com.ruoyi.web.controller.system;

import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.system.domain.PatrolResult;
import com.ruoyi.system.service.IPatrolResultService;

/**
 * 巡防结果控制器
 */
@RestController
@RequestMapping("/system/result")
public class PatrolResultController extends BaseController
{
    @Autowired
    private IPatrolResultService patrolResultService;

    @PreAuthorize("@ss.hasPermi('system:result:list')")
    @GetMapping("/list")
    public TableDataInfo list(PatrolResult patrolResult)
    {
        startPage();
        List<PatrolResult> list = patrolResultService.selectPatrolResultList(patrolResult);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('system:result:query')")
    @GetMapping("/{resultId}")
    public AjaxResult getInfo(@PathVariable Long resultId)
    {
        return success(patrolResultService.selectPatrolResultById(resultId));
    }

    @PreAuthorize("@ss.hasRole('admin') and @ss.hasPermi('system:result:edit')")
    @Log(title = "巡防结果", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody PatrolResult patrolResult)
    {
        return toAjax(patrolResultService.updatePatrolResult(patrolResult));
    }

    @PreAuthorize("@ss.hasRole('admin') and @ss.hasPermi('system:result:edit')")
    @Log(title = "巡防结果", businessType = BusinessType.UPDATE)
    @PostMapping(value = "/{resultId}/ai-scan", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public AjaxResult aiScan(@PathVariable Long resultId, @RequestParam(value = "file", required = false) MultipartFile file)
    {
        return success(patrolResultService.recognizePatrolResult(resultId, file));
    }

    @PreAuthorize("@ss.hasRole('admin') and @ss.hasPermi('system:result:remove')")
    @Log(title = "巡防结果", businessType = BusinessType.DELETE)
    @DeleteMapping("/{resultIds}")
    public AjaxResult remove(@PathVariable Long[] resultIds)
    {
        return toAjax(patrolResultService.deletePatrolResultByIds(resultIds));
    }

    @PreAuthorize("@ss.hasRole('admin') and @ss.hasPermi('system:result:export')")
    @Log(title = "巡防结果", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, PatrolResult patrolResult)
    {
        List<PatrolResult> list = patrolResultService.selectPatrolResultList(patrolResult);
        ExcelUtil<PatrolResult> util = new ExcelUtil<>(PatrolResult.class);
        util.exportExcel(response, list, "巡防结果数据");
    }
}
