-- 无人船虚拟仿真系统业务表与菜单脚本
-- 建议在导入若依基础库后执行

-- ----------------------------
-- 1. 无人船设备表
-- ----------------------------
drop table if exists patrol_device;
create table patrol_device (
  device_id         bigint(20)      not null auto_increment comment '主键ID',
  device_code       varchar(64)     not null                comment '设备编号',
  device_name       varchar(100)    not null                comment '设备名称',
  device_model      varchar(100)    default ''              comment '设备型号',
  endurance_hours   decimal(6,2)    default null            comment '续航时长(小时)',
  camera_params     varchar(255)    default ''              comment '摄像头参数',
  owner_name        varchar(64)     default ''              comment '归属人',
  status            varchar(20)     default 'normal'        comment '设备状态',
  remark            varchar(500)    default null            comment '备注',
  create_by         varchar(64)     default ''              comment '创建者',
  create_time       datetime                                comment '创建时间',
  update_by         varchar(64)     default ''              comment '更新者',
  update_time       datetime                                comment '更新时间',
  del_flag          char(1)         default '0'             comment '删除标志',
  primary key (device_id),
  unique key uk_patrol_device_code (device_code)
) engine=innodb auto_increment=1 comment='无人船设备表';

insert into patrol_device values
(1, 'USV-001', '海巡一号', 'HX-A1', 5.50, '4K云台双摄', '王老师', 'normal', '用于近岸教学巡检演示', 'admin', sysdate(), 'admin', sysdate(), '0'),
(2, 'USV-002', '海巡二号', 'HX-B2', 4.20, '夜视热成像', '李同学', 'repair', '模拟维修中的设备', 'admin', sysdate(), 'admin', sysdate(), '0'),
(3, 'USV-003', '海巡三号', 'HX-C1', 6.00, '广角监控镜头', '实验室共享', 'offline', '模拟离线状态', 'admin', sysdate(), 'admin', sysdate(), '0');

-- ----------------------------
-- 2. 巡防航线表
-- ----------------------------
drop table if exists patrol_route;
create table patrol_route (
  route_id            bigint(20)      not null auto_increment comment '主键ID',
  route_name          varchar(100)    not null                comment '航线名称',
  estimated_duration  int(11)         default 30              comment '预计巡防时长(分钟)',
  navigation_height   decimal(8,2)    default null            comment '航行高度/安全参数',
  point_count         int(11)         default 0               comment '点位数量',
  route_points_json   longtext                                comment '航线点位JSON',
  remark              varchar(500)    default null            comment '备注',
  create_by           varchar(64)     default ''              comment '创建者',
  create_time         datetime                                comment '创建时间',
  update_by           varchar(64)     default ''              comment '更新者',
  update_time         datetime                                comment '更新时间',
  del_flag            char(1)         default '0'             comment '删除标志',
  primary key (route_id)
) engine=innodb auto_increment=1 comment='巡防航线表';

insert into patrol_route values
(1, '东港码头日常巡防线', 25, 2.50, 5,
 '[{"x":12,"y":60,"label":"P1"},{"x":25,"y":52,"label":"P2"},{"x":42,"y":58,"label":"P3"},{"x":60,"y":46,"label":"P4"},{"x":78,"y":54,"label":"P5"}]',
 '适合课堂演示的基础航线', 'admin', sysdate(), 'admin', sysdate(), '0'),
(2, '教学湖区环湖巡防线', 40, 3.00, 6,
 '[{"x":10,"y":30,"label":"P1"},{"x":22,"y":18,"label":"P2"},{"x":45,"y":16,"label":"P3"},{"x":68,"y":24,"label":"P4"},{"x":75,"y":42,"label":"P5"},{"x":48,"y":48,"label":"P6"}]',
 '可用于模拟中长距离巡防任务', 'admin', sysdate(), 'admin', sysdate(), '0');

-- ----------------------------
-- 3. 巡防任务表
-- ----------------------------
drop table if exists patrol_task;
create table patrol_task (
  task_id              bigint(20)      not null auto_increment comment '主键ID',
  task_no              varchar(64)     not null                comment '任务编号',
  task_name            varchar(100)    not null                comment '任务名称',
  executor_name        varchar(64)     default ''              comment '执行人',
  device_id            bigint(20)      not null                comment '设备ID',
  device_code          varchar(64)     default ''              comment '设备编号快照',
  device_name          varchar(100)    default ''              comment '设备名称快照',
  device_model         varchar(100)    default ''              comment '设备型号快照',
  route_id             bigint(20)      not null                comment '航线ID',
  route_name           varchar(100)    default ''              comment '航线名称快照',
  route_points_json    longtext                                comment '航线点位快照',
  estimated_duration   int(11)         default 0               comment '预计巡防时长',
  navigation_height    decimal(8,2)    default null            comment '航行高度/安全参数',
  planned_start_time   datetime                                comment '计划开始时间',
  actual_start_time    datetime                                comment '实际开始时间',
  finish_time          datetime                                comment '完成时间',
  status               varchar(20)     default 'pending'       comment '任务状态',
  progress             int(11)         default 0               comment '任务进度',
  remaining_duration   int(11)         default 0               comment '预计剩余时长',
  task_description     varchar(1000)   default null            comment '任务描述',
  remark               varchar(500)    default null            comment '备注',
  create_by            varchar(64)     default ''              comment '创建者',
  create_time          datetime                                comment '创建时间',
  update_by            varchar(64)     default ''              comment '更新者',
  update_time          datetime                                comment '更新时间',
  del_flag             char(1)         default '0'             comment '删除标志',
  primary key (task_id),
  unique key uk_patrol_task_no (task_no),
  key idx_patrol_task_status (status),
  key idx_patrol_task_device (device_id),
  key idx_patrol_task_route (route_id)
) engine=innodb auto_increment=1 comment='巡防任务表';

insert into patrol_task values
(1, 'TASK202604230001', '港区日常巡查任务', '张演示', 1, 'USV-001', '海巡一号', 'HX-A1', 1, '东港码头日常巡防线',
 '[{"x":12,"y":60,"label":"P1"},{"x":25,"y":52,"label":"P2"},{"x":42,"y":58,"label":"P3"},{"x":60,"y":46,"label":"P4"},{"x":78,"y":54,"label":"P5"}]',
 25, 2.50, date_add(sysdate(), interval 2 hour), null, null, 'pending', 0, 25, '用于演示待执行任务状态切换', '等待执行', 'admin', sysdate(), 'admin', sysdate(), '0'),
(2, 'TASK202604230002', '湖区异常巡检任务', '王答辩', 3, 'USV-003', '海巡三号', 'HX-C1', 2, '教学湖区环湖巡防线',
 '[{"x":10,"y":30,"label":"P1"},{"x":22,"y":18,"label":"P2"},{"x":45,"y":16,"label":"P3"},{"x":68,"y":24,"label":"P4"},{"x":75,"y":42,"label":"P5"},{"x":48,"y":48,"label":"P6"}]',
 40, 3.00, date_sub(sysdate(), interval 1 day), date_sub(sysdate(), interval 1 day), date_sub(sysdate(), interval 1 day), 'completed', 100, 0, '用于演示结果自动归档', '已完成', 'admin', sysdate(), 'admin', sysdate(), '0');

-- ----------------------------
-- 4. 任务日志表
-- ----------------------------
drop table if exists patrol_task_log;
create table patrol_task_log (
  log_id           bigint(20)      not null auto_increment comment '主键ID',
  task_id          bigint(20)      not null                comment '任务ID',
  from_status      varchar(20)     default null            comment '原状态',
  to_status        varchar(20)     default null            comment '目标状态',
  action_name      varchar(64)     default ''              comment '操作名称',
  operator_name    varchar(64)     default ''              comment '操作人',
  action_time      datetime                                comment '操作时间',
  action_remark    varchar(500)    default null            comment '操作说明',
  primary key (log_id),
  key idx_patrol_task_log_task (task_id)
) engine=innodb auto_increment=1 comment='任务状态流转日志表';

insert into patrol_task_log values
(1, 1, null, 'pending', '创建任务', 'admin', sysdate(), '任务创建完成'),
(2, 2, null, 'pending', '创建任务', 'admin', date_sub(sysdate(), interval 2 day), '任务创建完成'),
(3, 2, 'pending', 'running', '开始任务', 'admin', date_sub(sysdate(), interval 1 day), '任务进入执行中'),
(4, 2, 'running', 'completed', '完成任务', 'admin', date_sub(sysdate(), interval 1 day), '任务完成并归档结果');

-- ----------------------------
-- 5. 巡防结果表
-- ----------------------------
drop table if exists patrol_result;
create table patrol_result (
  result_id             bigint(20)      not null auto_increment comment '主键ID',
  result_no             varchar(64)     not null                comment '结果编号',
  task_id               bigint(20)      default null            comment '任务ID',
  task_name             varchar(100)    default ''              comment '任务名称',
  executor_name         varchar(64)     default ''              comment '执行人',
  device_id             bigint(20)      default null            comment '设备ID',
  device_code           varchar(64)     default ''              comment '设备编号',
  device_name           varchar(100)    default ''              comment '设备名称',
  device_model          varchar(100)    default ''              comment '设备型号',
  route_id              bigint(20)      default null            comment '航线ID',
  route_name            varchar(100)    default ''              comment '航线名称',
  route_points_json     longtext                                comment '航线点位快照',
  patrol_duration       int(11)         default 0               comment '巡防时长(分钟)',
  finish_time           datetime                                comment '完成时间',
  patrol_summary        varchar(1000)   default null            comment '巡防概述',
  findings              varchar(2000)   default null            comment '发现情况',
  actions_taken         varchar(2000)   default null            comment '处理情况',
  ai_recognition_json   longtext                                comment 'AI识别结果JSON',
  remark                varchar(500)    default null            comment '备注',
  create_by             varchar(64)     default ''              comment '创建者',
  create_time           datetime                                comment '创建时间',
  update_by             varchar(64)     default ''              comment '更新者',
  update_time           datetime                                comment '更新时间',
  del_flag              char(1)         default '0'             comment '删除标志',
  primary key (result_id),
  unique key uk_patrol_result_no (result_no)
) engine=innodb auto_increment=1 comment='巡防结果表';

insert into patrol_result values
(1, 'RES202604230001', 2, '湖区异常巡检任务', '王答辩', 3, 'USV-003', '海巡三号', 'HX-C1', 2, '教学湖区环湖巡防线',
 '[{"x":10,"y":30,"label":"P1"},{"x":22,"y":18,"label":"P2"},{"x":45,"y":16,"label":"P3"},{"x":68,"y":24,"label":"P4"},{"x":75,"y":42,"label":"P5"},{"x":48,"y":48,"label":"P6"}]',
 40, date_sub(sysdate(), interval 1 day),
 '本次巡防任务正常完成，无异常情况',
 '东南角水面发现少量漂浮物，系统已标记。',
 '已生成巡防记录并提醒后续保洁处理。',
 '{"title":"湖区异常巡检任务","generatedAt":"2026-04-23 10:00:00","boxes":[{"x":18,"y":35,"width":28,"height":20,"label":"漂浮物","color":"#f56c6c","score":0.94}]}',
 '用于演示结果详情和AI识别效果', 'admin', sysdate(), 'admin', sysdate(), '0');

-- ----------------------------
-- 6. 菜单与权限
-- ----------------------------
delete from sys_role_menu where menu_id between 2200 and 2250;
delete from sys_menu where menu_id between 2200 and 2250;

insert into sys_menu values
(2200, '巡防仿真', '0', '5', 'patrol', null, '', '', 1, 0, 'M', '0', '0', '', 'chart', 'admin', sysdate(), '', null, '无人船虚拟仿真系统目录'),
(2201, '设备管理', 2200, '1', 'device', 'patrol/device/index', '', '', 1, 0, 'C', '0', '0', 'system:device:list', 'table', 'admin', sysdate(), '', null, '无人船设备管理菜单'),
(2202, '航线管理', 2200, '2', 'route', 'patrol/route/index', '', '', 1, 0, 'C', '0', '0', 'system:route:list', 'tree', 'admin', sysdate(), '', null, '巡防航线管理菜单'),
(2203, '任务管理', 2200, '3', 'task', 'patrol/task/index', '', '', 1, 0, 'C', '0', '0', 'system:task:list', 'job', 'admin', sysdate(), '', null, '巡防任务管理菜单'),
(2204, '结果管理', 2200, '4', 'result', 'patrol/result/index', '', '', 1, 0, 'C', '0', '0', 'system:result:list', 'excel', 'admin', sysdate(), '', null, '巡防结果管理菜单'),

(2210, '设备查询', 2201, '1', '', '', '', '', 1, 0, 'F', '0', '0', 'system:device:query', '#', 'admin', sysdate(), '', null, ''),
(2211, '设备新增', 2201, '2', '', '', '', '', 1, 0, 'F', '0', '0', 'system:device:add', '#', 'admin', sysdate(), '', null, ''),
(2212, '设备修改', 2201, '3', '', '', '', '', 1, 0, 'F', '0', '0', 'system:device:edit', '#', 'admin', sysdate(), '', null, ''),
(2213, '设备删除', 2201, '4', '', '', '', '', 1, 0, 'F', '0', '0', 'system:device:remove', '#', 'admin', sysdate(), '', null, ''),

(2220, '航线查询', 2202, '1', '', '', '', '', 1, 0, 'F', '0', '0', 'system:route:query', '#', 'admin', sysdate(), '', null, ''),
(2221, '航线新增', 2202, '2', '', '', '', '', 1, 0, 'F', '0', '0', 'system:route:add', '#', 'admin', sysdate(), '', null, ''),
(2222, '航线修改', 2202, '3', '', '', '', '', 1, 0, 'F', '0', '0', 'system:route:edit', '#', 'admin', sysdate(), '', null, ''),
(2223, '航线删除', 2202, '4', '', '', '', '', 1, 0, 'F', '0', '0', 'system:route:remove', '#', 'admin', sysdate(), '', null, ''),

(2230, '任务查询', 2203, '1', '', '', '', '', 1, 0, 'F', '0', '0', 'system:task:query', '#', 'admin', sysdate(), '', null, ''),
(2231, '任务新增', 2203, '2', '', '', '', '', 1, 0, 'F', '0', '0', 'system:task:add', '#', 'admin', sysdate(), '', null, ''),
(2232, '任务修改', 2203, '3', '', '', '', '', 1, 0, 'F', '0', '0', 'system:task:edit', '#', 'admin', sysdate(), '', null, ''),
(2233, '任务删除', 2203, '4', '', '', '', '', 1, 0, 'F', '0', '0', 'system:task:remove', '#', 'admin', sysdate(), '', null, ''),

(2240, '结果查询', 2204, '1', '', '', '', '', 1, 0, 'F', '0', '0', 'system:result:query', '#', 'admin', sysdate(), '', null, ''),
(2241, '结果修改', 2204, '2', '', '', '', '', 1, 0, 'F', '0', '0', 'system:result:edit', '#', 'admin', sysdate(), '', null, ''),
(2242, '结果删除', 2204, '3', '', '', '', '', 1, 0, 'F', '0', '0', 'system:result:remove', '#', 'admin', sysdate(), '', null, ''),
(2243, '结果导出', 2204, '4', '', '', '', '', 1, 0, 'F', '0', '0', 'system:result:export', '#', 'admin', sysdate(), '', null, '');

-- 管理员拥有全部权限
insert into sys_role_menu(role_id, menu_id)
select 1, menu_id from sys_menu where menu_id between 2200 and 2243;

-- 普通角色按3.1.4重建为白名单：仅巡防查看和详情权限；个人中心改密不依赖菜单权限
delete from sys_role_menu where role_id = 2;

insert into sys_role_menu(role_id, menu_id) values
(2, 2200),
(2, 2201),
(2, 2202),
(2, 2203),
(2, 2204),
(2, 2210),
(2, 2220),
(2, 2230),
(2, 2240);
