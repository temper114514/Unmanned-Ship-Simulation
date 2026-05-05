# 无人船虚拟仿真系统

本项目基于 RuoYi-Vue 二次开发，面向高校课程设计、项目答辩和虚拟仿真演示场景，实现无人船巡防相关的信息管理、航线规划、任务模拟、结果归档和 AI 图像识别展示。

系统不依赖真实无人船硬件，不进行真实航线下发和真实航行控制，重点是通过后台管理系统模拟无人船巡防业务流程，形成可演示、可讲解、可验收的完整业务闭环。

## 1. 项目定位

```text
设备管理 -> 航线规划 -> 任务创建 -> 执行模拟 -> 结果归档 -> YOLO识别
```

项目目标：

- 管理无人船设备档案和状态
- 绘制并保存巡防航线
- 创建巡防任务并模拟执行过程
- 任务完成后自动生成巡防结果
- 在结果页展示本地 YOLO 图像识别效果
- 支持后台权限控制、操作日志和结果导出

适用场景：

- 无人船虚拟仿真课程展示
- Java Web / Vue 前后端分离课程设计
- 毕业设计或阶段性项目答辩
- 无真实硬件条件下的功能演示

## 2. 技术栈

### 后端

```text
Java 17
Spring Boot 4.0.3
Spring Security
JWT
MyBatis
PageHelper
MySQL
Redis
Apache POI
```

### 前端

```text
Vue 2.6
Vue Router
Vuex
Element UI
Axios
ECharts
高德地图 JavaScript API
```

### AI 识别服务

```text
Python
FastAPI
Uvicorn
Ultralytics YOLO
Pillow
```

## 3. 主要功能

### 3.1 首页总览

首页展示系统核心数据：

- 设备总数
- 航线总数
- 任务总数
- 结果总数
- 可用设备数量
- 任务状态分布
- 设备运行态势
- 最近巡防任务
- 最近巡防结果

对应文件：

```text
ruoyi-ui/src/views/index.vue
ruoyi-ui/src/api/patrol/overview.js
ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/PatrolOverviewController.java
```

### 3.2 无人船设备管理

用于维护无人船基础档案和状态模拟。

支持功能：

- 设备新增、编辑、删除、查询
- 设备编号唯一校验
- 设备状态模拟：正常、维修中、离线、任务中、已报废
- 设备详情查看
- 关联历史任务查看
- 执行中任务自动将设备状态切换为“任务中”
- 任务完成或取消后设备状态自动恢复为“正常”

核心文件：

```text
ruoyi-ui/src/views/patrol/device/index.vue
ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/PatrolDeviceController.java
ruoyi-system/src/main/java/com/ruoyi/system/service/impl/PatrolDeviceServiceImpl.java
```

### 3.3 巡防航线管理

用于绘制、保存和复用巡防航线。

支持功能：

- 基于高德地图点击绘制点位
- 多点连线形成巡防航线
- 未配置高德 Key 时自动切换为仿真画布模式
- 点位新增、删除、拖拽、顺序调整
- 航线名称、预计时长、航行高度、备注维护
- 航线详情回显
- 查看航线关联历史任务

核心文件：

```text
ruoyi-ui/src/views/patrol/route/index.vue
ruoyi-ui/src/components/SimMapEditor/index.vue
ruoyi-ui/src/utils/amap.js
ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/PatrolRouteController.java
```

### 3.4 巡防任务管理

用于创建巡防任务并模拟无人船执行过程。

任务状态：

```text
待执行 pending
执行中 running
已完成 completed
已取消 cancelled
```

支持功能：

- 创建任务
- 绑定无人船设备
- 绑定巡防航线
- 任务开始、取消、模拟完成
- 执行进度模拟
- 自动计算预计剩余时间
- 地图显示航线和当前进度位置
- 任务详情查看
- 状态变更日志记录

核心文件：

```text
ruoyi-ui/src/views/patrol/task/index.vue
ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/PatrolTaskController.java
ruoyi-system/src/main/java/com/ruoyi/system/service/impl/PatrolTaskServiceImpl.java
```

### 3.5 巡防结果管理

任务点击“模拟完成”后，系统自动生成巡防结果记录。

支持功能：

- 结果自动生成
- 结果列表查询
- 结果详情查看
- 巡防概述、发现情况、处理情况、备注维护
- 航线回显
- Excel 导出
- YOLO 识别结果展示

核心文件：

```text
ruoyi-ui/src/views/patrol/result/index.vue
ruoyi-admin/src/main/java/com/ruoyi/web/controller/system/PatrolResultController.java
ruoyi-system/src/main/java/com/ruoyi/system/service/impl/PatrolResultServiceImpl.java
```

### 3.6 YOLO 图像识别

本项目包含独立的本地 YOLO 服务：

```text
yolo-service/
```

结果页点击“YOLO识别”后，调用链路如下：

```text
结果管理页面
  -> /system/result/{resultId}/ai-scan
  -> RuoYi 后端读取上传图片或本地图片库
  -> POST http://127.0.0.1:8008/detect
  -> yolo-service 返回识别框和置信度
  -> 后端保存 ai_recognition_json
  -> 前端展示图片框选结果
```

详细说明见：

```text
yolo-service/README.md
```

## 4. 项目目录说明

```text
RuoYi-Vue/
  ruoyi-admin/        # 后端启动模块，Controller 和配置文件
  ruoyi-common/       # 通用工具、常量、注解
  ruoyi-framework/    # 安全、配置、框架基础能力
  ruoyi-system/       # 系统业务模块，包含 patrol 业务实体、Service、Mapper
  ruoyi-quartz/       # 定时任务模块
  ruoyi-generator/    # 代码生成模块
  ruoyi-ui/           # Vue 前端项目
  yolo-service/       # 本地 YOLO 图像识别服务
  sql/                # 数据库初始化脚本
  uploadPath/         # 上传文件和巡防图片库
  artifacts/          # 运行日志、PPT 脚本、截图清单等辅助材料
```

## 5. 数据库初始化

建议按以下顺序导入 SQL：

```text
sql/ry_20260321.sql
sql/quartz.sql
sql/patrol_simulation.sql
```

如果需要使用高德地图经纬度演示数据，再执行：

```text
sql/patrol_simulation_amap_reset.sql
```

业务表包括：

```text
patrol_device       无人船设备表
patrol_route        巡防航线表
patrol_task         巡防任务表
patrol_task_log     任务状态流转日志表
patrol_result       巡防结果表
```

菜单会挂载到：

```text
巡防仿真
  设备管理
  航线管理
  任务管理
  结果管理
```

## 6. 本地运行

### 6.1 后端启动

项目根目录执行：

```powershell
mvn -pl ruoyi-admin -am -DskipTests package
java -jar .\ruoyi-admin\target\ruoyi-admin.jar
```

默认后端地址：

```text
http://localhost:8080
```

后端配置文件：

```text
ruoyi-admin/src/main/resources/application.yml
ruoyi-admin/src/main/resources/application-druid.yml
```

### 6.2 前端启动

进入前端目录：

```powershell
cd ruoyi-ui
npm install
npm run dev
```

前端开发环境配置：

```text
ruoyi-ui/.env.development
ruoyi-ui/vue.config.js
```

当前系统标题配置为：

```text
VUE_APP_TITLE = 无人船虚拟仿真系统
```

### 6.3 YOLO 服务启动

进入 YOLO 服务目录：

```powershell
cd yolo-service
python -m pip install -r requirements.txt
python -m uvicorn app:app --host 127.0.0.1 --port 8008
```

健康检查：

```powershell
Invoke-RestMethod http://127.0.0.1:8008/health
```

默认识别接口：

```text
http://127.0.0.1:8008/detect
```

后端配置位置：

```yaml
patrol:
  ai:
    yolo:
      url: http://127.0.0.1:8008/detect
      timeout: 60000
```

## 7. 登录账号

默认管理员账号：

```text
admin / admin123
```

管理员拥有全部功能权限。

普通用户主要用于查看演示，无新增、编辑、删除权限。

## 8. 高德地图配置

前端高德地图配置位于：

```text
ruoyi-ui/.env.development
```

相关配置：

```text
VUE_APP_AMAP_KEY
VUE_APP_AMAP_SECURITY_CODE
VUE_APP_AMAP_CENTER
```

如果没有配置高德 Key，系统会自动切换到仿真画布模式，仍然可以完成航线绘制、航线回显和任务进度展示。

## 9. 巡防图片库

YOLO 识别使用的默认图片库：

```text
uploadPath/patrol-library
```

目录优先级：

```text
patrol-library/
  tasks/{taskId}/      # 指定任务图片
  routes/{routeId}/    # 指定航线图片
  default/             # 默认兜底图片
```

当前项目已包含示例图片：

```text
uploadPath/patrol-library/default/boat.png
```

支持格式：

```text
jpg, jpeg, png, bmp, gif
```

## 10. 课堂无法运行时的截图展示

如果课堂环境不能启动后端、前端、数据库或 YOLO 服务，可以使用截图版 PPT 展示。

已生成 PPT：

```text
无人船虚拟仿真系统_截图展示版PPT.pptx
```

截图清单：

```text
artifacts/ppt-screenshots/README.md
```

建议至少准备以下 7 张截图：

```text
01_home_overview.png       首页总览
02_device_list_detail.png  设备管理
03_route_editor.png        航线规划
04_task_create.png         任务创建
05_task_simulation.png     任务执行模拟
07_result_detail.png       巡防结果详情
08_yolo_scan.png           YOLO识别结果
```

截图放入：

```text
artifacts/ppt-screenshots/
```

然后重新生成 PPT：

```powershell
python artifacts\create_usv_screenshot_ppt.py
```

## 11. 推荐演示顺序

课堂或答辩建议按以下顺序讲：

```text
1. 首页总览
2. 设备管理
3. 航线规划
4. 任务创建
5. 任务执行模拟
6. 任务详情和状态日志
7. 巡防结果自动归档
8. YOLO 图像识别
9. 权限、日志、导出能力
10. 代码结构和数据库设计
```

讲解重点：

- 这是一个无人船巡防业务闭环系统
- 不依赖真实无人船硬件，属于虚拟仿真和信息化管理系统
- 设备、航线、任务、结果之间存在清晰的数据关系
- 任务完成后自动生成结果，体现业务闭环
- YOLO 识别作为结果分析拓展能力

## 12. 常见问题

### 12.1 前端地图无法显示

可能原因：

- 高德地图 Key 未配置
- 网络无法访问高德地图脚本
- 安全密钥配置不正确

处理方式：

- 检查 `ruoyi-ui/.env.development`
- 使用仿真画布模式继续演示

### 12.2 点击 YOLO 识别失败

可能原因：

- `yolo-service` 未启动
- 端口不是 `8008`
- Python 依赖缺失
- 图片库没有图片

处理方式：

```powershell
cd yolo-service
python -m uvicorn app:app --host 127.0.0.1 --port 8008
Invoke-RestMethod http://127.0.0.1:8008/health
```

并确认存在图片：

```text
uploadPath/patrol-library/default/boat.png
```

### 12.3 任务无法开始

检查：

- 绑定设备是否为“正常”
- 设备是否已有未完成任务
- 航线是否已有未完成任务占用
- 任务开始时间是否早于当前时间

### 12.4 任务无法删除

系统限制：

```text
仅已完成或已取消任务允许删除
```

待执行或执行中的任务应先取消或完成。

## 13. 答辩说明口径

可以这样介绍项目：

```text
本系统是一个基于 RuoYi-Vue 二次开发的无人船虚拟仿真系统。系统不连接真实无人船硬件，而是通过设备管理、航线规划、任务模拟、结果归档和 YOLO 图像识别，完整模拟无人船巡防业务流程。前端使用 Vue 和 Element UI 实现交互界面，后端使用 Spring Boot 和 MyBatis 完成业务逻辑、权限控制和数据持久化，AI 识别部分通过独立 FastAPI 服务接入 YOLO 模型，最终在结果页面展示识别框和置信度。
```

## 14. 当前成果

已完成内容：

- 首页总览
- 设备管理
- 航线管理
- 任务管理
- 结果管理
- 任务执行模拟
- 结果自动归档
- YOLO 识别服务
- 巡防图片库
- 菜单和权限脚本
- 截图展示版 PPT

后续可扩展方向：

- 接入真实无人船传感器数据
- 增加 WebSocket 实时轨迹推送
- 训练水面漂浮物专用 YOLO 模型
- 增加电子围栏、异常告警和统计报表
- 增加仿真回放录像导出
