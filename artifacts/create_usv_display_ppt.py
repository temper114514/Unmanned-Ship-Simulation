from pathlib import Path

from PIL import Image
from pptx import Presentation
from pptx.dml.color import RGBColor
from pptx.enum.shapes import MSO_CONNECTOR, MSO_SHAPE
from pptx.enum.text import MSO_ANCHOR, PP_ALIGN
from pptx.util import Inches, Pt


ROOT = Path(__file__).resolve().parents[1]
PICTURE_DIR = ROOT / "artifacts" / "ppt-pictures"
OUT = ROOT / "无人船虚拟仿真系统_展示版PPT.pptx"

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
    "white": "FFFFFF",
    "soft_blue": "EAF4FB",
    "soft_teal": "E9F8F5",
    "soft_orange": "FFF5E5",
    "soft_red": "FDEEEE",
    "soft_gray": "EEF3F7",
}


def rgb(value):
    value = value.strip("#")
    return RGBColor(int(value[:2], 16), int(value[2:4], 16), int(value[4:], 16))


def set_fill(shape, color, transparency=0):
    shape.fill.solid()
    shape.fill.fore_color.rgb = rgb(color)
    shape.fill.transparency = transparency


def set_line(shape, color, width=0.75, transparency=0):
    shape.line.color.rgb = rgb(color)
    shape.line.width = Pt(width)
    shape.line.transparency = transparency


def set_font(run, size=16, color="ink", bold=False):
    run.font.name = "Microsoft YaHei"
    run.font.size = Pt(size)
    run.font.bold = bold
    run.font.color.rgb = rgb(COLORS[color] if color in COLORS else color)


def add_text(slide, x, y, w, h, value, size=16, color="ink", bold=False,
             align=PP_ALIGN.LEFT, valign=MSO_ANCHOR.TOP):
    box = slide.shapes.add_textbox(x, y, w, h)
    tf = box.text_frame
    tf.clear()
    tf.word_wrap = True
    tf.margin_left = Inches(0.04)
    tf.margin_right = Inches(0.04)
    tf.margin_top = Inches(0.02)
    tf.margin_bottom = Inches(0.02)
    tf.vertical_anchor = valign
    for i, line in enumerate(str(value).split("\n")):
        p = tf.paragraphs[0] if i == 0 else tf.add_paragraph()
        p.alignment = align
        p.line_spacing = 1.08
        run = p.add_run()
        run.text = line
        set_font(run, size, color, bold)
    return box


def add_bullets(slide, x, y, w, h, items, size=14.5, color="ink", accent="teal"):
    box = slide.shapes.add_textbox(x, y, w, h)
    tf = box.text_frame
    tf.clear()
    tf.word_wrap = True
    tf.margin_left = Inches(0.05)
    tf.margin_right = Inches(0.04)
    tf.margin_top = Inches(0.02)
    tf.margin_bottom = Inches(0.02)
    for idx, item in enumerate(items):
        p = tf.paragraphs[0] if idx == 0 else tf.add_paragraph()
        p.space_after = Pt(4)
        dot = p.add_run()
        dot.text = "●  "
        set_font(dot, size - 1, accent, True)
        run = p.add_run()
        run.text = item
        set_font(run, size, color, False)
    return box


def add_bg(slide, color="light"):
    slide.background.fill.solid()
    slide.background.fill.fore_color.rgb = rgb(COLORS[color])


def add_header(slide, title, page):
    add_text(slide, Inches(0.55), Inches(0.24), Inches(8.8), Inches(0.34), title, 15, "blue", True)
    add_text(slide, Inches(11.7), Inches(0.25), Inches(1.1), Inches(0.28), f"{page:02d}", 11, "muted", False, PP_ALIGN.RIGHT)
    bar = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(0.55), Inches(0.68), Inches(12.25), Inches(0.015))
    set_fill(bar, COLORS["line"])
    set_line(bar, COLORS["line"], 0)


def add_card(slide, x, y, w, h, title, body=None, accent="blue", fill_color="white"):
    shape = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, x, y, w, h)
    set_fill(shape, COLORS[fill_color])
    set_line(shape, COLORS["line"], 0.8)
    shape.adjustments[0] = 0.06
    bar = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, x, y, Inches(0.08), h)
    set_fill(bar, COLORS[accent])
    set_line(bar, COLORS[accent], 0)
    add_text(slide, x + Inches(0.2), y + Inches(0.15), w - Inches(0.34), Inches(0.3), title, 17, "ink", True)
    if body:
        if isinstance(body, list):
            add_bullets(slide, x + Inches(0.2), y + Inches(0.56), w - Inches(0.36), h - Inches(0.64), body, 13.6, "muted", accent)
        else:
            add_text(slide, x + Inches(0.22), y + Inches(0.58), w - Inches(0.38), h - Inches(0.66), body, 13.8, "muted")
    return shape


def add_chip(slide, x, y, label, accent="teal", width=1.35):
    color = {"teal": "soft_teal", "orange": "soft_orange", "red": "soft_red", "blue": "soft_blue"}.get(accent, "soft_gray")
    c = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, x, y, Inches(width), Inches(0.34))
    set_fill(c, COLORS[color])
    set_line(c, COLORS[color], 0)
    c.adjustments[0] = 0.3
    add_text(slide, x, y + Inches(0.045), Inches(width), Inches(0.22), label, 10.5, accent, True, PP_ALIGN.CENTER)
    return c


def add_arrow(slide, x1, y1, x2, y2, color="muted", width=1.2):
    arrow = slide.shapes.add_connector(MSO_CONNECTOR.STRAIGHT, x1, y1, x2, y2)
    arrow.line.color.rgb = rgb(COLORS[color])
    arrow.line.width = Pt(width)
    arrow.line.end_arrowhead = True
    return arrow


def picture_path(name):
    return PICTURE_DIR / name


def fit_picture(slide, image_path, x, y, w, h, border=True):
    image_path = Path(image_path)
    if not image_path.exists():
        ph = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, x, y, w, h)
        set_fill(ph, COLORS["soft_gray"])
        set_line(ph, COLORS["line"], 1)
        ph.adjustments[0] = 0.02
        add_text(slide, x, y + h / 2 - Inches(0.2), w, Inches(0.4), image_path.name, 16, "muted", True, PP_ALIGN.CENTER)
        return False
    if border:
        bg = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, x, y, w, h)
        set_fill(bg, COLORS["white"])
        set_line(bg, COLORS["line"], 0.9)
        bg.adjustments[0] = 0.025
        pad = Inches(0.08)
        x, y, w, h = x + pad, y + pad, w - pad * 2, h - pad * 2
    with Image.open(image_path) as image:
        iw, ih = image.size
    scale = min(float(w) / iw, float(h) / ih)
    pw, ph = int(iw * scale), int(ih * scale)
    px = x + int((w - pw) / 2)
    py = y + int((h - ph) / 2)
    slide.shapes.add_picture(str(image_path), px, py, width=pw, height=ph)
    return True


def cover(prs):
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    add_bg(slide, "navy")
    panel = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, 0, Inches(4.82), W, Inches(2.68))
    set_fill(panel, "0E6B8F", 8)
    set_line(panel, "0E6B8F", 0)
    add_chip(slide, Inches(0.78), Inches(0.74), "项目展示", "teal", 1.05)
    add_text(slide, Inches(0.78), Inches(1.36), Inches(8.0), Inches(0.86), "无人船虚拟仿真系统", 40, "white", True)
    add_text(slide, Inches(0.82), Inches(2.34), Inches(7.6), Inches(0.62), "设备管理、航线规划、任务模拟、结果归档与 YOLO 图像识别", 20, "soft_blue")
    add_text(slide, Inches(0.82), Inches(6.45), Inches(7.6), Inches(0.32), "RuoYi-Vue 二次开发 · Spring Boot · Vue · MyBatis · FastAPI YOLO", 13, "soft_blue")
    fit_picture(slide, picture_path("01_home_overview.png"), Inches(8.0), Inches(1.05), Inches(4.25), Inches(3.6), True)


def project_overview(prs):
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    add_bg(slide)
    add_header(slide, "项目概览", 2)
    add_text(slide, Inches(0.75), Inches(1.05), Inches(7.6), Inches(0.46), "面向教学演示的无人船巡防虚拟仿真后台", 27, "ink", True)
    add_text(slide, Inches(0.78), Inches(1.75), Inches(7.7), Inches(0.76),
             "系统围绕无人船巡防业务建立完整闭环，不依赖真实硬件，通过信息化页面模拟设备、航线、任务和结果流转。",
             16, "muted")
    add_card(slide, Inches(0.8), Inches(3.0), Inches(3.55), Inches(1.42), "业务目标",
             ["设备台账与状态模拟", "巡防航线可视化规划", "任务执行过程仿真", "结果归档与 AI 识别"], "blue")
    add_card(slide, Inches(4.88), Inches(3.0), Inches(3.55), Inches(1.42), "技术基础",
             ["RuoYi-Vue 前后端分离", "Spring Boot + MyBatis", "Vue + Element UI", "FastAPI + YOLO"], "teal")
    add_card(slide, Inches(8.96), Inches(3.0), Inches(3.55), Inches(1.42), "展示成果",
             ["核心页面完整", "业务流程闭环", "权限与日志可追溯", "支持截图静态展示"], "orange")
    add_card(slide, Inches(1.05), Inches(5.28), Inches(10.95), Inches(0.86),
             "系统边界", "本项目为虚拟仿真与信息管理系统，不连接真实无人船，不进行真实航线下发和真实航行控制。", "red")


def architecture(prs):
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    add_bg(slide)
    add_header(slide, "系统架构", 3)
    layers = [
        ("展示层", "Vue 2 / Element UI\n首页、设备、航线、任务、结果页面", "blue"),
        ("业务层", "Spring Boot\nController / Service / 权限 / 日志", "teal"),
        ("数据层", "MySQL / Redis\npatrol_* 业务表 / 系统基础表", "orange"),
        ("AI 服务", "FastAPI YOLO\n/detect 目标检测接口", "red"),
    ]
    x = Inches(0.85)
    for idx, (title, desc, accent) in enumerate(layers):
        node = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, x, Inches(1.82), Inches(2.65), Inches(1.45))
        set_fill(node, COLORS["white"])
        set_line(node, COLORS[accent], 1.2)
        node.adjustments[0] = 0.08
        add_text(slide, x + Inches(0.12), Inches(2.03), Inches(2.42), Inches(0.3), title, 18, "ink", True, PP_ALIGN.CENTER)
        add_text(slide, x + Inches(0.16), Inches(2.45), Inches(2.34), Inches(0.54), desc, 11.8, "muted", False, PP_ALIGN.CENTER)
        if idx < len(layers) - 1:
            add_arrow(slide, x + Inches(2.75), Inches(2.55), x + Inches(3.05), Inches(2.55), "muted", 1.2)
        x += Inches(3.05)
    add_card(slide, Inches(0.9), Inches(4.2), Inches(3.5), Inches(1.42), "前端核心文件",
             ["views/index.vue", "views/patrol/*", "components/SimMapEditor"], "blue")
    add_card(slide, Inches(4.92), Inches(4.2), Inches(3.5), Inches(1.42), "后端核心文件",
             ["Patrol*Controller", "Patrol*ServiceImpl", "Patrol*Mapper.xml"], "teal")
    add_card(slide, Inches(8.94), Inches(4.2), Inches(3.5), Inches(1.42), "数据与识别",
             ["sql/patrol_simulation.sql", "uploadPath/patrol-library", "yolo-service/app.py"], "orange")


def flow(prs):
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    add_bg(slide)
    add_header(slide, "业务闭环", 4)
    steps = [
        ("设备管理", "录入无人船档案\n维护设备状态", "blue"),
        ("航线规划", "地图点位绘制\n保存巡防航线", "teal"),
        ("任务创建", "绑定设备与航线\n生成任务快照", "orange"),
        ("执行模拟", "进度更新\n船位回放", "green"),
        ("结果归档", "自动生成结果\n维护巡防记录", "blue"),
        ("YOLO识别", "图片目标检测\n框选展示", "red"),
    ]
    y = Inches(1.7)
    for i, (title, desc, accent) in enumerate(steps):
        x = Inches(0.55 + i * 2.08)
        circle = slide.shapes.add_shape(MSO_SHAPE.OVAL, x + Inches(0.55), y, Inches(0.62), Inches(0.62))
        set_fill(circle, COLORS[accent])
        set_line(circle, COLORS[accent], 0)
        add_text(slide, x + Inches(0.55), y + Inches(0.09), Inches(0.62), Inches(0.26), str(i + 1), 18, "white", True, PP_ALIGN.CENTER)
        add_text(slide, x, y + Inches(0.88), Inches(1.72), Inches(0.3), title, 16, "ink", True, PP_ALIGN.CENTER)
        add_text(slide, x, y + Inches(1.28), Inches(1.72), Inches(0.58), desc, 11.5, "muted", False, PP_ALIGN.CENTER)
        if i < len(steps) - 1:
            add_arrow(slide, x + Inches(1.32), y + Inches(0.31), x + Inches(2.0), y + Inches(0.31), "muted", 1.2)
    add_card(slide, Inches(0.82), Inches(4.52), Inches(3.6), Inches(1.38), "核心数据链路",
             ["设备与航线进入任务", "任务保存设备和航线快照", "完成后自动生成结果"], "blue")
    add_card(slide, Inches(4.86), Inches(4.52), Inches(3.6), Inches(1.38), "核心状态链路",
             ["待执行", "执行中", "已完成", "已取消"], "orange")
    add_card(slide, Inches(8.9), Inches(4.52), Inches(3.6), Inches(1.38), "核心展示链路",
             ["地图航线", "进度回放", "结果详情", "AI 框选"], "teal")


def screenshot_slide(prs, page, title, image_name, points, accent="blue"):
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    add_bg(slide)
    add_header(slide, title, page)
    fit_picture(slide, picture_path(image_name), Inches(0.62), Inches(1.08), Inches(8.55), Inches(5.92), True)
    add_card(slide, Inches(9.45), Inches(1.1), Inches(3.0), Inches(1.05), "页面定位", points[0], accent)
    add_card(slide, Inches(9.45), Inches(2.5), Inches(3.0), Inches(2.0), "展示内容", points[1], "teal")
    add_card(slide, Inches(9.45), Inches(4.85), Inches(3.0), Inches(1.58), "实现支撑", points[2], "orange")


def data_model(prs):
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    add_bg(slide)
    add_header(slide, "数据模型与权限支撑", 13)
    tables = [
        ("patrol_device", "无人船设备表", "blue"),
        ("patrol_route", "巡防航线表", "teal"),
        ("patrol_task", "巡防任务表", "orange"),
        ("patrol_task_log", "状态流转日志表", "green"),
        ("patrol_result", "巡防结果表", "red"),
    ]
    coords = [(0.8, 1.45), (0.8, 4.05), (4.55, 2.75), (8.35, 1.45), (8.35, 4.05)]
    for (name, desc, accent), (x, y) in zip(tables, coords):
        node = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, Inches(x), Inches(y), Inches(3.0), Inches(1.12))
        set_fill(node, COLORS["white"])
        set_line(node, COLORS[accent], 1.15)
        node.adjustments[0] = 0.08
        add_text(slide, Inches(x + 0.12), Inches(y + 0.2), Inches(2.76), Inches(0.24), name, 16, "ink", True, PP_ALIGN.CENTER)
        add_text(slide, Inches(x + 0.12), Inches(y + 0.58), Inches(2.76), Inches(0.24), desc, 12.5, "muted", False, PP_ALIGN.CENTER)
    add_arrow(slide, Inches(3.86), Inches(2.0), Inches(4.52), Inches(3.08), "blue")
    add_arrow(slide, Inches(3.86), Inches(4.62), Inches(4.52), Inches(3.75), "teal")
    add_arrow(slide, Inches(7.56), Inches(3.15), Inches(8.28), Inches(2.0), "green")
    add_arrow(slide, Inches(7.56), Inches(3.75), Inches(8.28), Inches(4.62), "red")
    add_card(slide, Inches(0.9), Inches(6.02), Inches(5.5), Inches(0.78), "菜单权限",
             "管理员拥有新增、编辑、删除、导出权限；普通用户以查看权限为主。", "blue")
    add_card(slide, Inches(6.88), Inches(6.02), Inches(5.5), Inches(0.78), "操作审计",
             "关键业务操作通过系统日志和任务状态日志保留操作痕迹。", "teal")


def closing(prs):
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    add_bg(slide, "navy")
    add_text(slide, Inches(0.82), Inches(0.88), Inches(8.2), Inches(0.62), "项目成果", 34, "white", True)
    add_text(slide, Inches(0.88), Inches(1.72), Inches(8.5), Inches(0.75),
             "系统完成无人船巡防从基础数据维护到任务模拟、结果归档和 AI 识别展示的完整流程。",
             18, "soft_blue")
    add_card(slide, Inches(0.92), Inches(3.08), Inches(3.55), Inches(1.42), "业务完整",
             ["设备、航线、任务、结果闭环", "任务状态和设备状态联动", "结果自动生成"], "teal")
    add_card(slide, Inches(4.9), Inches(3.08), Inches(3.55), Inches(1.42), "技术完整",
             ["前后端分离", "数据库与权限脚本", "本地 YOLO 服务"], "orange")
    add_card(slide, Inches(8.88), Inches(3.08), Inches(3.55), Inches(1.42), "展示完整",
             ["核心页面截图", "流程图与架构图", "AI 识别效果图"], "blue")
    add_text(slide, Inches(0.92), Inches(6.42), Inches(11.5), Inches(0.34), "无人船虚拟仿真系统 · RuoYi-Vue 二次开发", 13, "soft_blue", False, PP_ALIGN.CENTER)


def build():
    prs = Presentation()
    prs.slide_width = W
    prs.slide_height = H
    cover(prs)
    project_overview(prs)
    architecture(prs)
    flow(prs)
    screenshot_slide(prs, 5, "首页总览", "01_home_overview.png", [
        "系统运行态势入口",
        ["设备、航线、任务、结果核心指标", "任务状态分布", "设备运行态势", "最近任务与最近结果"],
        ["接口：/system/overview", "页面：views/index.vue", "服务：PatrolOverviewServiceImpl"]
    ], "blue")
    screenshot_slide(prs, 6, "无人船设备管理", "02_device_list_detail.png", [
        "无人船基础档案维护",
        ["设备编号、名称、型号、续航、摄像头参数", "正常、维修中、离线、任务中、已报废", "设备详情与历史任务关联"],
        ["patrol_device 表", "PatrolDeviceController", "PatrolDeviceServiceImpl"]
    ], "teal")
    screenshot_slide(prs, 7, "巡防航线规划", "03_route_editor.png", [
        "巡防路线可视化编辑",
        ["地图点位绘制", "多点连线形成航线", "点位列表与坐标编辑", "航线时长、高度、备注维护"],
        ["SimMapEditor 组件", "高德地图 / 仿真模式", "patrol_route 表"]
    ], "orange")
    screenshot_slide(prs, 8, "巡防任务创建", "04_task_create.png", [
        "设备与航线绑定入口",
        ["任务名称、执行人、开始时间", "选择无人船设备", "选择巡防航线", "任务创建时保存快照"],
        ["设备状态校验", "航线占用校验", "patrol_task 表"]
    ], "green")
    screenshot_slide(prs, 9, "任务执行模拟", "05_task_simulation.png", [
        "无人船巡防过程仿真",
        ["地图显示航线与当前位置", "进度条与手动滑块", "自动模拟、暂停、同步进度", "预计剩余时间计算"],
        ["状态：pending -> running", "设备状态切换为任务中", "progress / remaining_duration"]
    ], "orange")
    screenshot_slide(prs, 10, "任务详情与状态日志", "06_task_detail_log.png", [
        "任务全过程追溯",
        ["任务基础信息", "绑定设备与航线", "状态变更记录", "历史操作时间线"],
        ["patrol_task_log 表", "创建、开始、完成、取消", "详情接口返回 logs"]
    ], "blue")
    screenshot_slide(prs, 11, "巡防结果归档", "07_result_detail.png", [
        "任务完成后的结果沉淀",
        ["结果编号与完成时间", "巡防概述", "发现情况", "处理情况", "关联任务、设备、航线"],
        ["任务完成自动写入 patrol_result", "结果可编辑", "支持 Excel 导出"]
    ], "teal")
    screenshot_slide(prs, 12, "YOLO 图像识别", "08_yolo_scan.png", [
        "巡防结果智能分析扩展",
        ["巡防图片展示", "目标框选", "识别标签", "置信度展示"],
        ["FastAPI /detect", "YOLO11n 模型", "ai_recognition_json"]
    ], "red")
    data_model(prs)
    screenshot_slide(prs, 14, "权限与系统管理", "09_permission_log_export.png", [
        "后台管理能力支撑",
        ["用户与角色管理", "菜单权限控制", "操作日志追踪", "结果导出存档"],
        ["Spring Security + JWT", "RBAC 菜单权限", "@Log 操作审计"]
    ], "blue")
    closing(prs)
    prs.core_properties.title = "无人船虚拟仿真系统展示版PPT"
    prs.core_properties.subject = "无人船巡防虚拟仿真系统项目展示"
    prs.core_properties.author = "Codex"
    prs.save(OUT)
    print(OUT)


if __name__ == "__main__":
    build()
