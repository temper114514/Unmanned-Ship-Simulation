import os
from datetime import datetime, timezone
from io import BytesIO

from fastapi import FastAPI, File, HTTPException, UploadFile
from PIL import Image
from ultralytics import YOLO


MODEL_PATH = os.getenv("YOLO_MODEL_PATH", "yolo11n.pt")
CONFIDENCE = float(os.getenv("YOLO_CONF", "0.25"))
IMAGE_SIZE = int(os.getenv("YOLO_IMGSZ", "640"))

app = FastAPI(title="RuoYi Patrol YOLO Service")
model = YOLO(MODEL_PATH)


@app.get("/health")
def health():
    return {"status": "ok", "model": MODEL_PATH}


@app.post("/detect")
async def detect(file: UploadFile = File(...)):
    image_bytes = await file.read()
    if not image_bytes:
        raise HTTPException(status_code=400, detail="empty image")

    try:
        image = Image.open(BytesIO(image_bytes)).convert("RGB")
    except Exception as exc:
        raise HTTPException(status_code=400, detail="invalid image") from exc

    width, height = image.size
    results = model.predict(image, conf=CONFIDENCE, imgsz=IMAGE_SIZE, verbose=False)
    boxes = []
    names = results[0].names
    for box in results[0].boxes:
        x1, y1, x2, y2 = box.xyxy[0].tolist()
        cls_id = int(box.cls[0].item())
        score = float(box.conf[0].item())
        boxes.append(
            {
                "label": names.get(cls_id, str(cls_id)),
                "score": round(score, 4),
                "x": round(x1 / width * 100, 2),
                "y": round(y1 / height * 100, 2),
                "width": round((x2 - x1) / width * 100, 2),
                "height": round((y2 - y1) / height * 100, 2),
            }
        )

    return {
        "model": MODEL_PATH,
        "imageWidth": width,
        "imageHeight": height,
        "boxes": boxes,
        "generatedAt": datetime.now(timezone.utc).isoformat(),
    }
