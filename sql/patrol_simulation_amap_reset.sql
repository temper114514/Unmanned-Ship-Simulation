-- 无人船虚拟仿真系统高德版重置脚本
-- 用途：
-- 1. 清空巡防仿真模块旧业务数据
-- 2. 重新插入使用高德经纬度(lng/lat)的演示数据
-- 3. 保留若依基础库、用户、角色、菜单权限不变
--
-- 执行前提：
-- 1. 已经执行过 sql/ry_20260321.sql
-- 2. 已经执行过 sql/quartz.sql
-- 3. 已经执行过 sql/patrol_simulation.sql，确保 patrol_* 表和巡防菜单已存在
--
-- 说明：
-- 1. 本脚本不会 drop 表，也不会重建菜单
-- 2. 如果你想保留设备数据，可把“设备表”插入段注释掉
-- 3. 航线点位改为高德地图常用格式：[{lng, lat, label}, ...]

-- ----------------------------
-- 1. 清空旧业务数据
-- ----------------------------
delete from patrol_result;
delete from patrol_task_log;
delete from patrol_task;
delete from patrol_route;
delete from patrol_device;

alter table patrol_result auto_increment = 1;
alter table patrol_task_log auto_increment = 1;
alter table patrol_task auto_increment = 1;
alter table patrol_route auto_increment = 1;
alter table patrol_device auto_increment = 1;

-- ----------------------------
-- 2. 高德版设备演示数据
-- ----------------------------
insert into patrol_device
(device_id, device_code, device_name, device_model, endurance_hours, camera_params, owner_name, status, remark,
 create_by, create_time, update_by, update_time, del_flag)
values
(1, 'USV-001', '海巡一号', 'HX-A1', 5.50, '4K云台双摄', '王老师', 'normal', '用于港池日常巡防演示', 'admin', sysdate(), 'admin', sysdate(), '0'),
(2, 'USV-002', '海巡二号', 'HX-B2', 4.20, '夜视热成像', '李同学', 'repair', '用于模拟维修中的设备', 'admin', sysdate(), 'admin', sysdate(), '0'),
(3, 'USV-003', '海巡三号', 'HX-C1', 6.00, '广角监控镜头', '实验室共享', 'offline', '用于湖区异常巡检演示', 'admin', sysdate(), 'admin', sysdate(), '0');

-- ----------------------------
-- 3. 高德版航线演示数据
-- 默认围绕前端默认中心点：121.499809,31.236666
-- ----------------------------
insert into patrol_route
(route_id, route_name, estimated_duration, navigation_height, point_count, route_points_json, remark,
 create_by, create_time, update_by, update_time, del_flag)
values
(1, '东外滩港池日常巡防线', 25, 2.50, 5,
 '[{"lng":121.500142,"lat":31.240852,"label":"P1"},{"lng":121.504118,"lat":31.240516,"label":"P2"},{"lng":121.507353,"lat":31.238809,"label":"P3"},{"lng":121.505432,"lat":31.235412,"label":"P4"},{"lng":121.501128,"lat":31.234916,"label":"P5"}]',
 '高德版演示航线，适合港池巡防与任务回放', 'admin', sysdate(), 'admin', sysdate(), '0'),
(2, '教学湖区环湖巡防线', 40, 3.00, 6,
 '[{"lng":121.492631,"lat":31.229887,"label":"P1"},{"lng":121.494982,"lat":31.231244,"label":"P2"},{"lng":121.497263,"lat":31.230625,"label":"P3"},{"lng":121.497106,"lat":31.227849,"label":"P4"},{"lng":121.494355,"lat":31.226994,"label":"P5"},{"lng":121.492203,"lat":31.228307,"label":"P6"}]',
 '高德版演示航线，适合教学湖区环线巡防', 'admin', sysdate(), 'admin', sysdate(), '0');

-- ----------------------------
-- 4. 高德版任务演示数据
-- ----------------------------
insert into patrol_task
(task_id, task_no, task_name, executor_name, device_id, device_code, device_name, device_model, route_id, route_name,
 route_points_json, estimated_duration, navigation_height, planned_start_time, actual_start_time, finish_time,
 status, progress, remaining_duration, task_description, remark,
 create_by, create_time, update_by, update_time, del_flag)
values
(1, 'TASK202604240001', '港池日常巡查任务', '张演示', 1, 'USV-001', '海巡一号', 'HX-A1', 1, '东外滩港池日常巡防线',
 '[{"lng":121.500142,"lat":31.240852,"label":"P1"},{"lng":121.504118,"lat":31.240516,"label":"P2"},{"lng":121.507353,"lat":31.238809,"label":"P3"},{"lng":121.505432,"lat":31.235412,"label":"P4"},{"lng":121.501128,"lat":31.234916,"label":"P5"}]',
 25, 2.50, date_add(sysdate(), interval 2 hour), null, null,
 'pending', 0, 25, '用于演示待执行任务与高德航线回显', '等待执行',
 'admin', sysdate(), 'admin', sysdate(), '0'),
(2, 'TASK202604240002', '湖区异常巡检任务', '王答辩', 3, 'USV-003', '海巡三号', 'HX-C1', 2, '教学湖区环湖巡防线',
 '[{"lng":121.492631,"lat":31.229887,"label":"P1"},{"lng":121.494982,"lat":31.231244,"label":"P2"},{"lng":121.497263,"lat":31.230625,"label":"P3"},{"lng":121.497106,"lat":31.227849,"label":"P4"},{"lng":121.494355,"lat":31.226994,"label":"P5"},{"lng":121.492203,"lat":31.228307,"label":"P6"}]',
 40, 3.00, date_sub(sysdate(), interval 1 day), date_sub(sysdate(), interval 1 day), date_sub(sysdate(), interval 1 day),
 'completed', 100, 0, '用于演示任务完成后自动归档结果，验证高德经纬度快照链路', '已完成',
 'admin', sysdate(), 'admin', sysdate(), '0');

-- ----------------------------
-- 5. 状态流转日志
-- ----------------------------
insert into patrol_task_log
(log_id, task_id, from_status, to_status, action_name, operator_name, action_time, action_remark)
values
(1, 1, null, 'pending', '创建任务', 'admin', sysdate(), '任务创建完成'),
(2, 2, null, 'pending', '创建任务', 'admin', date_sub(sysdate(), interval 2 day), '任务创建完成'),
(3, 2, 'pending', 'running', '开始任务', 'admin', date_sub(sysdate(), interval 1 day), '任务进入执行中'),
(4, 2, 'running', 'completed', '完成任务', 'admin', date_sub(sysdate(), interval 1 day), '任务完成并生成结果');

-- ----------------------------
-- 6. 巡防结果演示数据
-- 结果页中的 AI 框选仍然是结果图层数据，与航线 lng/lat 可并行存在
-- ----------------------------
insert into patrol_result
(result_id, result_no, task_id, task_name, executor_name, device_id, device_code, device_name, device_model,
 route_id, route_name, route_points_json, patrol_duration, finish_time, patrol_summary, findings, actions_taken,
 ai_recognition_json, remark, create_by, create_time, update_by, update_time, del_flag)
values
(1, 'RES202604240001', 2, '湖区异常巡检任务', '王答辩', 3, 'USV-003', '海巡三号', 'HX-C1',
 2, '教学湖区环湖巡防线',
 '[{"lng":121.492631,"lat":31.229887,"label":"P1"},{"lng":121.494982,"lat":31.231244,"label":"P2"},{"lng":121.497263,"lat":31.230625,"label":"P3"},{"lng":121.497106,"lat":31.227849,"label":"P4"},{"lng":121.494355,"lat":31.226994,"label":"P5"},{"lng":121.492203,"lat":31.228307,"label":"P6"}]',
 40, date_sub(sysdate(), interval 1 day),
 '本次巡防任务正常完成，已按高德经纬度回放航线。',
 '湖区东南角发现少量漂浮物，并伴随轻微油污痕迹。',
 '系统已生成巡防记录，并提示后续保洁与复核处理。',
 '{"title":"湖区异常巡检任务","generatedAt":"2026-04-24 10:00:00","summary":"高德版演示结果","boxes":[{"x":18,"y":35,"width":28,"height":20,"label":"漂浮物","color":"#f56c6c","score":0.94},{"x":52,"y":42,"width":22,"height":14,"label":"疑似油污","color":"#e6a23c","score":0.88}]}',
 '用于演示高德航线 + AI识别结果联动效果',
 'admin', sysdate(), 'admin', sysdate(), '0');


-- 如果你后面还想彻底重置菜单权限，再单独执行原 sql/patrol_simulation.sql 中的“菜单与权限”段即可。
