# PPT 截图清单

把截图按下列文件名放到 `artifacts/ppt-pictures` 或本目录，然后重新运行：

```powershell
python artifacts\create_usv_screenshot_ppt.py
```

截图建议：浏览器全屏，16:9，缩放 90%-100%，尽量保留左侧菜单和页面标题。

| PPT页 | 必要性 | 文件名 | 页面/操作 | 截图内容 |
| --- | --- | --- | --- | --- |
| 5 | 必截 | `01_home_overview.png` | /index | 统计卡片、任务状态分布、设备运行态势、最近任务/结果列表 |
| 6 | 必截 | `02_device_list_detail.png` | /patrol/device | 设备列表、状态标签、查询条件；可打开“设备详情”弹窗一起截 |
| 7 | 必截 | `03_route_editor.png` | /patrol/route | 点击新增或修改，截地图/仿真画布、点位连线、右侧航线表单 |
| 8 | 必截 | `04_task_create.png` | /patrol/task | 点击新增，截任务表单、设备选择、航线选择、航线预览 |
| 9 | 必截 | `05_task_simulation.png` | /patrol/task | 任务开始后点“执行模拟”，截进度条、滑块、剩余时间、地图船位 |
| 10 | 可选 | `06_task_detail_log.png` | /patrol/task | 点任务名称或详情，截任务基础信息、绑定设备航线、状态变更记录 |
| 11 | 必截 | `07_result_detail.png` | /patrol/result | 打开结果详情，截航线回显、结果信息、巡防概述、发现情况、处理情况 |
| 12 | 必截 | `08_yolo_scan.png` | /patrol/result | 在结果详情里点击“YOLO识别”，截图片框选和识别列表 |
| 13 | 可选 | `09_permission_log_export.png` | /system/user、/monitor/operlog、/patrol/result | 任选其一：用户权限、操作日志、结果导出 Excel |

课堂无法运行时，建议至少准备 7 张必截图：01、02、03、04、05、07、08。