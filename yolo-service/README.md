# Local YOLO Service

This service provides local object detection for the patrol result AI feature.

## Setup

```powershell
python -m venv .venv
.\.venv\Scripts\python -m pip install -r requirements.txt
```

If this Python installation cannot create a virtual environment, install into
the current Miniconda environment instead:

```powershell
python -m pip install -r requirements.txt
```

## Start

```powershell
.\.venv\Scripts\python -m uvicorn app:app --host 127.0.0.1 --port 8008
```

Or run directly with the current Python:

```powershell
.\start-yolo.ps1
```

The default model is `yolo11n.pt`. Ultralytics downloads it on first use if it is
not present locally. To use a custom model:

```powershell
$env:YOLO_MODEL_PATH="D:\path\to\best.pt"
.\.venv\Scripts\python -m uvicorn app:app --host 127.0.0.1 --port 8008
```

Health check:

```powershell
Invoke-RestMethod http://127.0.0.1:8008/health
```

## Patrol Image Library

When the result page starts YOLO recognition without selecting an image, the
RuoYi backend randomly picks one image from the local patrol image library.

Default root:

```text
D:/ruoyi/uploadPath/patrol-library
```

Folder priority:

```text
patrol-library/
  tasks/{taskId}/      # highest priority
  routes/{routeId}/    # second priority
  default/             # fallback
```

Supported image types: `jpg`, `jpeg`, `png`, `bmp`, `gif`.

Example:

```text
D:/ruoyi/uploadPath/patrol-library/default/water-01.jpg
D:/ruoyi/uploadPath/patrol-library/routes/3/route-3-01.jpg
D:/ruoyi/uploadPath/patrol-library/tasks/12/task-12-01.jpg
```

You can override the library root in `ruoyi-admin/src/main/resources/application.yml`:

```yaml
patrol:
  ai:
    image-library:
      path: D:/your/patrol/images
```
