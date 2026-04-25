package com.ruoyi.web.controller.system;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.system.domain.PatrolTask;
import com.ruoyi.system.service.IPatrolTaskService;

/**
 * 巡防任务控制器
 */
@RestController
@RequestMapping("/system/task")
public class PatrolTaskController extends BaseController
{
    @Autowired
    private IPatrolTaskService patrolTaskService;

    @PreAuthorize("@ss.hasPermi('system:task:list')")
    @GetMapping("/list")
    public TableDataInfo list(PatrolTask patrolTask)
    {
        startPage();
        List<PatrolTask> list = patrolTaskService.selectPatrolTaskList(patrolTask);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('system:task:query')")
    @GetMapping("/{taskId}")
    public AjaxResult getInfo(@PathVariable Long taskId)
    {
        AjaxResult ajax = success(patrolTaskService.selectPatrolTaskById(taskId));
        ajax.put("logs", patrolTaskService.selectPatrolTaskLogs(taskId));
        return ajax;
    }

    @PreAuthorize("@ss.hasRole('admin') and @ss.hasPermi('system:task:add')")
    @Log(title = "巡防任务", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody PatrolTask patrolTask)
    {
        return toAjax(patrolTaskService.insertPatrolTask(patrolTask));
    }

    @PreAuthorize("@ss.hasRole('admin') and @ss.hasPermi('system:task:edit')")
    @Log(title = "巡防任务", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody PatrolTask patrolTask)
    {
        return toAjax(patrolTaskService.updatePatrolTask(patrolTask));
    }

    @PreAuthorize("@ss.hasRole('admin') and @ss.hasPermi('system:task:edit')")
    @Log(title = "巡防任务", businessType = BusinessType.UPDATE)
    @PutMapping("/{taskId}/start")
    public AjaxResult start(@PathVariable Long taskId)
    {
        return toAjax(patrolTaskService.startPatrolTask(taskId));
    }

    @PreAuthorize("@ss.hasRole('admin') and @ss.hasPermi('system:task:edit')")
    @Log(title = "巡防任务", businessType = BusinessType.UPDATE)
    @PutMapping("/{taskId}/progress")
    public AjaxResult progress(@PathVariable Long taskId, @RequestBody PatrolTask patrolTask)
    {
        patrolTask.setTaskId(taskId);
        return toAjax(patrolTaskService.updatePatrolProgress(patrolTask));
    }

    @PreAuthorize("@ss.hasRole('admin') and @ss.hasPermi('system:task:edit')")
    @Log(title = "巡防任务", businessType = BusinessType.UPDATE)
    @PutMapping("/{taskId}/complete")
    public AjaxResult complete(@PathVariable Long taskId)
    {
        return toAjax(patrolTaskService.completePatrolTask(taskId));
    }

    @PreAuthorize("@ss.hasRole('admin') and @ss.hasPermi('system:task:edit')")
    @Log(title = "巡防任务", businessType = BusinessType.UPDATE)
    @PutMapping("/{taskId}/cancel")
    public AjaxResult cancel(@PathVariable Long taskId)
    {
        return toAjax(patrolTaskService.cancelPatrolTask(taskId));
    }

    @PreAuthorize("@ss.hasRole('admin') and @ss.hasPermi('system:task:remove')")
    @Log(title = "巡防任务", businessType = BusinessType.DELETE)
    @DeleteMapping("/{taskIds}")
    public AjaxResult remove(@PathVariable Long[] taskIds)
    {
        return toAjax(patrolTaskService.deletePatrolTaskByIds(taskIds));
    }
}
