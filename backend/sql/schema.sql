-- 建筑工地安全管理系统数据库表结构

-- 1. 班组表
CREATE TABLE IF NOT EXISTS team (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    team_name VARCHAR(100) NOT NULL COMMENT '班组名称',
    team_leader VARCHAR(50) COMMENT '班组长',
    leader_phone VARCHAR(20) COMMENT '班组长电话',
    description VARCHAR(500) COMMENT '班组描述',
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用 0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) COMMENT='班组表';

-- 2. 工人信息表
CREATE TABLE IF NOT EXISTS worker (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    id_card VARCHAR(18) NOT NULL UNIQUE COMMENT '身份证号',
    phone VARCHAR(20) COMMENT '手机号',
    team_id BIGINT COMMENT '所属班组ID',
    entry_date DATE COMMENT '入场日期',
    work_type VARCHAR(50) COMMENT '工种',
    certificate_type VARCHAR(100) COMMENT '证件类型',
    certificate_no VARCHAR(50) COMMENT '证件编号',
    certificate_expire_date DATE COMMENT '证件有效期',
    certificate_status TINYINT DEFAULT 0 COMMENT '证件状态：0-正常 1-即将过期 2-已过期',
    avatar_url VARCHAR(255) COMMENT '头像地址',
    status TINYINT DEFAULT 1 COMMENT '状态：1-在职 0-离职',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_team_id (team_id),
    INDEX idx_id_card (id_card),
    INDEX idx_certificate_expire (certificate_expire_date)
) COMMENT='工人信息表';

-- 3. 系统用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码(加密)',
    real_name VARCHAR(50) COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '手机号',
    role VARCHAR(20) DEFAULT 'user' COMMENT '角色：admin-管理员 manager-经理 user-普通用户',
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用 0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) COMMENT='系统用户表';

-- 4. 巡检点表
CREATE TABLE IF NOT EXISTS inspection_point (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    point_name VARCHAR(100) NOT NULL COMMENT '巡检点名称',
    point_code VARCHAR(50) UNIQUE COMMENT '巡检点编码',
    location VARCHAR(200) COMMENT '位置',
    description VARCHAR(500) COMMENT '描述',
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用 0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) COMMENT='巡检点表';

-- 5. 检查项表
CREATE TABLE IF NOT EXISTS check_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    point_id BIGINT NOT NULL COMMENT '巡检点ID',
    item_name VARCHAR(200) NOT NULL COMMENT '检查项名称',
    item_content VARCHAR(500) COMMENT '检查内容',
    standard VARCHAR(500) COMMENT '检查标准',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用 0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_point_id (point_id)
) COMMENT='检查项表';

-- 6. 巡检任务表
CREATE TABLE IF NOT EXISTS inspection_task (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    task_name VARCHAR(100) NOT NULL COMMENT '任务名称',
    task_code VARCHAR(50) UNIQUE COMMENT '任务编码',
    point_id BIGINT NOT NULL COMMENT '巡检点ID',
    inspector_id BIGINT NOT NULL COMMENT '巡检人ID(系统用户)',
    worker_id BIGINT COMMENT '关联工人ID',
    plan_date DATE COMMENT '计划日期',
    start_time DATETIME COMMENT '开始时间',
    end_time DATETIME COMMENT '结束时间',
    status TINYINT DEFAULT 0 COMMENT '状态：0-待执行 1-执行中 2-已完成 3-已逾期',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_point_id (point_id),
    INDEX idx_inspector_id (inspector_id),
    INDEX idx_status (status)
) COMMENT='巡检任务表';

-- 7. 巡检记录表
CREATE TABLE IF NOT EXISTS inspection_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    task_id BIGINT NOT NULL COMMENT '巡检任务ID',
    point_id BIGINT NOT NULL COMMENT '巡检点ID',
    inspector_id BIGINT NOT NULL COMMENT '巡检人ID',
    check_time DATETIME NOT NULL COMMENT '检查时间',
    result TINYINT COMMENT '检查结果：1-合格 0-不合格',
    remark VARCHAR(500) COMMENT '检查备注',
    image_urls TEXT COMMENT '现场照片URL(多个用逗号分隔)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_task_id (task_id),
    INDEX idx_inspector_id (inspector_id)
) COMMENT='巡检记录表';

-- 8. 隐患记录表
CREATE TABLE IF NOT EXISTS hazard (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    hazard_no VARCHAR(50) UNIQUE COMMENT '隐患编号',
    inspection_record_id BIGINT COMMENT '关联巡检记录ID',
    task_id BIGINT COMMENT '关联任务ID',
    point_id BIGINT COMMENT '巡检点ID',
    reporter_id BIGINT NOT NULL COMMENT '上报人ID',
    hazard_level TINYINT NOT NULL COMMENT '隐患等级：1-一般 2-较大 3-重大',
    hazard_type VARCHAR(100) COMMENT '隐患类型',
    description VARCHAR(1000) NOT NULL COMMENT '隐患描述',
    image_urls TEXT COMMENT '隐患照片URL(多个用逗号分隔)',
    location VARCHAR(200) COMMENT '隐患位置',
    status TINYINT DEFAULT 0 COMMENT '状态：0-待整改 1-整改中 2-待复查 3-已整改 4-已关闭',
    rectify_owner_id BIGINT COMMENT '整改责任人ID',
    rectify_deadline DATE COMMENT '整改期限',
    find_time DATETIME COMMENT '发现时间',
    close_time DATETIME COMMENT '关闭时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_task_id (task_id),
    INDEX idx_status (status),
    INDEX idx_hazard_level (hazard_level),
    INDEX idx_rectify_owner (rectify_owner_id)
) COMMENT='隐患记录表';

-- 9. 整改记录表
CREATE TABLE IF NOT EXISTS rectification (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    hazard_id BIGINT NOT NULL COMMENT '隐患ID',
    rectifier_id BIGINT NOT NULL COMMENT '整改人ID',
    rectify_time DATETIME COMMENT '整改时间',
    rectify_content VARCHAR(1000) COMMENT '整改内容',
    image_urls TEXT COMMENT '整改后照片URL(多个用逗号分隔)',
    reviewer_id BIGINT COMMENT '复查人ID',
    review_time DATETIME COMMENT '复查时间',
    review_result TINYINT COMMENT '复查结果：1-合格 0-不合格',
    review_remark VARCHAR(500) COMMENT '复查备注',
    status TINYINT DEFAULT 0 COMMENT '状态：0-待整改 1-已整改待复查 2-复查不通过 3-复查通过',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_hazard_id (hazard_id)
) COMMENT='整改记录表';

-- 10. 特种设备表
CREATE TABLE IF NOT EXISTS special_equipment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    equipment_name VARCHAR(100) NOT NULL COMMENT '设备名称',
    equipment_type VARCHAR(50) NOT NULL COMMENT '设备类型：crane-吊机 elevator-升降机 other-其他',
    equipment_no VARCHAR(50) UNIQUE COMMENT '设备编号',
    model VARCHAR(100) COMMENT '规格型号',
    manufacturer VARCHAR(100) COMMENT '生产厂家',
    manufacture_date DATE COMMENT '生产日期',
    install_date DATE COMMENT '安装日期',
    inspection_cert_no VARCHAR(50) COMMENT '检验证书编号',
    inspection_valid_date DATE COMMENT '检验证书有效期',
    cert_status TINYINT DEFAULT 0 COMMENT '证书状态：0-正常 1-即将过期 2-已过期',
    responsible_person VARCHAR(50) COMMENT '责任人',
    responsible_phone VARCHAR(20) COMMENT '责任人电话',
    location VARCHAR(200) COMMENT '设备位置',
    status TINYINT DEFAULT 1 COMMENT '状态：1-在用 0-停用',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_equipment_type (equipment_type),
    INDEX idx_inspection_valid (inspection_valid_date)
) COMMENT='特种设备表';

-- 11. 培训记录表
CREATE TABLE IF NOT EXISTS training (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    training_name VARCHAR(200) NOT NULL COMMENT '培训名称',
    training_type VARCHAR(50) COMMENT '培训类型',
    start_date DATE COMMENT '开始日期',
    end_date DATE COMMENT '结束日期',
    location VARCHAR(200) COMMENT '培训地点',
    trainer VARCHAR(50) COMMENT '讲师',
    content TEXT COMMENT '培训内容',
    duration INT COMMENT '培训时长(小时)',
    status TINYINT DEFAULT 0 COMMENT '状态：0-未开始 1-进行中 2-已完成',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) COMMENT='培训记录表';

-- 12. 培训人员关联表
CREATE TABLE IF NOT EXISTS training_worker (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    training_id BIGINT NOT NULL COMMENT '培训ID',
    worker_id BIGINT NOT NULL COMMENT '工人ID',
    attendance TINYINT DEFAULT 0 COMMENT '出勤状态：0-未出勤 1-已出勤',
    score INT COMMENT '考试成绩',
    passed TINYINT DEFAULT 0 COMMENT '是否通过：0-未通过 1-通过',
    certificate_url VARCHAR(255) COMMENT '证书图片URL',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    UNIQUE KEY uk_training_worker (training_id, worker_id),
    INDEX idx_training_id (training_id),
    INDEX idx_worker_id (worker_id)
) COMMENT='培训人员关联表';

-- 初始化管理员用户 (密码: 123456)
INSERT INTO sys_user (username, password, real_name, phone, role, status) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '系统管理员', '13800138000', 'admin', 1);

-- 初始化班组数据
INSERT INTO team (team_name, team_leader, leader_phone, description, status) VALUES
('钢筋班组', '张三', '13800138001', '负责钢筋加工和绑扎', 1),
('木工班组', '李四', '13800138002', '负责模板制作和安装', 1),
('架子工班组', '王五', '13800138003', '负责脚手架搭建', 1),
('电工班组', '赵六', '13800138004', '负责电气安装和维护', 1);

-- 初始化巡检点数据
INSERT INTO inspection_point (point_name, point_code, location, description, status) VALUES
('施工现场入口', 'IP001', '工地正门入口', '人员和车辆进出检查点', 1),
('钢筋加工区', 'IP002', '工地西北角', '钢筋加工和堆放区域', 1),
('模板堆放区', 'IP003', '工地西南角', '模板和木材堆放区域', 1),
('脚手架区域', 'IP004', '1号楼北侧', '脚手架搭设和使用区域', 1),
('临时用电区', 'IP005', '工地配电室', '临时用电和配电设备', 1),
('起重设备区', 'IP006', '工地中央', '塔吊和施工升降机区域', 1),
('消防设施区', 'IP007', '工地各处', '消防器材和设施检查', 1);

-- 初始化检查项数据
INSERT INTO check_item (point_id, item_name, item_content, standard, sort_order, status) VALUES
-- 施工现场入口
(1, '人员实名制', '检查进入工地人员是否进行实名登记', '所有进入人员必须实名登记，佩戴安全帽', 1, 1),
(1, '安全警示标志', '检查入口处安全警示标志是否齐全', '入口处应有安全警示、佩戴安全帽等标志', 2, 1),
(1, '门禁系统', '检查门禁系统是否正常运行', '门禁系统正常，外来人员登记完整', 3, 1),

-- 钢筋加工区
(2, '加工设备安全', '检查钢筋加工设备安全防护', '设备防护罩完好，接地可靠', 1, 1),
(2, '用电安全', '检查加工区临时用电', '线缆敷设规范，无破损漏电', 2, 1),
(2, '堆放安全', '检查钢筋堆放情况', '堆放整齐，高度符合安全要求', 3, 1),

-- 模板堆放区
(3, '堆放规范', '检查模板堆放是否规范', '堆放整齐，高度不超过规定', 1, 1),
(3, '防火措施', '检查防火措施是否到位', '配备足够灭火器材，无易燃物堆积', 2, 1),

-- 脚手架区域
(4, '架体稳固', '检查脚手架架体稳固性', '架体连接牢固，无松动变形', 1, 1),
(4, '安全防护', '检查脚手架安全防护', '脚手板铺设严密，安全网完整', 2, 1),
(4, '临边防护', '检查临边防护措施', '临边防护栏杆齐全有效', 3, 1),

-- 临时用电区
(5, '配电设备', '检查配电箱状态', '配电箱完好，标识清晰，上锁管理', 1, 1),
(5, '线缆敷设', '检查电缆线路敷设', '线缆无破损，架空或埋地规范', 2, 1),
(5, '接地接零', '检查接地接零保护', '接地可靠，符合规范要求', 3, 1),

-- 起重设备区
(6, '设备状态', '检查起重设备运行状态', '设备运行正常，无异常声响', 1, 1),
(6, '限位装置', '检查安全限位装置', '限位装置齐全有效', 2, 1),
(6, '钢丝绳', '检查钢丝绳状态', '钢丝绳无断丝、磨损超标', 3, 1),

-- 消防设施区
(7, '灭火器', '检查灭火器状态', '灭火器在有效期内，压力正常', 1, 1),
(7, '消防水源', '检查消防水源', '消防水源充足，消火栓完好', 2, 1),
(7, '消防通道', '检查消防通道', '消防通道畅通，无堵塞', 3, 1);
