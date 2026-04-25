package com.ruoyi.web.controller.system;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.system.service.IPatrolOverviewService;

/**
 * 首页总览控制器
 */
@RestController
@RequestMapping("/system/overview")
public class PatrolOverviewController extends BaseController
{
    @Autowired
    private IPatrolOverviewService patrolOverviewService;

    @PreAuthorize("@ss.hasPermi('system:device:list')")
    @GetMapping
    public AjaxResult getInfo()
    {
        return success(patrolOverviewService.getOverviewData());
    }
}
