from pathlib import Path

from PIL import Image
from pptx import Presentation
from pptx.dml.color import RGBColor
from pptx.enum.dml import MSO_THEME_COLOR
from pptx.enum.shapes import MSO_CONNECTOR, MSO_SHAPE
from pptx.enum.text import PP_ALIGN, MSO_ANCHOR
from pptx.util import Inches, Pt


ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "无人船虚拟仿真系统项目汇报PPT.pptx"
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
    "light": "F5F7FA",
    "line": "D9E2EC",
    "white": "FFFFFF",
    "pale_blue": "EAF4FB",
    "pale_teal": "E9F8F5",
    "pale_orange": "FFF5E5",
    "pale_red": "FDEEEE",
}


def rgb(hex_color: str) -> RGBColor:
    value = hex_color.strip("#")
    return RGBColor(int(value[0:2], 16), int(value[2:4], 16), int(value[4:6], 16))


def set_fill(shape, color: str, transparency: int = 0):
    fill = shape.fill
    fill.solid()
    fill.fore_color.rgb = rgb(color)
    fill.transparency = transparency


def set_line(shape, color: str = "FFFFFF", width=0.75, transparency: int = 0):
    line = shape.line
    line.color.rgb = rgb(color)
    line.width = Pt(width)
    line.transparency = transparency


def set_font(run, size=18, color="16324F", bold=False):
    run.font.name = "Microsoft YaHei"
    run.font.size = Pt(size)
    run.font.bold = bold
    run.font.color.rgb = rgb(color)


def add_text(slide, x, y, w, h, text, size=18, color="16324F", bold=False, align=PP_ALIGN.LEFT,
             valign=MSO_ANCHOR.TOP, margin=0.06, line_spacing=1.1):
    box = slide.shapes.add_textbox(x, y, w, h)
    tf = box.text_frame
    tf.clear()
    tf.word_wrap = True
    tf.margin_left = Inches(margin)
    tf.margin_right = Inches(margin)
    tf.margin_top = Inches(margin)
    tf.margin_bottom = Inches(margin)
    tf.vertical_anchor = valign
    p = tf.paragraphs[0]
    p.alignment = align
    p.line_spacing = line_spacing
    for i, part in enumerate(str(text).split("\n")):
        if i:
            p = tf.add_paragraph()
            p.alignment = align
            p.line_spacing = line_spacing
        run = p.add_run()
        run.text = part
        set_font(run, size, color, bold)
    return box


def add_bullets(slide, x, y, w, h, items, size=17, color="16324F", bullet_color=None, gap=0):
    box = slide.shapes.add_textbox(x, y, w, h)
    tf = box.text_frame
    tf.clear()
    tf.word_wrap = True
    tf.margin_left = Inches(0.12)
    tf.margin_right = Inches(0.06)
    tf.margin_top = Inches(0.02)
    tf.margin_bottom = Inches(0.02)
    for idx, item in enumerate(items):
        p = tf.paragraphs[0] if idx == 0 else tf.add_paragraph()
        p.level = 0
        p.space_after = Pt(gap)
        p.line_spacing = 1.12
        marker = p.add_run()
        marker.text = "●  "
        set_font(marker, size - 1, bullet_color or "1BAE91", True)
        run = p.add_run()
        run.text = item
        set_font(run, size, color, False)
    return box


def add_card(slide, x, y, w, h, title, body=None, accent="blue", fill="white"):
    shape = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, x, y, w, h)
    set_fill(shape, COLORS[fill])
    set_line(shape, COLORS["line"], 0.8)
    shape.adjustments[0] = 0.08
    accent_bar = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, x, y, Inches(0.08), h)
    set_fill(accent_bar, COLORS[accent])
    set_line(accent_bar, COLORS[accent], 0)
    add_text(slide, x + Inches(0.2), y + Inches(0.16), w - Inches(0.36), Inches(0.34), title, 18, COLORS["ink"], True)
    if body:
        if isinstance(body, list):
            add_bullets(slide, x + Inches(0.17), y + Inches(0.62), w - Inches(0.34), h - Inches(0.75), body, 14, COLORS["muted"], COLORS[accent])
        else:
            add_text(slide, x + Inches(0.2), y + Inches(0.62), w - Inches(0.36), h - Inches(0.75), body, 14, COLORS["muted"])
    return shape


def add_header(slide, title, page):
    add_text(slide, Inches(0.55), Inches(0.24), Inches(8.6), Inches(0.36), title, 16, COLORS["blue"], True)
    add_text(slide, Inches(11.75), Inches(0.26), Inches(1.05), Inches(0.3), f"{page:02d}", 12, COLORS["muted"], False, PP_ALIGN.RIGHT)
    line = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(0.55), Inches(0.68), Inches(12.25), Inches(0.015))
    set_fill(line, COLORS["line"])
    set_line(line, COLORS["line"], 0)


def add_bg(slide, color="light"):
    bg = slide.background
    bg.fill.solid()
    bg.fill.fore_color.rgb = rgb(COLORS[color])


def add_chip(slide, x, y, text, fill="pale_teal", color="teal", w=None):
    width = w or Inches(1.62)
    chip = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, x, y, width, Inches(0.38))
    set_fill(chip, COLORS[fill])
    set_line(chip, COLORS[fill], 0)
    chip.adjustments[0] = 0.3
    add_text(slide, x, y + Inches(0.035), width, Inches(0.28), text, 11, COLORS[color], True, PP_ALIGN.CENTER)
    return chip


def add_arrow(slide, x1, y1, x2, y2, color="0B5394", width=1.6):
    conn = slide.shapes.add_connector(MSO_CONNECTOR.STRAIGHT, x1, y1, x2, y2)
    conn.line.color.rgb = rgb(color)
    conn.line.width = Pt(width)
    conn.line.end_arrowhead = True
    return conn


def add_node(slide, x, y, w, h, title, subtitle="", fill="white", accent="blue"):
    node = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, x, y, w, h)
    set_fill(node, COLORS[fill])
    set_line(node, COLORS[accent], 1.2)
    node.adjustments[0] = 0.12
    add_text(slide, x + Inches(0.12), y + Inches(0.14), w - Inches(0.24), Inches(0.28), title, 16, COLORS["ink"], True, PP_ALIGN.CENTER)
    if subtitle:
        add_text(slide, x + Inches(0.12), y + Inches(0.48), w - Inches(0.24), h - Inches(0.56), subtitle, 11.5, COLORS["muted"], False, PP_ALIGN.CENTER)
    return node


def fit_picture(slide, image_path: Path, x, y, w, h):
    if not image_path.exists():
        return None
    with Image.open(image_path) as img:
        iw, ih = img.size
    scale = min(float(w) / iw, float(h) / ih)
    pw, ph = int(iw * scale), int(ih * scale)
    px = x + int((w - pw) / 2)
    py = y + int((h - ph) / 2)
    return slide.shapes.add_picture(str(image_path), px, py, width=pw, height=ph)


def title_slide(prs):
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    bg = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, 0, 0, W, H)
    set_fill(bg, COLORS["navy"])
    set_line(bg, COLORS["navy"], 0)
    panel = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(0.0), Inches(4.55), W, Inches(2.95))
    set_fill(panel, "0E6B8F", 10)
    set_line(panel, "0E6B8F", 0)
    add_chip(slide, Inches(0.78), Inches(0.72), "RuoYi-Vue 二次开发", "pale_blue", "blue", Inches(2.05))
    add_text(slide, Inches(0.72), Inches(1.38), Inches(8.2), Inches(1.0), "无人船虚拟仿真系统", 40, COLORS["white"], True)
    add_text(slide, Inches(0.78), Inches(2.42), Inches(8.55), Inches(0.68),
             "设备管理、航线规划、任务模拟、结果归档与 YOLO 图像识别的教学演示闭环",
             20, "DCEEF8", False)
    add_text(slide, Inches(0.78), Inches(6.58), Inches(7.2), Inches(0.42),
             "Spring Boot 4.0.3 / Vue 2 / Element UI / MyBatis / FastAPI YOLO",
             13, "BBD7E8")

    # Title visual: compact route board.
    board = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, Inches(8.0), Inches(1.18), Inches(4.3), Inches(3.3))
    set_fill(board, "F7FBFF")
    set_line(board, "2BA3C7", 1.2)
    board.adjustments[0] = 0.08
    pts = [(8.42, 3.75), (8.95, 2.75), (9.78, 3.1), (10.52, 2.15), (11.38, 2.88)]
    for i in range(len(pts) - 1):
        add_arrow(slide, Inches(pts[i][0]), Inches(pts[i][1]), Inches(pts[i+1][0]), Inches(pts[i+1][1]), COLORS["cyan"], 2.2)
    for idx, (px, py) in enumerate(pts, 1):
        c = slide.shapes.add_shape(MSO_SHAPE.OVAL, Inches(px - 0.11), Inches(py - 0.11), Inches(0.22), Inches(0.22))
        set_fill(c, COLORS["orange"] if idx == 5 else COLORS["teal"])
        set_line(c, COLORS["white"], 1)
        add_text(slide, Inches(px - 0.18), Inches(py + 0.13), Inches(0.36), Inches(0.18), f"P{idx}", 8, COLORS["muted"], False, PP_ALIGN.CENTER)
    add_text(slide, Inches(8.3), Inches(1.44), Inches(3.75), Inches(0.34), "巡防航线与任务回放", 17, COLORS["ink"], True, PP_ALIGN.CENTER)
    add_text(slide, Inches(8.42), Inches(4.02), Inches(3.48), Inches(0.28), "地图绘制  ·  进度模拟  ·  结果追溯", 12, COLORS["muted"], False, PP_ALIGN.CENTER)


def slide_project_context(prs):
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    add_bg(slide)
    add_header(slide, "项目定位与目标", 2)
    add_text(slide, Inches(0.75), Inches(1.02), Inches(5.7), Inches(0.6), "为什么做这个系统", 28, COLORS["ink"], True)
    add_text(slide, Inches(0.78), Inches(1.73), Inches(5.7), Inches(1.0),
             "面向高校课程设计、虚拟仿真演示和答辩讲解，不依赖真实无人船硬件，以信息化流程模拟替代真实航行。",
             17, COLORS["muted"])
    add_card(slide, Inches(0.78), Inches(3.0), Inches(3.75), Inches(1.45), "核心目标",
             ["打通设备、航线、任务、结果闭环", "界面清晰，适合现场演示", "代码分层明确，便于答辩讲解"], "teal")
    add_card(slide, Inches(4.82), Inches(3.0), Inches(3.75), Inches(1.45), "适用场景",
             ["无人船巡防教学仿真", "系统开发课程展示", "功能验收与毕业答辩"], "orange")
    add_card(slide, Inches(8.86), Inches(3.0), Inches(3.75), Inches(1.45), "边界说明",
             ["无真实硬件连接", "无真实航线下发", "AI 识别作为结果页拓展能力"], "blue")
    add_text(slide, Inches(0.82), Inches(5.15), Inches(11.6), Inches(0.86),
             "项目现状：当前工程已经从通用 RuoYi 后台扩展为“无人船巡防仿真”业务系统，新增 patrol_* 业务表、巡防菜单、Vue 页面、地图编辑组件和本地 YOLO 服务。",
             18, COLORS["ink"], True)


def slide_requirements(prs):
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    add_bg(slide)
    add_header(slide, "需求拆解与功能边界", 3)
    add_text(slide, Inches(0.72), Inches(1.02), Inches(5.8), Inches(0.42), "需求书中的 5 大模块", 25, COLORS["ink"], True)
    modules = [
        ("系统管理", "登录、JWT、RBAC、个人中心、用户与日志", "blue"),
        ("设备管理", "设备档案、状态模拟、历史任务关联", "teal"),
        ("航线管理", "高德地图绘制、点位编辑、航线库复用", "orange"),
        ("任务管理", "任务创建、开始、进度模拟、完成/取消", "green"),
        ("结果管理", "结果自动归档、维护、导出、AI 识别", "red"),
    ]
    x = Inches(0.78)
    for title, desc, accent in modules:
        add_node(slide, x, Inches(1.85), Inches(2.25), Inches(1.22), title, desc, "white", accent)
        x += Inches(2.42)
    for i in range(4):
        add_arrow(slide, Inches(2.98 + 2.42 * i), Inches(2.46), Inches(3.15 + 2.42 * i), Inches(2.46), COLORS["muted"], 1.2)
    add_card(slide, Inches(0.78), Inches(3.78), Inches(5.75), Inches(1.75), "管理员权限",
             ["拥有全部业务操作权限", "可新增、编辑、删除、导出", "关键操作自动进入系统日志"], "blue")
    add_card(slide, Inches(6.88), Inches(3.78), Inches(5.75), Inches(1.75), "普通用户权限",
             ["查看设备、航线、任务和结果", "可进入个人中心修改密码", "无新增、编辑、删除权限"], "teal")
    add_text(slide, Inches(0.8), Inches(6.08), Inches(11.8), Inches(0.52),
             "实现重点不是“真船控制”，而是把巡防业务过程讲清楚：数据从设备和航线进入任务，任务状态流转后自动形成结果，并能被追溯、维护和导出。",
             16, COLORS["muted"])


def slide_implementation_map(prs):
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    add_bg(slide)
    add_header(slide, "当前项目实现依据", 4)
    cards = [
        ("前端页面", ["首页总览：views/index.vue", "设备/航线/任务/结果：views/patrol/*", "航线组件：components/SimMapEditor"], "blue"),
        ("后端接口", ["Patrol*Controller 提供 REST API", "Patrol*ServiceImpl 承载业务校验", "Mapper/XML 负责数据持久化"], "teal"),
        ("数据脚本", ["sql/patrol_simulation.sql 建表与菜单", "patrol_simulation_amap_reset.sql 高德演示数据", "patrol_* 五张核心业务表"], "orange"),
        ("AI 服务", ["yolo-service/app.py：FastAPI /detect", "ultralytics YOLO + Pillow", "uploadPath/patrol-library 图片库"], "red"),
    ]
    positions = [(0.78, 1.25), (6.88, 1.25), (0.78, 3.75), (6.88, 3.75)]
    for (title, items, accent), (x, y) in zip(cards, positions):
        add_card(slide, Inches(x), Inches(y), Inches(5.75), Inches(1.95), title, items, accent)
    add_text(slide, Inches(0.82), Inches(6.22), Inches(11.55), Inches(0.48),
             "这版 PPT 的描述均来自当前工程文件和《无人船虚拟仿真系统功能需求书》，没有按通用模板虚构功能。",
             15, COLORS["muted"], False, PP_ALIGN.CENTER)


def slide_architecture(prs):
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    add_bg(slide)
    add_header(slide, "系统总体架构", 5)
    layers = [
        ("用户/管理员", "登录、查询、创建任务、执行模拟、查看结果", "pale_blue", "blue"),
        ("Vue 前端", "Vue 2 + Element UI\nAxios / Vue Router / 权限指令\nSimMapEditor + 高德地图", "white", "teal"),
        ("Spring Boot 后端", "Controller / Service / Mapper\nJWT 鉴权、RBAC、日志、Excel 导出\n巡防业务状态流转", "white", "orange"),
        ("数据与文件", "MySQL: patrol_device / route / task / result\nRedis 缓存\nuploadPath 图片库与结果图片", "white", "green"),
        ("本地 YOLO 服务", "FastAPI /detect\nYOLO11n 模型\n返回识别框、置信度、图片尺寸", "pale_red", "red"),
    ]
    xs = [0.55, 2.85, 5.35, 8.1, 10.55]
    widths = [1.85, 2.05, 2.25, 2.0, 2.05]
    for i, (title, desc, fill, accent) in enumerate(layers):
        add_node(slide, Inches(xs[i]), Inches(2.1), Inches(widths[i]), Inches(1.65), title, desc, fill, accent)
        if i < len(layers) - 1:
            add_arrow(slide, Inches(xs[i] + widths[i] + 0.1), Inches(2.93), Inches(xs[i + 1] - 0.08), Inches(2.93), COLORS["blue"], 1.6)
    add_card(slide, Inches(1.05), Inches(4.65), Inches(3.3), Inches(1.25), "调用链路",
             "页面操作 → /dev-api 代理 → 后端 REST → MyBatis → MySQL", "blue")
    add_card(slide, Inches(5.0), Inches(4.65), Inches(3.3), Inches(1.25), "AI 链路",
             "结果页上传/抽图 → 后端 multipart → YOLO /detect → 写回 aiRecognitionJson", "red")
    add_card(slide, Inches(8.95), Inches(4.65), Inches(3.3), Inches(1.25), "地图链路",
             "配置高德 Key 使用真实地图；未配置时自动切换仿真画布", "teal")


def slide_business_loop(prs):
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    add_bg(slide)
    add_header(slide, "业务闭环流程", 6)
    steps = [
        ("1", "录入设备", "维护 USV 编号、型号、续航、摄像头、归属人与状态", "blue"),
        ("2", "绘制航线", "在高德地图或仿真画布中添加点位，保存为航线库", "teal"),
        ("3", "创建任务", "选择正常设备与可用航线，生成任务快照", "orange"),
        ("4", "模拟执行", "待执行 → 执行中，地图显示船位进度与剩余时间", "green"),
        ("5", "归档结果", "任务完成后自动生成结果记录，可编辑、导出、AI 识别", "red"),
    ]
    y = Inches(1.34)
    for idx, title, desc, accent in steps:
        x = Inches(0.8 + (int(idx) - 1) * 2.45)
        circ = slide.shapes.add_shape(MSO_SHAPE.OVAL, x, y, Inches(0.62), Inches(0.62))
        set_fill(circ, COLORS[accent])
        set_line(circ, COLORS[accent], 0)
        add_text(slide, x, y + Inches(0.09), Inches(0.62), Inches(0.28), idx, 18, COLORS["white"], True, PP_ALIGN.CENTER)
        add_text(slide, x - Inches(0.22), y + Inches(0.83), Inches(1.08), Inches(0.32), title, 17, COLORS["ink"], True, PP_ALIGN.CENTER)
        add_text(slide, x - Inches(0.55), y + Inches(1.25), Inches(1.72), Inches(1.0), desc, 12.5, COLORS["muted"], False, PP_ALIGN.CENTER)
        if int(idx) < 5:
            add_arrow(slide, x + Inches(0.68), y + Inches(0.31), x + Inches(2.25), y + Inches(0.31), COLORS["muted"], 1.2)
    add_card(slide, Inches(0.9), Inches(4.58), Inches(3.5), Inches(1.48), "关键设计：快照",
             ["任务创建时复制设备/航线信息", "结果生成时再次保留任务快照", "后续设备或航线修改不影响历史追溯"], "blue")
    add_card(slide, Inches(4.92), Inches(4.58), Inches(3.5), Inches(1.48), "关键设计：状态",
             ["任务状态：待执行、执行中、已完成、已取消", "设备状态随任务自动进入/退出“任务中”", "非法状态流转在 Service 层拦截"], "orange")
    add_card(slide, Inches(8.94), Inches(4.58), Inches(3.5), Inches(1.48), "关键设计：演示",
             ["进度支持自动模拟与手动同步", "地图可回放航线与当前船位", "结果页承接 AI 识别和 Excel 导出"], "teal")


def slide_data_model(prs):
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    add_bg(slide)
    add_header(slide, "数据模型与表关系", 7)
    table_defs = [
        ("patrol_device", "无人船设备表\n设备编号唯一、状态、续航、摄像头参数", "blue"),
        ("patrol_route", "巡防航线表\n点位 JSON、预计时长、航行高度、点位数", "teal"),
        ("patrol_task", "巡防任务表\n绑定设备与航线，保存快照、状态和进度", "orange"),
        ("patrol_task_log", "任务状态流转日志\n记录创建、开始、完成、取消等过程", "green"),
        ("patrol_result", "巡防结果表\n任务完成后自动生成，含 AI JSON 和导出字段", "red"),
    ]
    coords = {
        "patrol_device": (0.85, 1.5),
        "patrol_route": (0.85, 4.05),
        "patrol_task": (4.55, 2.75),
        "patrol_task_log": (8.3, 1.5),
        "patrol_result": (8.3, 4.05),
    }
    nodes = {}
    for name, desc, accent in table_defs:
        x, y = coords[name]
        nodes[name] = add_node(slide, Inches(x), Inches(y), Inches(3.0), Inches(1.2), name, desc, "white", accent)
    add_arrow(slide, Inches(3.9), Inches(2.1), Inches(4.53), Inches(3.06), COLORS["blue"], 1.2)
    add_arrow(slide, Inches(3.9), Inches(4.65), Inches(4.53), Inches(3.75), COLORS["teal"], 1.2)
    add_arrow(slide, Inches(7.55), Inches(3.15), Inches(8.23), Inches(2.1), COLORS["green"], 1.2)
    add_arrow(slide, Inches(7.55), Inches(3.72), Inches(8.23), Inches(4.65), COLORS["red"], 1.2)
    add_text(slide, Inches(4.3), Inches(1.2), Inches(4.7), Inches(0.45), "一个任务连接设备与航线，完成后生成结果，并保留全过程日志", 17, COLORS["ink"], True, PP_ALIGN.CENTER)
    add_text(slide, Inches(0.9), Inches(6.15), Inches(11.6), Inches(0.46),
             "SQL 脚本已包含表结构、演示数据、菜单项和角色权限：设备/航线/任务/结果四个菜单挂在“巡防仿真”目录下。",
             15, COLORS["muted"], False, PP_ALIGN.CENTER)


def slide_home_and_modules(prs):
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    add_bg(slide)
    add_header(slide, "首页总览与模块入口", 8)
    add_text(slide, Inches(0.72), Inches(1.05), Inches(5.8), Inches(0.42), "首页用于答辩第一眼说明系统规模", 24, COLORS["ink"], True)
    metrics = [
        ("设备总数", "deviceCount", "覆盖所有在册无人船设备", "blue"),
        ("航线总数", "routeCount", "可复用巡防航线模板", "teal"),
        ("任务总数", "taskCount", "待执行、执行中与已完成任务", "orange"),
        ("结果总数", "resultCount", "任务完成后的归档记录", "red"),
    ]
    for i, (label, key, desc, accent) in enumerate(metrics):
        x = Inches(0.8 + i * 3.1)
        card = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, x, Inches(1.9), Inches(2.55), Inches(1.35))
        set_fill(card, COLORS["white"])
        set_line(card, COLORS[accent], 1.0)
        card.adjustments[0] = 0.1
        add_text(slide, x + Inches(0.18), Inches(2.08), Inches(2.0), Inches(0.28), label, 15, COLORS["muted"], True)
        add_text(slide, x + Inches(0.18), Inches(2.46), Inches(0.95), Inches(0.48), "0+", 28, COLORS[accent], True)
        add_text(slide, x + Inches(1.08), Inches(2.49), Inches(1.3), Inches(0.44), key, 11.5, COLORS["muted"])
        add_text(slide, x + Inches(0.18), Inches(2.96), Inches(2.2), Inches(0.24), desc, 10.5, COLORS["muted"])
    add_card(slide, Inches(0.82), Inches(4.02), Inches(3.65), Inches(1.35), "任务状态分布",
             "首页读取 /system/overview，统计 pending / running / completed / cancelled，并以进度条展示。", "orange")
    add_card(slide, Inches(4.85), Inches(4.02), Inches(3.65), Inches(1.35), "设备运行态势",
             "统计 normal / repair / offline / tasking / scrapped，支撑课堂演示设备状态变化。", "teal")
    add_card(slide, Inches(8.88), Inches(4.02), Inches(3.65), Inches(1.35), "最近记录",
             "展示最近任务和最近结果，作为演示入口，可快速讲清楚数据闭环。", "blue")
    add_text(slide, Inches(0.84), Inches(6.0), Inches(11.6), Inches(0.46),
             "当前首页文件：ruoyi-ui/src/views/index.vue；数据接口：/system/overview。",
             14.5, COLORS["muted"], False, PP_ALIGN.CENTER)


def slide_device_route(prs):
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    add_bg(slide)
    add_header(slide, "设备管理与航线规划", 9)
    add_card(slide, Inches(0.78), Inches(1.15), Inches(5.75), Inches(2.0), "无人船设备管理",
             ["字段：设备编号、名称、型号、续航、摄像头参数、归属人、状态、备注", "支持分页筛选、详情、历史任务查看", "设备编号唯一；已绑定任务的设备不能直接删除", "执行中任务会让设备状态自动变为“任务中”"], "blue")
    add_card(slide, Inches(6.88), Inches(1.15), Inches(5.75), Inches(2.0), "巡防航线规划",
             ["基于高德地图点击添加点位，多点连线生成航线", "未配置高德 Key 时自动回退到仿真坐标画布", "航线保存后形成航线库，供任务复用", "详情页可回显航线走向与关联历史任务"], "teal")
    # Route editor miniature.
    stage = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, Inches(0.78), Inches(3.75), Inches(7.2), Inches(2.15))
    set_fill(stage, "FFFFFF")
    set_line(stage, COLORS["line"], 1)
    stage.adjustments[0] = 0.04
    for gx in range(7):
        line = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(1.0 + gx * 0.95), Inches(3.95), Inches(0.01), Inches(1.75))
        set_fill(line, "E4EDF5")
        set_line(line, "E4EDF5", 0)
    for gy in range(4):
        line = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(0.95), Inches(4.0 + gy * 0.42), Inches(6.75), Inches(0.01))
        set_fill(line, "E4EDF5")
        set_line(line, "E4EDF5", 0)
    pts = [(1.2, 5.18), (2.35, 4.58), (3.55, 4.78), (4.8, 4.28), (6.35, 4.72)]
    for i in range(len(pts) - 1):
        add_arrow(slide, Inches(pts[i][0]), Inches(pts[i][1]), Inches(pts[i+1][0]), Inches(pts[i+1][1]), COLORS["cyan"], 2)
    for i, (px, py) in enumerate(pts, 1):
        p = slide.shapes.add_shape(MSO_SHAPE.OVAL, Inches(px - 0.12), Inches(py - 0.12), Inches(0.24), Inches(0.24))
        set_fill(p, COLORS["teal"])
        set_line(p, COLORS["white"], 1)
        add_text(slide, Inches(px - 0.18), Inches(py + 0.16), Inches(0.36), Inches(0.2), f"P{i}", 8, COLORS["muted"], False, PP_ALIGN.CENTER)
    add_text(slide, Inches(1.0), Inches(3.92), Inches(2.4), Inches(0.3), "SimMapEditor 航线绘制区", 13, COLORS["ink"], True)
    add_card(slide, Inches(8.35), Inches(3.75), Inches(3.85), Inches(2.15), "前端实现亮点",
             ["点击/拖拽/删点/清空/排序", "经纬度与仿真坐标统一归一化", "进度模式下计算当前位置标记", "地图加载失败时给出模式提示"], "orange")


def slide_task_state(prs):
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    add_bg(slide)
    add_header(slide, "巡防任务模拟执行", 10)
    states = [
        ("待执行", "pending\n创建任务默认状态", "pale_blue", "blue"),
        ("执行中", "running\n开始任务后设备变为任务中", "pale_orange", "orange"),
        ("已完成", "completed\n模拟完成并自动归档结果", "pale_teal", "green"),
        ("已取消", "cancelled\n释放设备，不生成结果", "pale_red", "red"),
    ]
    x0 = Inches(0.9)
    y0 = Inches(1.45)
    for i, (title, desc, fill, accent) in enumerate(states[:3]):
        x = x0 + Inches(i * 3.5)
        add_node(slide, x, y0, Inches(2.55), Inches(1.25), title, desc, fill, accent)
        if i < 2:
            add_arrow(slide, x + Inches(2.62), y0 + Inches(0.62), x + Inches(3.36), y0 + Inches(0.62), COLORS["muted"], 1.3)
    add_node(slide, Inches(4.4), Inches(3.72), Inches(2.55), Inches(1.25), states[3][0], states[3][1], states[3][2], states[3][3])
    add_arrow(slide, Inches(2.18), Inches(2.75), Inches(5.65), Inches(3.7), COLORS["red"], 1.2)
    add_arrow(slide, Inches(5.68), Inches(2.75), Inches(5.68), Inches(3.7), COLORS["red"], 1.2)
    add_card(slide, Inches(0.82), Inches(5.42), Inches(3.55), Inches(1.25), "创建校验",
             ["设备必须正常", "航线不可重复绑定未完成任务", "计划开始时间不能早于当前时间"], "blue")
    add_card(slide, Inches(4.88), Inches(5.42), Inches(3.55), Inches(1.25), "执行模拟",
             ["进度 0-99 可同步", "支持自动模拟与暂停", "计算预计剩余时间并显示船位"], "orange")
    add_card(slide, Inches(8.94), Inches(5.42), Inches(3.55), Inches(1.25), "完成归档",
             ["写入完成时间", "设备恢复正常", "自动插入 patrol_result"], "green")


def slide_result_yolo(prs):
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    add_bg(slide)
    add_header(slide, "结果归档与 YOLO 识别", 11)
    add_card(slide, Inches(0.75), Inches(1.05), Inches(5.1), Inches(2.05), "结果管理能力",
             ["任务“模拟完成”后自动生成结果编号", "关联任务、设备、航线、完成时间和执行人", "可维护巡防概述、发现情况、处理情况、备注", "支持 Excel 导出用于存档和答辩材料"], "blue")
    add_card(slide, Inches(0.75), Inches(3.45), Inches(5.1), Inches(2.05), "本地 AI 识别链路",
             ["前端结果页触发 /system/result/{id}/ai-scan", "后端从图片库随机抽图或接收上传图片", "FastAPI YOLO 返回 boxes 与置信度", "结果写回 aiRecognitionJson 并在图片上框选"], "red")

    frame = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, Inches(6.35), Inches(1.05), Inches(5.85), Inches(4.45))
    set_fill(frame, COLORS["white"])
    set_line(frame, COLORS["line"], 1)
    frame.adjustments[0] = 0.04
    fit_picture(slide, BOAT_IMAGE, Inches(6.55), Inches(1.3), Inches(5.45), Inches(3.0))
    # Overlay sample detection boxes, matching project percentage-box display style.
    box1 = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(8.25), Inches(2.2), Inches(1.15), Inches(0.62))
    box1.fill.background()
    set_line(box1, COLORS["red"], 2.0)
    add_text(slide, Inches(8.24), Inches(1.92), Inches(1.3), Inches(0.25), "目标 94%", 10, COLORS["red"], True, PP_ALIGN.CENTER)
    box2 = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(9.72), Inches(2.72), Inches(0.9), Inches(0.46))
    box2.fill.background()
    set_line(box2, COLORS["orange"], 2.0)
    add_text(slide, Inches(9.62), Inches(3.2), Inches(1.12), Inches(0.25), "疑似异常 88%", 10, COLORS["orange"], True, PP_ALIGN.CENTER)
    add_text(slide, Inches(6.58), Inches(4.52), Inches(5.3), Inches(0.54),
             "图像来自 uploadPath/patrol-library/default/boat.png；实际演示时可替换为识别成功后的结果页截图。",
             12.5, COLORS["muted"], False, PP_ALIGN.CENTER)


def slide_security_and_validation(prs):
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    add_bg(slide)
    add_header(slide, "权限、安全与业务校验", 12)
    add_card(slide, Inches(0.75), Inches(1.1), Inches(3.75), Inches(2.0), "认证与授权",
             ["Spring Security + JWT", "菜单权限：system:device/list 等", "管理员拥有新增/编辑/删除/导出", "普通用户以查看权限为主"], "blue")
    add_card(slide, Inches(4.9), Inches(1.1), Inches(3.75), Inches(2.0), "业务校验",
             ["设备编号唯一且不可修改", "已绑定任务的设备/航线不可直接删除", "任务开始时间需合法", "非法状态流转直接抛出业务异常"], "orange")
    add_card(slide, Inches(9.05), Inches(1.1), Inches(3.75), Inches(2.0), "日志与审计",
             ["新增/编辑/删除/导出均带 @Log", "任务状态变更写入 patrol_task_log", "结果维护记录更新时间和修改人", "支持操作日志检索"], "teal")
    add_text(slide, Inches(0.82), Inches(4.08), Inches(11.6), Inches(0.42), "典型防错点", 23, COLORS["ink"], True, PP_ALIGN.CENTER)
    checks = [
        ("设备正在执行任务", "状态必须保持为“任务中”，防止演示数据不一致", "red"),
        ("任务未完成", "不允许删除，先完成或取消后再清理", "orange"),
        ("YOLO 服务未启动", "后端给出“请先启动 yolo-service”的明确提示", "blue"),
        ("高德地图 Key 缺失", "前端自动进入仿真模式，不影响航线绘制演示", "teal"),
    ]
    for i, (title, desc, accent) in enumerate(checks):
        add_card(slide, Inches(0.78 + i * 3.05), Inches(4.85), Inches(2.68), Inches(1.22), title, desc, accent)


def slide_deploy_demo(prs):
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    add_bg(slide)
    add_header(slide, "本地运行与演示脚本", 13)
    add_text(slide, Inches(0.74), Inches(1.05), Inches(5.8), Inches(0.42), "建议现场演示顺序", 24, COLORS["ink"], True)
    steps = [
        "登录 admin/admin123，进入首页总览",
        "在设备管理中查看海巡一号、海巡二号等演示设备",
        "进入航线管理，展示高德地图点位绘制与航线详情",
        "创建巡防任务，绑定正常设备和已保存航线",
        "开始任务，打开执行模拟，演示进度和船位回放",
        "点击模拟完成，进入结果管理查看自动归档记录",
        "触发 YOLO 识别，展示图片框选和识别列表，最后导出 Excel",
    ]
    add_bullets(slide, Inches(0.9), Inches(1.72), Inches(5.75), Inches(4.75), steps, 15, COLORS["ink"], COLORS["teal"], 4)
    add_card(slide, Inches(7.05), Inches(1.22), Inches(5.15), Inches(1.25), "后端启动",
             "mvn -pl ruoyi-admin -am -DskipTests package\njava -jar ruoyi-admin/target/ruoyi-admin.jar", "blue")
    add_card(slide, Inches(7.05), Inches(2.82), Inches(5.15), Inches(1.25), "YOLO 服务",
             "cd yolo-service\npython -m uvicorn app:app --host 127.0.0.1 --port 8008", "red")
    add_card(slide, Inches(7.05), Inches(4.42), Inches(5.15), Inches(1.25), "前端启动",
             "cd ruoyi-ui\nnpm run dev\n默认开发端口来自 vue.config.js", "teal")
    add_text(slide, Inches(7.1), Inches(6.15), Inches(5.05), Inches(0.36),
             "正式答辩时建议先准备好数据库、Redis、后端、YOLO 与前端，再开始录屏或现场操作。",
             13.5, COLORS["muted"])


def slide_screenshot_guide(prs):
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    add_bg(slide)
    add_header(slide, "截图补强建议", 14)
    add_text(slide, Inches(0.74), Inches(1.0), Inches(7.2), Inches(0.44), "如果要把 PPT 做成最终答辩版，建议补 6 张系统运行截图", 24, COLORS["ink"], True)
    shots = [
        ("首页总览", "URL: /index\n展示统计卡片、任务状态、设备态势"),
        ("航线管理", "URL: /patrol/route\n点击新增/修改，截地图点位与右侧表单"),
        ("任务执行模拟", "URL: /patrol/task\n开始任务后打开“执行模拟”弹窗"),
        ("结果 AI 识别", "URL: /patrol/result\n打开详情并点击 YOLO 识别，截框选效果"),
    ]
    for i, (title, desc) in enumerate(shots):
        x = Inches(0.78 + (i % 2) * 6.15)
        y = Inches(1.72 + (i // 2) * 2.28)
        ph = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, x, y, Inches(5.55), Inches(1.68))
        set_fill(ph, "FFFFFF")
        set_line(ph, "B8C7D6", 1.1)
        ph.adjustments[0] = 0.04
        add_text(slide, x + Inches(0.22), y + Inches(0.18), Inches(2.0), Inches(0.28), title, 17, COLORS["ink"], True)
        add_text(slide, x + Inches(0.22), y + Inches(0.58), Inches(4.95), Inches(0.75), desc, 13, COLORS["muted"])
        add_text(slide, x + Inches(4.25), y + Inches(1.2), Inches(1.0), Inches(0.24), "截图位", 11, "9AAABE", True, PP_ALIGN.RIGHT)
    add_text(slide, Inches(0.82), Inches(6.45), Inches(11.55), Inches(0.38),
             "截图方法：浏览器打开对应页面 → 按 F11 全屏 → Windows 用 Win+Shift+S 框选页面区域 → 粘贴替换本页占位框。",
             14, COLORS["muted"], False, PP_ALIGN.CENTER)


def slide_summary(prs):
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    add_bg(slide, "navy")
    add_text(slide, Inches(0.85), Inches(0.9), Inches(7.6), Inches(0.6), "总结与展望", 32, COLORS["white"], True)
    add_text(slide, Inches(0.9), Inches(1.72), Inches(7.7), Inches(0.86),
             "本系统已经形成从设备建档、航线规划、任务模拟到结果归档和 AI 识别的完整演示链路，适合作为无人船虚拟仿真方向的课程设计/答辩项目基础。",
             18, "DCEEF8")
    add_card(slide, Inches(0.92), Inches(3.05), Inches(3.55), Inches(1.42), "已经完成",
             ["四大业务菜单与首页总览", "任务状态流转和自动归档", "本地 YOLO 识别拓展"], "teal")
    add_card(slide, Inches(4.9), Inches(3.05), Inches(3.55), Inches(1.42), "后续可扩展",
             ["引入真实传感器/模拟器数据", "接入 WebSocket 实时轨迹", "训练水面漂浮物专用模型"], "orange")
    add_card(slide, Inches(8.88), Inches(3.05), Inches(3.55), Inches(1.42), "答辩表达重点",
             ["讲清需求边界", "讲清前后端分层", "讲清闭环流程和可演示成果"], "blue")
    add_text(slide, Inches(0.92), Inches(6.45), Inches(11.5), Inches(0.36),
             "无人船虚拟仿真系统  ·  RuoYi-Vue 二次开发  ·  2026",
             13, "BBD7E8", False, PP_ALIGN.CENTER)


def build():
    prs = Presentation()
    prs.slide_width = W
    prs.slide_height = H
    title_slide(prs)
    slide_project_context(prs)
    slide_requirements(prs)
    slide_implementation_map(prs)
    slide_architecture(prs)
    slide_business_loop(prs)
    slide_data_model(prs)
    slide_home_and_modules(prs)
    slide_device_route(prs)
    slide_task_state(prs)
    slide_result_yolo(prs)
    slide_security_and_validation(prs)
    slide_deploy_demo(prs)
    slide_screenshot_guide(prs)
    slide_summary(prs)
    prs.core_properties.title = "无人船虚拟仿真系统项目汇报PPT"
    prs.core_properties.subject = "基于 RuoYi-Vue 的无人船巡防虚拟仿真系统"
    prs.core_properties.author = "Codex"
    prs.save(OUT)
    print(OUT)


if __name__ == "__main__":
    build()
