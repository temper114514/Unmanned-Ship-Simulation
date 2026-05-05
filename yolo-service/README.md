# 无人船虚拟仿真系统 - 本地 YOLO 识别服务

本目录是无人船虚拟仿真系统中“巡防结果 AI 识别”功能的本地 Python 服务。

在系统结果管理页点击“YOLO识别”时，RuoYi 后端会把巡防图片以 `multipart/form-data` 方式发送到本服务的 `/detect` 接口。本服务使用 Ultralytics YOLO 模型完成目标检测，并返回目标标签、置信度和框选位置。前端再根据返回结果，在巡防图片上叠加识别框。

## 1. 功能定位

本服务只负责图像识别，不负责用户登录、权限、结果保存或页面展示。

系统中的完整调用链路如下：

```text
结果管理页面
  -> /system/result/{resultId}/ai-scan
  -> RuoYi 后端读取上传图片或本地巡防图片库
  -> POST http://127.0.0.1:8008/detect
  -> YOLO 返回 boxes
  -> 后端写回 patrol_result.ai_recognition_json
  -> 前端展示图片框选结果
```

## 2. 目录说明

```text
yolo-service/
  app.py              # FastAPI 服务入口，提供 /health 和 /detect
  requirements.txt    # Python 依赖
  start-yolo.ps1      # PowerShell 启动脚本
  yolo11n.pt          # 默认 YOLO 模型文件
```

## 3. 安装依赖

推荐在项目根目录下进入 `yolo-service` 后执行：

```powershell
cd D:\IT\Project2026.4.16\RuoYi-Vue\yolo-service
python -m pip install -r requirements.txt
```

如需使用独立虚拟环境：

```powershell
cd D:\IT\Project2026.4.16\RuoYi-Vue\yolo-service
python -m venv .venv
.\.venv\Scripts\python -m pip install -r requirements.txt
```

依赖主要包括：

```text
fastapi
uvicorn
ultralytics
pillow
python-multipart
```

## 4. 启动服务

方式一：直接启动。

```powershell
cd D:\IT\Project2026.4.16\RuoYi-Vue\yolo-service
python -m uvicorn app:app --host 127.0.0.1 --port 8008
```

方式二：使用脚本启动。

```powershell
cd D:\IT\Project2026.4.16\RuoYi-Vue\yolo-service
.\start-yolo.ps1
```

如果使用虚拟环境：

```powershell
cd D:\IT\Project2026.4.16\RuoYi-Vue\yolo-service
.\.venv\Scripts\python -m uvicorn app:app --host 127.0.0.1 --port 8008
```

启动成功后，控制台会显示类似信息：

```text
Uvicorn running on http://127.0.0.1:8008
Application startup complete.
```

## 5. 健康检查

启动后执行：

```powershell
Invoke-RestMethod http://127.0.0.1:8008/health
```

正常返回示例：

```json
{
  "status": "ok",
  "model": "yolo11n.pt"
}
```

## 6. 识别接口

接口地址：

```text
POST http://127.0.0.1:8008/detect
```

请求格式：

```text
multipart/form-data
file: 图片文件
```

PowerShell 测试示例：

```powershell
curl.exe -X POST http://127.0.0.1:8008/detect `
  -F "file=@..\uploadPath\patrol-library\default\boat.png"
```

返回字段说明：

```json
{
  "model": "yolo11n.pt",
  "imageWidth": 1138,
  "imageHeight": 584,
  "boxes": [
    {
      "label": "boat",
      "score": 0.92,
      "x": 18.25,
      "y": 35.10,
      "width": 28.40,
      "height": 20.30
    }
  ],
  "generatedAt": "2026-04-29T02:00:00+00:00"
}
```

其中 `x`、`y`、`width`、`height` 均为百分比坐标，前端可以直接按百分比叠加框选区域。

## 7. 模型配置

默认模型：

```text
yolo11n.pt
```

如需替换为自己训练的模型，例如水面漂浮物识别模型：

```powershell
$env:YOLO_MODEL_PATH="D:\models\best.pt"
python -m uvicorn app:app --host 127.0.0.1 --port 8008
```

可选环境变量：

```text
YOLO_MODEL_PATH   模型路径，默认 yolo11n.pt
YOLO_CONF         置信度阈值，默认 0.25
YOLO_IMGSZ        推理图片尺寸，默认 640
```

示例：

```powershell
$env:YOLO_CONF="0.35"
$env:YOLO_IMGSZ="640"
python -m uvicorn app:app --host 127.0.0.1 --port 8008
```

## 8. 与 RuoYi 后端的配置

后端配置位于：

```text
ruoyi-admin/src/main/resources/application.yml
```

相关配置：

```yaml
patrol:
  ai:
    yolo:
      url: http://127.0.0.1:8008/detect
      timeout: 60000
    image-library:
      path:
```

`patrol.ai.yolo.url` 必须和本服务启动地址保持一致。

## 9. 巡防图片库

当结果管理页点击“YOLO识别”且没有手动上传图片时，后端会从本地巡防图片库中自动选择图片。

默认图片库根目录：

```text
{项目启动目录}/uploadPath/patrol-library
```

当前项目中可直接使用：

```text
D:\IT\Project2026.4.16\RuoYi-Vue\uploadPath\patrol-library\default\boat.png
```

图片查找优先级：

```text
patrol-library/
  tasks/{taskId}/      # 最高优先级：指定任务图片
  routes/{routeId}/    # 第二优先级：指定航线图片
  default/             # 兜底图片
```

支持格式：

```text
jpg, jpeg, png, bmp, gif
```

示例：

```text
uploadPath/patrol-library/default/boat.png
uploadPath/patrol-library/routes/2/lake-01.jpg
uploadPath/patrol-library/tasks/12/task-12-01.png
```

如需指定其他图片库路径，可在 `application.yml` 中配置：

```yaml
patrol:
  ai:
    image-library:
      path: D:/your/patrol/images
```

## 10. 常见问题

### 10.1 访问 `/detect` 返回 422

原因：`/detect` 是 POST 文件上传接口，不能直接在浏览器地址栏打开。

解决：用结果管理页触发，或使用 `curl.exe -F "file=@图片路径"` 测试。

### 10.2 后端提示“本地YOLO识别服务不可用”

可能原因：

- `yolo-service` 没有启动
- 端口不是 `8008`
- `application.yml` 中 `patrol.ai.yolo.url` 配置错误
- Python 依赖未安装完整

解决：

```powershell
cd D:\IT\Project2026.4.16\RuoYi-Vue\yolo-service
python -m uvicorn app:app --host 127.0.0.1 --port 8008
Invoke-RestMethod http://127.0.0.1:8008/health
```

### 10.3 提示“图片库暂无可用巡防图片”

原因：后端没有找到可识别图片。

解决：至少放一张图片到：

```text
uploadPath/patrol-library/default/
```

例如：

```text
uploadPath/patrol-library/default/boat.png
```

### 10.4 第一次启动或第一次识别较慢

原因：YOLO 模型加载和首次推理需要初始化。

解决：答辩前提前启动服务并先调用一次 `/health` 或做一次识别预热。

### 10.5 识别结果不是“漂浮物”

当前默认模型 `yolo11n.pt` 是通用目标检测模型，适合演示识别流程。若要准确识别水面漂浮物、油污等目标，需要使用专门训练的数据集，并通过 `YOLO_MODEL_PATH` 指向训练后的 `best.pt`。
