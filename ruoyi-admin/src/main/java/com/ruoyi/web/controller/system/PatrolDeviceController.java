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
import com.ruoyi.system.domain.PatrolDevice;
import com.ruoyi.system.service.IPatrolDeviceService;

/**
 * 无人船设备控制器
 */
@RestController
@RequestMapping("/system/device")
public class PatrolDeviceController extends BaseController
{
    @Autowired
    private IPatrolDeviceService patrolDeviceService;

    @PreAuthorize("@ss.hasPermi('system:device:list')")
    @GetMapping("/list")
    public TableDataInfo list(PatrolDevice patrolDevice)
    {
        startPage();
        List<PatrolDevice> list = patrolDeviceService.selectPatrolDeviceList(patrolDevice);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('system:device:list')")
    @GetMapping("/available")
    public AjaxResult available()
    {
        return success(patrolDeviceService.selectAvailableDeviceList());
    }

    @PreAuthorize("@ss.hasPermi('system:device:query')")
    @GetMapping("/{deviceId}")
    public AjaxResult getInfo(@PathVariable Long deviceId)
    {
        return success(patrolDeviceService.selectPatrolDeviceById(deviceId));
    }

    @PreAuthorize("@ss.hasRole('admin') and @ss.hasPermi('system:device:add')")
    @Log(title = "无人船设备", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody PatrolDevice patrolDevice)
    {
        return toAjax(patrolDeviceService.insertPatrolDevice(patrolDevice));
    }

    @PreAuthorize("@ss.hasRole('admin') and @ss.hasPermi('system:device:edit')")
    @Log(title = "无人船设备", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody PatrolDevice patrolDevice)
    {
        return toAjax(patrolDeviceService.updatePatrolDevice(patrolDevice));
    }

    @PreAuthorize("@ss.hasRole('admin') and @ss.hasPermi('system:device:edit')")
    @Log(title = "无人船设备状态模拟", businessType = BusinessType.UPDATE)
    @PutMapping("/{deviceId}/status")
    public AjaxResult changeStatus(@PathVariable Long deviceId, @RequestBody PatrolDevice patrolDevice)
    {
        return toAjax(patrolDeviceService.changeDeviceStatus(deviceId, patrolDevice.getStatus()));
    }

    @PreAuthorize("@ss.hasRole('admin') and @ss.hasPermi('system:device:remove')")
    @Log(title = "无人船设备", businessType = BusinessType.DELETE)
    @DeleteMapping("/{deviceIds}")
    public AjaxResult remove(@PathVariable Long[] deviceIds)
    {
        return toAjax(patrolDeviceService.deletePatrolDeviceByIds(deviceIds));
    }
}
