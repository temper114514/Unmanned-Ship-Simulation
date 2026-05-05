from pathlib import Path

from PIL import Image
from pptx import Presentation
from pptx.enum.shapes import MSO_CONNECTOR, MSO_SHAPE
from pptx.enum.text import MSO_ANCHOR, PP_ALIGN
from pptx.util import Inches, Pt
from pptx.dml.color import RGBColor


ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "无人船虚拟仿真系统_截图展示版PPT.pptx"
SHOT_DIR = ROOT / "artifacts" / "ppt-screenshots"
PICTURE_DIR = ROOT / "artifacts" / "ppt-pictures"
BOAT_IMAGE = ROOT / "uploadPath" / "patrol-library" / "default" / "boat.png"

W, H = Inches(13.333), Inches(7.5)

COLORS = {
    "navy": "0B2F4D",
    "blue": "0B5394",
    "cyan": "118AB2",
    "teal": "1BAE91",
    "green": "2FA46F",
    "orange": "F29F05",
    "red": "D9534F",
    "ink": "16324F",
    "muted": "6A7B8C",
    "line": "D9E2EC",
    "light": "F5F7FA",
    "panel": "FFFFFF",
    "soft_blue": "EAF4FB",
    "soft_teal": "E9F8F5",
    "soft_orange": "FFF5E5",
    "soft_red": "FDEEEE",
    "soft_gray": "EEF3F7",
    "white": "FFFFFF",
}


SCREENSHOTS = [
    {
        "slide": 5,
        "need": "必截",
        "file": "01_home_overview.png",
        "title": "首页总览",
        "route": "/index",
        "capture": "统计卡片、任务状态分布、设备运行态势、最近任务/结果列表",
        "tips": "用于开场说明系统不是单页面，而是完整后台管理系统。",
    },
    {
        "slide": 6,
        "need": "必截",
        "file": "02_device_list_detail.png",
        "title": "设备管理",
        "route": "/patrol/device",
        "capture": "设备列表、状态标签、查询条件；可打开“设备详情”弹窗一起截",
        "tips": "重点展示设备状态模拟和历史任务关联。",
    },
    {
        "slide": 7,
        "need": "必截",
        "file": "03_route_editor.png",
        "title": "航线规划",
        "route": "/patrol/route",
        "capture": "点击新增或修改，截地图/仿真画布、点位连线、右侧航线表单",
        "tips": "这是无人船虚拟仿真的视觉重点，尽量截大一点。",
    },
    {
        "slide": 8,
        "need": "必截",
        "file": "04_task_create.png",
        "title": "任务创建",
        "route": "/patrol/task",
        "capture": "点击新增，截任务表单、设备选择、航线选择、航线预览",
        "tips": "说明任务把设备与航线绑定，并保存快照。",
    },
    {
        "slide": 9,
        "need": "必截",
        "file": "05_task_simulation.png",
        "title": "任务执行模拟",
        "route": "/patrol/task",
        "capture": "任务开始后点“执行模拟”，截进度条、滑块、剩余时间、地图船位",
        "tips": "这是“虚拟仿真”的第二个视觉重点。",
    },
    {
        "slide": 10,
        "need": "可选",
        "file": "06_task_detail_log.png",
        "title": "任务详情与状态日志",
        "route": "/patrol/task",
        "capture": "点任务名称或详情，截任务基础信息、绑定设备航线、状态变更记录",
        "tips": "如果时间不够，可用第 9 页代替这页。",
    },
    {
        "slide": 11,
        "need": "必截",
        "file": "07_result_detail.png",
        "title": "巡防结果详情",
        "route": "/patrol/result",
        "capture": "打开结果详情，截航线回显、结果信息、巡防概述、发现情况、处理情况",
        "tips": "说明任务完成后自动归档，不需要手工录入。",
    },
    {
        "slide": 12,
        "need": "必截",
        "file": "08_yolo_scan.png",
        "title": "YOLO识别结果",
        "route": "/patrol/result",
        "capture": "在结果详情里点击“YOLO识别”，截图片框选和识别列表",
        "tips": "如果 YOLO 服务不稳定，至少保留图片框选示例图。",
    },
    {
        "slide": 13,
        "need": "可选",
        "file": "09_permission_log_export.png",
        "title": "权限/日志/导出",
        "route": "/system/user、/monitor/operlog、/patrol/result",
        "capture": "任选其一：用户权限、操作日志、结果导出 Excel",
        "tips": "用于补充系统完整度，不是主流程必需。",
    },
]


def rgb(hex_color):
    value = hex_color.strip("#")
    return RGBColor(int(value[:2], 16), int(value[2:4], 16), int(value[4:], 16))


def fill(shape, color, transparency=0):
    shape.fill.solid()
    shape.fill.fore_color.rgb = rgb(color)
    shape.fill.transparency = transparency


def line(shape, color, width=0.75, transparency=0):
    shape.line.color.rgb = rgb(color)
    shape.line.width = Pt(width)
    shape.line.transparency = transparency


def font(run, size=16, color="ink", bold=False):
    run.font.name = "Microsoft YaHei"
    run.font.size = Pt(size)
    run.font.bold = bold
    run.font.color.rgb = rgb(COLORS[color] if color in COLORS else color)


def text(slide, x, y, w, h, value, size=16, color="ink", bold=False, align=PP_ALIGN.LEFT, valign=MSO_ANCHOR.TOP):
    box = slide.shapes.add_textbox(x, y, w, h)
    tf = box.text_frame
    tf.clear()
    tf.word_wrap = True
    tf.margin_left = Inches(0.04)
    tf.margin_right = Inches(0.04)
    tf.margin_top = Inches(0.02)
    tf.margin_bottom = Inches(0.02)
    tf.vertical_anchor = valign
    for idx, part in enumerate(str(value).split("\n")):
        p = tf.paragraphs[0] if idx == 0 else tf.add_paragraph()
        p.alignment = align
        p.line_spacing = 1.08
        r = p.add_run()
        r.text = part
        font(r, size, color, bold)
    return box


def bullets(slide, x, y, w, h, items, size=15, color="ink", accent="teal"):
    box = slide.shapes.add_textbox(x, y, w, h)
    tf = box.text_frame
    tf.clear()
    tf.word_wrap = True
    tf.margin_left = Inches(0.08)
    tf.margin_right = Inches(0.04)
    tf.margin_top = Inches(0.02)
    tf.margin_bottom = Inches(0.02)
    for idx, item in enumerate(items):
        p = tf.paragraphs[0] if idx == 0 else tf.add_paragraph()
        p.space_after = Pt(4)
        marker = p.add_run()
        marker.text = "●  "
        font(marker, size - 1, accent, True)
        r = p.add_run()
        r.text = item
        font(r, size, color, False)
    return box


def bg(slide, color="light"):
    slide.background.fill.solid()
    slide.background.fill.fore_color.rgb = rgb(COLORS[color])


def header(slide, title, page):
    text(slide, Inches(0.55), Inches(0.24), Inches(8.6), Inches(0.34), title, 15, "blue", True)
    text(slide, Inches(11.75), Inches(0.25), Inches(1.05), Inches(0.28), f"{page:02d}", 11, "muted", False, PP_ALIGN.RIGHT)
    bar = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(0.55), Inches(0.68), Inches(12.25), Inches(0.015))
    fill(bar, COLORS["line"])
    line(bar, COLORS["line"], 0)


def chip(slide, x, y, label, color="teal", width=1.15):
    c = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, x, y, Inches(width), Inches(0.34))
    fill_color = COLORS["soft_teal"] if color == "teal" else COLORS["soft_orange"] if color == "orange" else COLORS["soft_red"] if color == "red" else COLORS["soft_blue"]
    fill(c, fill_color)
    line(c, fill_color, 0)
    c.adjustments[0] = 0.3
    text(slide, x, y + Inches(0.045), Inches(width), Inches(0.22), label, 10.5, color, True, PP_ALIGN.CENTER)
    return c


def card(slide, x, y, w, h, title, body=None, accent="blue", soft=False):
    s = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, x, y, w, h)
    fill(s, COLORS["soft_blue"] if soft else COLORS["panel"])
    line(s, COLORS["line"], 0.9)
    s.adjustments[0] = 0.06
    bar = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, x, y, Inches(0.08), h)
    fill(bar, COLORS[accent])
    line(bar, COLORS[accent], 0)
    text(slide, x + Inches(0.2), y + Inches(0.16), w - Inches(0.35), Inches(0.28), title, 17, "ink", True)
    if body:
        if isinstance(body, list):
            bullets(slide, x + Inches(0.18), y + Inches(0.58), w - Inches(0.34), h - Inches(0.66), body, 13.5, "muted", accent)
        else:
            text(slide, x + Inches(0.22), y + Inches(0.6), w - Inches(0.38), h - Inches(0.68), body, 13.5, "muted")
    return s


def arrow(slide, x1, y1, x2, y2, color="blue", width=1.5):
    a = slide.shapes.add_connector(MSO_CONNECTOR.STRAIGHT, x1, y1, x2, y2)
    a.line.color.rgb = rgb(COLORS[color] if color in COLORS else color)
    a.line.width = Pt(width)
    a.line.end_arrowhead = True
    return a


def screenshot_path(file_name):
    picture_path = PICTURE_DIR / file_name
    if picture_path.exists():
        return picture_path
    p = SHOT_DIR / file_name
    return p if p.exists() else None


def fit_picture(slide, path, x, y, w, h):
    if not path or not Path(path).exists():
        return False
    with Image.open(path) as img:
        iw, ih = img.size
    scale = min(float(w) / iw, float(h) / ih)
    pw, ph = int(iw * scale), int(ih * scale)
    px = x + int((w - pw) / 2)
    py = y + int((h - ph) / 2)
    slide.shapes.add_picture(str(path), px, py, width=pw, height=ph)
    return True


def placeholder(slide, x, y, w, h, shot, large=True):
    frame = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, x, y, w, h)
    fill(frame, COLORS["soft_gray"])
    line(frame, COLORS["blue"], 1.3)
    frame.adjustments[0] = 0.025
    pic = screenshot_path(shot["file"])
    if pic and fit_picture(slide, pic, x + Inches(0.08), y + Inches(0.08), w - Inches(0.16), h - Inches(0.16)):
        return frame
    chip(slide, x + Inches(0.26), y + Inches(0.24), shot["need"], "red" if shot["need"] == "必截" else "orange", 0.72)
    text(slide, x + Inches(0.26), y + Inches(0.72), w - Inches(0.52), Inches(0.42), f"截图：{shot['file']}", 20 if large else 16, "ink", True, PP_ALIGN.CENTER)
    text(slide, x + Inches(0.42), y + Inches(1.32), w - Inches(0.84), Inches(0.52), f"页面：{shot['route']}", 14, "blue", True, PP_ALIGN.CENTER)
    text(slide, x + Inches(0.55), y + Inches(1.96), w - Inches(1.1), h - Inches(2.38), f"截取内容：{shot['capture']}", 14, "muted", False, PP_ALIGN.CENTER)
    text(slide, x + Inches(0.42), y + h - Inches(0.54), w - Inches(0.84), Inches(0.24), "把截图放到 artifacts/ppt-screenshots 后重新运行脚本，可自动嵌入", 11, "muted", False, PP_ALIGN.CENTER)
    return frame


def screenshot_slide(prs, page, shot, points, say):
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    bg(slide)
    header(slide, shot["title"], page)
    chip(slide, Inches(0.72), Inches(1.0), shot["need"], "red" if shot["need"] == "必截" else "orange", 0.72)
    text(slide, Inches(1.55), Inches(0.96), Inches(4.6), Inches(0.42), f"截图文件：{shot['file']}", 14, "blue", True)
    placeholder(slide, Inches(0.72), Inches(1.52), Inches(8.25), Inches(5.2), shot)
    card(slide, Inches(9.25), Inches(1.52), Inches(3.35), Inches(1.65), "这一页讲什么", points, "teal")
    card(slide, Inches(9.25), Inches(3.48), Inches(3.35), Inches(1.55), "推荐话术", say, "blue")
    card(slide, Inches(9.25), Inches(5.35), Inches(3.35), Inches(1.37), "截图提示", [shot["capture"], shot["tips"]], "orange")


def title_slide(prs):
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    bg(slide, "navy")
    wave = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, 0, Inches(4.85), W, Inches(2.65))
    fill(wave, "0E6B8F", 8)
    line(wave, "0E6B8F", 0)
    chip(slide, Inches(0.78), Inches(0.75), "截图展示版", "teal", 1.2)
    text(slide, Inches(0.78), Inches(1.42), Inches(8.7), Inches(0.85), "无人船虚拟仿真系统", 40, "white", True)
    text(slide, Inches(0.82), Inches(2.42), Inches(8.6), Inches(0.7), "课堂无法本地运行时使用：以系统截图串联需求、设计、实现与成果", 20, "soft_blue")
    text(slide, Inches(0.82), Inches(6.55), Inches(8.7), Inches(0.34), "RuoYi-Vue 二次开发 / Spring Boot + Vue + MyBatis + FastAPI YOLO", 13, "soft_blue")
    # Static hero visual.
    board = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, Inches(8.15), Inches(1.15), Inches(4.1), Inches(3.3))
    fill(board, "F7FBFF")
    line(board, "2BA3C7", 1.2)
    board.adjustments[0] = 0.06
    pts = [(8.62, 3.72), (9.18, 2.7), (9.98, 3.08), (10.65, 2.16), (11.38, 2.85)]
    for i in range(len(pts) - 1):
        arrow(slide, Inches(pts[i][0]), Inches(pts[i][1]), Inches(pts[i + 1][0]), Inches(pts[i + 1][1]), "cyan", 2.1)
    for idx, (px, py) in enumerate(pts, 1):
        p = slide.shapes.add_shape(MSO_SHAPE.OVAL, Inches(px - 0.11), Inches(py - 0.11), Inches(0.22), Inches(0.22))
        fill(p, COLORS["teal"])
        line(p, COLORS["white"], 1)
        text(slide, Inches(px - 0.18), Inches(py + 0.14), Inches(0.36), Inches(0.2), f"P{idx}", 8, "muted", False, PP_ALIGN.CENTER)
    text(slide, Inches(8.38), Inches(1.44), Inches(3.55), Inches(0.34), "截图讲解路线", 17, "ink", True, PP_ALIGN.CENTER)
    text(slide, Inches(8.42), Inches(4.0), Inches(3.48), Inches(0.28), "首页 → 设备 → 航线 → 任务 → 结果 → AI", 12, "muted", False, PP_ALIGN.CENTER)


def strategy_slide(prs):
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    bg(slide)
    header(slide, "课堂展示策略", 2)
    text(slide, Inches(0.74), Inches(1.05), Inches(7.0), Inches(0.5), "无法现场运行时，PPT 要承担“演示路径”的工作", 27, "ink", True)
    text(slide, Inches(0.78), Inches(1.78), Inches(7.0), Inches(0.74), "这版 PPT 按业务闭环重新排版，每个核心功能都对应一张截图，讲解时按照截图顺序走，不需要现场启动后端、前端、数据库或 YOLO 服务。", 16, "muted")
    card(slide, Inches(0.8), Inches(3.0), Inches(3.55), Inches(1.42), "讲需求", ["项目定位：高校虚拟仿真展示", "边界：不接真船，只做流程模拟", "目标：闭环、可讲、可验收"], "blue")
    card(slide, Inches(4.88), Inches(3.0), Inches(3.55), Inches(1.42), "讲实现", ["RuoYi-Vue 改造成巡防业务系统", "前后端分离 + 权限 + 日志", "地图组件和 YOLO 服务拓展"], "teal")
    card(slide, Inches(8.96), Inches(3.0), Inches(3.55), Inches(1.42), "讲截图", ["用截图证明页面存在", "用截图串联操作流程", "用截图展示 AI 和结果归档"], "orange")
    card(slide, Inches(1.1), Inches(5.22), Inches(10.95), Inches(0.92), "建议讲法",
         "先用第 3-4 页说明系统结构和流程，再从第 5 页开始按截图讲功能。每张功能截图控制在 40-60 秒，整套展示约 8-10 分钟。", "green")


def architecture_slide(prs):
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    bg(slide)
    header(slide, "系统架构与项目依据", 3)
    nodes = [
        ("Vue 前端", "Element UI 页面\nSimMapEditor 地图组件\nAxios 调用接口", "blue"),
        ("Spring Boot 后端", "Controller / Service / Mapper\n权限、日志、业务校验\n结果导出", "teal"),
        ("MySQL 数据库", "patrol_device\npatrol_route\npatrol_task\npatrol_result", "orange"),
        ("本地 YOLO 服务", "FastAPI /detect\nYOLO11n 模型\n识别框写回结果", "red"),
    ]
    for i, (name, desc, accent) in enumerate(nodes):
        x = Inches(0.85 + i * 3.1)
        n = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, x, Inches(1.72), Inches(2.48), Inches(1.4))
        fill(n, COLORS["panel"])
        line(n, COLORS[accent], 1.2)
        n.adjustments[0] = 0.08
        text(slide, x + Inches(0.12), Inches(1.92), Inches(2.22), Inches(0.28), name, 17, "ink", True, PP_ALIGN.CENTER)
        text(slide, x + Inches(0.16), Inches(2.34), Inches(2.16), Inches(0.55), desc, 11.5, "muted", False, PP_ALIGN.CENTER)
        if i < 3:
            arrow(slide, x + Inches(2.56), Inches(2.42), x + Inches(3.0), Inches(2.42), "muted", 1.2)
    card(slide, Inches(0.86), Inches(4.04), Inches(3.6), Inches(1.42), "需求依据", ["《无人船虚拟仿真系统功能需求书》", "5 大模块：系统、设备、航线、任务、结果", "课堂演示定位清晰"], "blue")
    card(slide, Inches(4.88), Inches(4.04), Inches(3.6), Inches(1.42), "代码依据", ["ruoyi-ui/src/views/patrol/*", "Patrol*Controller / Service / Mapper", "yolo-service/app.py"], "teal")
    card(slide, Inches(8.9), Inches(4.04), Inches(3.6), Inches(1.42), "数据依据", ["sql/patrol_simulation.sql", "高德演示数据脚本", "uploadPath/patrol-library 图片库"], "orange")
    text(slide, Inches(0.9), Inches(6.2), Inches(11.55), Inches(0.34), "这一页不需要截图，用于告诉老师：截图背后有真实代码、真实接口、真实数据库脚本支撑。", 14, "muted", False, PP_ALIGN.CENTER)


def flow_slide(prs):
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    bg(slide)
    header(slide, "截图展示主线", 4)
    steps = [
        ("首页总览", "系统入口与统计态势", "blue"),
        ("设备管理", "无人船档案和状态", "teal"),
        ("航线规划", "地图点位与航线库", "orange"),
        ("任务创建", "绑定设备和航线", "green"),
        ("执行模拟", "进度、船位、剩余时间", "orange"),
        ("结果归档", "自动生成结果记录", "blue"),
        ("YOLO识别", "图片框选和异常发现", "red"),
    ]
    x = Inches(0.7)
    y = Inches(1.55)
    for i, (title, desc, accent) in enumerate(steps):
        box = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, x, y + Inches((i % 2) * 1.8), Inches(1.55), Inches(1.0))
        fill(box, COLORS["panel"])
        line(box, COLORS[accent], 1.1)
        box.adjustments[0] = 0.09
        text(slide, x + Inches(0.08), y + Inches((i % 2) * 1.8 + 0.16), Inches(1.39), Inches(0.24), title, 13.5, "ink", True, PP_ALIGN.CENTER)
        text(slide, x + Inches(0.1), y + Inches((i % 2) * 1.8 + 0.5), Inches(1.35), Inches(0.34), desc, 9.5, "muted", False, PP_ALIGN.CENTER)
        if i < len(steps) - 1:
            arrow(slide, x + Inches(1.62), y + Inches((i % 2) * 1.8 + 0.5), x + Inches(2.02), y + Inches(((i + 1) % 2) * 1.8 + 0.5), "muted", 1.0)
        x += Inches(1.75)
    card(slide, Inches(0.95), Inches(5.36), Inches(3.55), Inches(1.12), "讲解节奏", "每张截图先讲“用户看到什么”，再讲“后端做了什么”，最后讲“为什么能形成闭环”。", "blue")
    card(slide, Inches(4.9), Inches(5.36), Inches(3.55), Inches(1.12), "截图标准", "优先 16:9、浏览器全屏、缩放 90%-100%，避免只截小弹窗导致上下文缺失。", "teal")
    card(slide, Inches(8.86), Inches(5.36), Inches(3.55), Inches(1.12), "现场备份", "PPT 内已有截图占位说明，即使某张截图缺失，也能按文字说明继续讲。", "orange")


def yolo_slide(prs, page, shot):
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    bg(slide)
    header(slide, shot["title"], page)
    chip(slide, Inches(0.72), Inches(1.0), shot["need"], "red", 0.72)
    text(slide, Inches(1.55), Inches(0.96), Inches(4.6), Inches(0.42), f"截图文件：{shot['file']}", 14, "blue", True)
    pic = screenshot_path(shot["file"])
    if pic:
        placeholder(slide, Inches(0.72), Inches(1.52), Inches(8.25), Inches(5.2), shot)
    else:
        frame = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, Inches(0.72), Inches(1.52), Inches(8.25), Inches(5.2))
        fill(frame, COLORS["panel"])
        line(frame, COLORS["blue"], 1.1)
        frame.adjustments[0] = 0.025
        if BOAT_IMAGE.exists():
            fit_picture(slide, BOAT_IMAGE, Inches(1.0), Inches(1.85), Inches(7.65), Inches(3.75))
            box1 = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(3.85), Inches(3.02), Inches(1.42), Inches(0.72))
            box1.fill.background()
            line(box1, COLORS["red"], 2.0)
            text(slide, Inches(3.78), Inches(2.72), Inches(1.58), Inches(0.24), "目标 94%", 10, "red", True, PP_ALIGN.CENTER)
            box2 = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(5.72), Inches(3.58), Inches(1.05), Inches(0.48))
            box2.fill.background()
            line(box2, COLORS["orange"], 2.0)
            text(slide, Inches(5.55), Inches(4.08), Inches(1.38), Inches(0.24), "疑似异常 88%", 10, "orange", True, PP_ALIGN.CENTER)
        text(slide, Inches(1.02), Inches(5.92), Inches(7.58), Inches(0.32), "未放入真实截图时，本页先使用项目图片库示例图；最终建议替换为结果页 YOLO 识别截图。", 12, "muted", False, PP_ALIGN.CENTER)
    card(slide, Inches(9.25), Inches(1.52), Inches(3.35), Inches(1.65), "这一页讲什么",
         ["结果页不仅能归档文字", "还能调用本地 YOLO 服务识别图片", "识别框、标签、置信度回写并展示"], "red")
    card(slide, Inches(9.25), Inches(3.48), Inches(3.35), Inches(1.55), "推荐话术",
         "这里是结果管理的拓展亮点：系统会从本地图片库或上传图片中取图，调用 YOLO 服务，最终在前端图片上叠加识别框。", "blue")
    card(slide, Inches(9.25), Inches(5.35), Inches(3.35), Inches(1.37), "截图提示",
         [shot["capture"], "最好截到“YOLO识别结果”标题、图片、识别框和识别列表。"], "orange")


def support_slide(prs):
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    bg(slide)
    header(slide, "补充截图：权限、日志与导出", 13)
    shot = SCREENSHOTS[8]
    chip(slide, Inches(0.72), Inches(1.0), shot["need"], "orange", 0.72)
    text(slide, Inches(1.55), Inches(0.96), Inches(4.7), Inches(0.42), f"截图文件：{shot['file']}", 14, "blue", True)
    placeholder(slide, Inches(0.72), Inches(1.52), Inches(7.55), Inches(5.2), shot)
    card(slide, Inches(8.58), Inches(1.52), Inches(3.85), Inches(1.36), "可选一：权限",
         ["截用户管理/角色权限", "说明管理员和普通用户权限不同"], "blue")
    card(slide, Inches(8.58), Inches(3.12), Inches(3.85), Inches(1.36), "可选二：操作日志",
         ["截操作日志列表", "说明新增、编辑、删除、导出均可追踪"], "teal")
    card(slide, Inches(8.58), Inches(4.72), Inches(3.85), Inches(1.36), "可选三：结果导出",
         ["截结果页导出按钮或 Excel 文件", "说明结果可存档和提交"], "orange")
    text(slide, Inches(8.62), Inches(6.33), Inches(3.75), Inches(0.28), "这一页不是主流程，时间不够可以跳过。", 12.5, "muted", False, PP_ALIGN.CENTER)


def code_support_slide(prs):
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    bg(slide)
    header(slide, "代码与数据支撑", 14)
    card(slide, Inches(0.78), Inches(1.18), Inches(3.75), Inches(1.74), "前端页面",
         ["ruoyi-ui/src/views/index.vue", "views/patrol/device", "views/patrol/route", "views/patrol/task", "views/patrol/result"], "blue")
    card(slide, Inches(4.82), Inches(1.18), Inches(3.75), Inches(1.74), "地图组件",
         ["components/SimMapEditor", "支持高德地图与仿真模式", "支持点位编辑与进度回放"], "teal")
    card(slide, Inches(8.86), Inches(1.18), Inches(3.75), Inches(1.74), "后端业务",
         ["Patrol*Controller", "Patrol*ServiceImpl", "Patrol*Mapper.xml", "业务校验与状态流转"], "orange")
    card(slide, Inches(0.78), Inches(3.46), Inches(3.75), Inches(1.74), "数据库脚本",
         ["sql/patrol_simulation.sql", "patrol_simulation_amap_reset.sql", "五张 patrol_* 业务表", "巡防菜单与权限初始化"], "green")
    card(slide, Inches(4.82), Inches(3.46), Inches(3.75), Inches(1.74), "AI 服务",
         ["yolo-service/app.py", "FastAPI /health /detect", "ultralytics YOLO", "图片库 uploadPath/patrol-library"], "red")
    card(slide, Inches(8.86), Inches(3.46), Inches(3.75), Inches(1.74), "验收口径",
         ["不用真船，不做真实下发", "截图证明功能页面完整", "代码证明实现链路真实"], "blue")
    text(slide, Inches(0.84), Inches(6.18), Inches(11.55), Inches(0.46),
         "这页用于防止老师追问“只是截图吗”：截图是展示方式，项目里仍然有完整的前端页面、后端接口、数据库表和 YOLO 服务。",
         14.5, "muted", False, PP_ALIGN.CENTER)


def closing_slide(prs):
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    bg(slide, "navy")
    text(slide, Inches(0.85), Inches(0.86), Inches(8.2), Inches(0.6), "总结", 34, "white", True)
    text(slide, Inches(0.9), Inches(1.72), Inches(8.3), Inches(0.82),
         "本系统围绕无人船巡防业务，完成设备、航线、任务、结果和 AI 识别的闭环设计。课堂不能运行时，可通过截图完整展示系统能力与实现成果。",
         18, "soft_blue")
    card(slide, Inches(0.92), Inches(3.1), Inches(3.55), Inches(1.42), "业务闭环",
         ["设备建档", "航线规划", "任务模拟", "结果归档"], "teal")
    card(slide, Inches(4.9), Inches(3.1), Inches(3.55), Inches(1.42), "技术闭环",
         ["Vue 页面", "Spring Boot 接口", "MyBatis 持久化", "YOLO 服务"], "orange")
    card(slide, Inches(8.88), Inches(3.1), Inches(3.55), Inches(1.42), "展示闭环",
         ["截图证明页面", "流程图说明逻辑", "代码路径支撑实现"], "blue")
    text(slide, Inches(0.92), Inches(6.45), Inches(11.5), Inches(0.34), "无人船虚拟仿真系统 · 截图展示版", 13, "soft_blue", False, PP_ALIGN.CENTER)


def write_screenshot_readme():
    SHOT_DIR.mkdir(parents=True, exist_ok=True)
    lines = [
        "# PPT 截图清单",
        "",
        "把截图按下列文件名放到 `artifacts/ppt-pictures` 或本目录，然后重新运行：",
        "",
        "```powershell",
        "python artifacts\\create_usv_screenshot_ppt.py",
        "```",
        "",
        "截图建议：浏览器全屏，16:9，缩放 90%-100%，尽量保留左侧菜单和页面标题。",
        "",
        "| PPT页 | 必要性 | 文件名 | 页面/操作 | 截图内容 |",
        "| --- | --- | --- | --- | --- |",
    ]
    for shot in SCREENSHOTS:
        lines.append(
            f"| {shot['slide']} | {shot['need']} | `{shot['file']}` | {shot['route']} | {shot['capture']} |"
        )
    lines.append("")
    lines.append("课堂无法运行时，建议至少准备 7 张必截图：01、02、03、04、05、07、08。")
    (SHOT_DIR / "README.md").write_text("\n".join(lines), encoding="utf-8")


def build():
    write_screenshot_readme()
    prs = Presentation()
    prs.slide_width = W
    prs.slide_height = H
    title_slide(prs)
    strategy_slide(prs)
    architecture_slide(prs)
    flow_slide(prs)
    screenshot_slide(
        prs,
        5,
        SCREENSHOTS[0],
        ["展示系统首页与全局数据", "说明系统有设备、航线、任务、结果四类核心数据", "引出后续截图展示路线"],
        "这是系统首页，老师可以先看到系统规模和运行态势。这里不是单独页面，而是整个巡防仿真业务的入口。"
    )
    screenshot_slide(
        prs,
        6,
        SCREENSHOTS[1],
        ["展示无人船设备台账", "说明设备状态支持模拟", "说明设备会与历史巡防任务关联"],
        "设备管理是任务创建的前置条件。只有正常状态设备才能进入巡防任务，任务执行中设备会自动切换为任务中。"
    )
    screenshot_slide(
        prs,
        7,
        SCREENSHOTS[2],
        ["展示地图点位绘制", "说明航线保存后可复用", "说明高德地图失败时可退回仿真模式"],
        "航线规划是系统的可视化重点。用户通过点击地图生成点位，多点连线后保存为巡防航线，后续任务可直接绑定。"
    )
    screenshot_slide(
        prs,
        8,
        SCREENSHOTS[3],
        ["展示任务创建表单", "说明设备与航线绑定关系", "说明任务会复制设备和航线快照"],
        "任务创建时会选择无人船设备和巡防航线，后端会校验设备状态、航线占用和开始时间，保证演示流程不乱。"
    )
    screenshot_slide(
        prs,
        9,
        SCREENSHOTS[4],
        ["展示执行中任务的仿真效果", "说明进度、剩余时间和船位回放", "说明可自动模拟也可手动同步"],
        "这里体现虚拟仿真的核心：不用真实无人船，也能在地图上展示任务进度和船位变化，完成课堂演示。"
    )
    screenshot_slide(
        prs,
        10,
        SCREENSHOTS[5],
        ["展示任务详情完整信息", "说明状态变更记录可追溯", "补充设备、航线、任务之间的关联"],
        "任务详情页可以解释系统的可追溯性：从创建到开始、完成或取消，每一步都会有状态记录。"
    )
    screenshot_slide(
        prs,
        11,
        SCREENSHOTS[6],
        ["展示自动归档结果", "说明结果继承任务、设备、航线信息", "说明巡防概述和发现情况可维护"],
        "任务点击模拟完成后，系统会自动生成结果记录，这一页证明业务流程已经闭环。"
    )
    yolo_slide(prs, 12, SCREENSHOTS[7])
    support_slide(prs)
    code_support_slide(prs)
    closing_slide(prs)
    prs.core_properties.title = "无人船虚拟仿真系统截图展示版PPT"
    prs.core_properties.subject = "课堂无法本地运行时使用的截图展示版"
    prs.core_properties.author = "Codex"
    prs.save(OUT)
    print(OUT)
    print(SHOT_DIR / "README.md")


if __name__ == "__main__":
    build()
