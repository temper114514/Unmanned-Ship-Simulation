package com.ruoyi.web.controller.system;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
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
import com.ruoyi.system.domain.PatrolRoute;
import com.ruoyi.system.service.IPatrolRouteService;

/**
 * 巡防航线控制器
 */
@RestController
@RequestMapping("/system/route")
public class PatrolRouteController extends BaseController
{
    @Autowired
    private IPatrolRouteService patrolRouteService;

    @PreAuthorize("@ss.hasPermi('system:route:list')")
    @GetMapping("/list")
    public TableDataInfo list(PatrolRoute patrolRoute)
    {
        startPage();
        List<PatrolRoute> list = patrolRouteService.selectPatrolRouteList(patrolRoute);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('system:route:list')")
    @GetMapping("/optionselect")
    public AjaxResult optionselect()
    {
        return success(patrolRouteService.selectRouteOptions());
    }

    @PreAuthorize("@ss.hasPermi('system:route:query')")
    @GetMapping("/{routeId}")
    public AjaxResult getInfo(@PathVariable Long routeId)
    {
        return success(patrolRouteService.selectPatrolRouteById(routeId));
    }

    @PreAuthorize("@ss.hasRole('admin') and @ss.hasPermi('system:route:add')")
    @Log(title = "巡防航线", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody PatrolRoute patrolRoute)
    {
        return toAjax(patrolRouteService.insertPatrolRoute(patrolRoute));
    }

    @PreAuthorize("@ss.hasRole('admin') and @ss.hasPermi('system:route:edit')")
    @Log(title = "巡防航线", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody PatrolRoute patrolRoute)
    {
        return toAjax(patrolRouteService.updatePatrolRoute(patrolRoute));
    }

    @PreAuthorize("@ss.hasRole('admin') and @ss.hasPermi('system:route:remove')")
    @Log(title = "巡防航线", businessType = BusinessType.DELETE)
    @DeleteMapping("/{routeIds}")
    public AjaxResult remove(@PathVariable Long[] routeIds)
    {
        return toAjax(patrolRouteService.deletePatrolRouteByIds(routeIds));
    }
}
