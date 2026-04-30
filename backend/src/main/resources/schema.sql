-- 建筑工地安全管理系统数据库表结构（兼容版本）
-- 使用 DATETIME 类型，依赖 MyBatis-Plus 自动填充 create_time 和 update_time
-- 字符集: utf8mb4

-- 1. 班组表
CREATE TABLE IF NOT EXISTS team (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    team_name VARCHAR(100) NOT NULL COMMENT '班组名称',
    team_leader VARCHAR(50) COMMENT '班组长',
    leader_phone VARCHAR(20) COMMENT '班组长电话',
    description VARCHAR(500) COMMENT '班组描述',
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用 0-禁用',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标识'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='班组表';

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
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标识',
    INDEX idx_team_id (team_id),
    INDEX idx_id_card (id_card),
    INDEX idx_certificate_expire (certificate_expire_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工人信息表';

-- 3. 系统用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码(加密)',
    real_name VARCHAR(50) COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '手机号',
    role VARCHAR(20) DEFAULT 'user' COMMENT '角色：admin-管理员 manager-经理 user-普通用户',
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用 0-禁用',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标识'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- 4. 巡检点表
CREATE TABLE IF NOT EXISTS inspection_point (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    point_name VARCHAR(100) NOT NULL COMMENT '巡检点名称',
    point_code VARCHAR(50) UNIQUE COMMENT '巡检点编码',
    location VARCHAR(200) COMMENT '位置',
    description VARCHAR(500) COMMENT '描述',
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用 0-禁用',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标识'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='巡检点表';

-- 5. 检查项表
CREATE TABLE IF NOT EXISTS check_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    point_id BIGINT NOT NULL COMMENT '巡检点ID',
    item_name VARCHAR(200) NOT NULL COMMENT '检查项名称',
    item_content VARCHAR(500) COMMENT '检查内容',
    standard VARCHAR(500) COMMENT '检查标准',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用 0-禁用',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标识',
    INDEX idx_point_id (point_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='检查项表';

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
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标识',
    INDEX idx_point_id (point_id),
    INDEX idx_inspector_id (inspector_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='巡检任务表';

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
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标识',
    INDEX idx_task_id (task_id),
    INDEX idx_inspector_id (inspector_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='巡检记录表';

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
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标识',
    INDEX idx_task_id (task_id),
    INDEX idx_status (status),
    INDEX idx_hazard_level (hazard_level),
    INDEX idx_rectify_owner (rectify_owner_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='隐患记录表';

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
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标识',
    INDEX idx_hazard_id (hazard_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='整改记录表';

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
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标识',
    INDEX idx_equipment_type (equipment_type),
    INDEX idx_inspection_valid (inspection_valid_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='特种设备表';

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
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标识'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='培训记录表';

-- 12. 培训人员关联表
CREATE TABLE IF NOT EXISTS training_worker (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    training_id BIGINT NOT NULL COMMENT '培训ID',
    worker_id BIGINT NOT NULL COMMENT '工人ID',
    attendance TINYINT DEFAULT 0 COMMENT '出勤状态：0-未出勤 1-已出勤',
    score INT COMMENT '考试成绩',
    passed TINYINT DEFAULT 0 COMMENT '是否通过：0-未通过 1-通过',
    certificate_url VARCHAR(255) COMMENT '证书图片URL',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标识',
    UNIQUE KEY uk_training_worker (training_id, worker_id),
    INDEX idx_training_id (training_id),
    INDEX idx_worker_id (worker_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='培训人员关联表';
