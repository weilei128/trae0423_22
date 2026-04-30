package com.construction.safety.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

@Component
public class DatabaseInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseInitializer.class);

    @Autowired
    private DataSource dataSource;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) throws Exception {
        if (!checkTablesExist()) {
            logger.info("数据库表不存在，开始初始化...");
            initializeDatabase();
        } else if (needRepairTableStructure()) {
            logger.warn("检测到表结构需要修复，将重建数据库...");
            initializeDatabase();
        } else {
            logger.info("数据库表已存在且结构正确，跳过初始化");
        }
    }

    private boolean checkTablesExist() {
        try (Connection conn = dataSource.getConnection()) {
            ResultSet rs = conn.getMetaData().getTables(null, null, "sys_user", null);
            boolean exists = rs.next();
            rs.close();
            return exists;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean needRepairTableStructure() {
        try (Connection conn = dataSource.getConnection()) {
            Statement stmt = conn.createStatement();
            
            // 检查 inspection_task 表的 inspector_id 字段
            try {
                ResultSet rs = stmt.executeQuery("DESCRIBE inspection_task");
                while (rs.next()) {
                    String field = rs.getString("Field");
                    String nullValue = rs.getString("Null");
                    if ("inspector_id".equals(field)) {
                        boolean isNullable = "YES".equals(nullValue);
                        if (!isNullable) {
                            logger.info("inspection_task表的inspector_id字段不允许为NULL，需要修复表结构");
                            rs.close();
                            return true;
                        }
                    }
                }
                rs.close();
            } catch (Exception e) {
                logger.warn("检查inspection_task表结构失败: {}", e.getMessage());
                return true;
            }
            
            // 检查 hazard 表的 reporter_id 字段
            try {
                ResultSet rs = stmt.executeQuery("DESCRIBE hazard");
                while (rs.next()) {
                    String field = rs.getString("Field");
                    String nullValue = rs.getString("Null");
                    if ("reporter_id".equals(field)) {
                        boolean isNullable = "YES".equals(nullValue);
                        if (!isNullable) {
                            logger.info("hazard表的reporter_id字段不允许为NULL，需要修复表结构");
                            rs.close();
                            return true;
                        }
                    }
                }
                rs.close();
            } catch (Exception e) {
                logger.warn("检查hazard表结构失败: {}", e.getMessage());
                return true;
            }
            
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    private void initializeDatabase() {
        try {
            // 先尝试删除已创建的表（如果存在）
            try {
                dropAllTables();
            } catch (Exception e) {
                logger.warn("删除表时出错: {}", e.getMessage());
            }

            // 设置连接字符集
            try (Connection conn = dataSource.getConnection()) {
                conn.setAutoCommit(false);
                Statement stmt = conn.createStatement();
                
                // 设置字符集
                try {
                    stmt.execute("SET NAMES utf8mb4");
                    stmt.execute("SET CHARACTER SET utf8mb4");
                } catch (Exception e) {
                    logger.warn("设置字符集失败: {}", e.getMessage());
                }

                // 创建表
                List<String> createTableSqls = getCreateTableSqls();
                for (String sql : createTableSqls) {
                    try {
                        stmt.execute(sql);
                        logger.info("创建表成功");
                    } catch (Exception e) {
                        logger.error("创建表失败: {}", e.getMessage());
                        logger.debug("SQL: {}", sql);
                    }
                }

                conn.commit();
                logger.info("表创建完成");

                // 插入初始化数据
                insertInitialData();
            }

        } catch (Exception e) {
            logger.error("数据库初始化失败: {}", e.getMessage(), e);
        }
    }

    private void dropAllTables() {
        // 按依赖顺序删除表
        String[] tables = {
            "training_worker", "training", "special_equipment", "rectification", 
            "hazard", "inspection_record", "inspection_task", "check_item", 
            "inspection_point", "sys_user", "worker", "team"
        };
        
        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);
            Statement stmt = conn.createStatement();
            
            for (String table : tables) {
                try {
                    stmt.execute("DROP TABLE IF EXISTS " + table);
                    logger.info("删除表: {}", table);
                } catch (Exception e) {
                    logger.warn("删除表 {} 失败: {}", table, e.getMessage());
                }
            }
            conn.commit();
        } catch (Exception e) {
            logger.warn("删除表时出错: {}", e.getMessage());
        }
    }

    private List<String> getCreateTableSqls() {
        List<String> sqls = new ArrayList<>();
        
        // 班组表
        sqls.add("CREATE TABLE IF NOT EXISTS team (" +
            "id BIGINT AUTO_INCREMENT PRIMARY KEY," +
            "team_name VARCHAR(100) NOT NULL," +
            "team_leader VARCHAR(50)," +
            "leader_phone VARCHAR(20)," +
            "description VARCHAR(500)," +
            "status TINYINT DEFAULT 1," +
            "create_time DATETIME," +
            "update_time DATETIME," +
            "deleted TINYINT DEFAULT 0" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

        // 工人信息表
        sqls.add("CREATE TABLE IF NOT EXISTS worker (" +
            "id BIGINT AUTO_INCREMENT PRIMARY KEY," +
            "name VARCHAR(50) NOT NULL," +
            "id_card VARCHAR(18) NOT NULL UNIQUE," +
            "phone VARCHAR(20)," +
            "team_id BIGINT," +
            "entry_date DATE," +
            "work_type VARCHAR(50)," +
            "certificate_type VARCHAR(100)," +
            "certificate_no VARCHAR(50)," +
            "certificate_expire_date DATE," +
            "certificate_status TINYINT DEFAULT 0," +
            "avatar_url VARCHAR(255)," +
            "status TINYINT DEFAULT 1," +
            "create_time DATETIME," +
            "update_time DATETIME," +
            "deleted TINYINT DEFAULT 0," +
            "INDEX idx_team_id (team_id)," +
            "INDEX idx_id_card (id_card)," +
            "INDEX idx_certificate_expire (certificate_expire_date)" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

        // 系统用户表
        sqls.add("CREATE TABLE IF NOT EXISTS sys_user (" +
            "id BIGINT AUTO_INCREMENT PRIMARY KEY," +
            "username VARCHAR(50) NOT NULL UNIQUE," +
            "password VARCHAR(255) NOT NULL," +
            "real_name VARCHAR(50)," +
            "phone VARCHAR(20)," +
            "role VARCHAR(20) DEFAULT 'user'," +
            "status TINYINT DEFAULT 1," +
            "create_time DATETIME," +
            "update_time DATETIME," +
            "deleted TINYINT DEFAULT 0" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

        // 巡检点表
        sqls.add("CREATE TABLE IF NOT EXISTS inspection_point (" +
            "id BIGINT AUTO_INCREMENT PRIMARY KEY," +
            "point_name VARCHAR(100) NOT NULL," +
            "point_code VARCHAR(50) UNIQUE," +
            "location VARCHAR(200)," +
            "description VARCHAR(500)," +
            "status TINYINT DEFAULT 1," +
            "create_time DATETIME," +
            "update_time DATETIME," +
            "deleted TINYINT DEFAULT 0" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

        // 检查项表
        sqls.add("CREATE TABLE IF NOT EXISTS check_item (" +
            "id BIGINT AUTO_INCREMENT PRIMARY KEY," +
            "point_id BIGINT NOT NULL," +
            "item_name VARCHAR(200) NOT NULL," +
            "item_content VARCHAR(500)," +
            "standard VARCHAR(500)," +
            "sort_order INT DEFAULT 0," +
            "status TINYINT DEFAULT 1," +
            "create_time DATETIME," +
            "update_time DATETIME," +
            "deleted TINYINT DEFAULT 0," +
            "INDEX idx_point_id (point_id)" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

        // 巡检任务表
        sqls.add("CREATE TABLE IF NOT EXISTS inspection_task (" +
            "id BIGINT AUTO_INCREMENT PRIMARY KEY," +
            "task_name VARCHAR(100) NOT NULL," +
            "task_code VARCHAR(50) UNIQUE," +
            "point_id BIGINT NOT NULL," +
            "inspector_id BIGINT," +
            "worker_id BIGINT," +
            "plan_date DATE," +
            "start_time DATETIME," +
            "end_time DATETIME," +
            "status TINYINT DEFAULT 0," +
            "remark VARCHAR(500)," +
            "create_time DATETIME," +
            "update_time DATETIME," +
            "deleted TINYINT DEFAULT 0," +
            "INDEX idx_point_id (point_id)," +
            "INDEX idx_inspector_id (inspector_id)," +
            "INDEX idx_status (status)" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

        // 巡检记录表
        sqls.add("CREATE TABLE IF NOT EXISTS inspection_record (" +
            "id BIGINT AUTO_INCREMENT PRIMARY KEY," +
            "task_id BIGINT NOT NULL," +
            "point_id BIGINT NOT NULL," +
            "inspector_id BIGINT NOT NULL," +
            "check_time DATETIME NOT NULL," +
            "result TINYINT," +
            "remark VARCHAR(500)," +
            "image_urls TEXT," +
            "create_time DATETIME," +
            "update_time DATETIME," +
            "deleted TINYINT DEFAULT 0," +
            "INDEX idx_task_id (task_id)," +
            "INDEX idx_inspector_id (inspector_id)" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

        // 隐患记录表
        sqls.add("CREATE TABLE IF NOT EXISTS hazard (" +
            "id BIGINT AUTO_INCREMENT PRIMARY KEY," +
            "hazard_no VARCHAR(50) UNIQUE," +
            "inspection_record_id BIGINT," +
            "task_id BIGINT," +
            "point_id BIGINT," +
            "reporter_id BIGINT," +
            "hazard_level TINYINT NOT NULL," +
            "hazard_type VARCHAR(100)," +
            "description VARCHAR(1000) NOT NULL," +
            "image_urls TEXT," +
            "location VARCHAR(200)," +
            "status TINYINT DEFAULT 0," +
            "rectify_owner_id BIGINT," +
            "rectify_deadline DATE," +
            "find_time DATETIME," +
            "close_time DATETIME," +
            "create_time DATETIME," +
            "update_time DATETIME," +
            "deleted TINYINT DEFAULT 0," +
            "INDEX idx_task_id (task_id)," +
            "INDEX idx_status (status)," +
            "INDEX idx_hazard_level (hazard_level)," +
            "INDEX idx_rectify_owner (rectify_owner_id)" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

        // 整改记录表
        sqls.add("CREATE TABLE IF NOT EXISTS rectification (" +
            "id BIGINT AUTO_INCREMENT PRIMARY KEY," +
            "hazard_id BIGINT NOT NULL," +
            "rectifier_id BIGINT NOT NULL," +
            "rectify_time DATETIME," +
            "rectify_content VARCHAR(1000)," +
            "image_urls TEXT," +
            "reviewer_id BIGINT," +
            "review_time DATETIME," +
            "review_result TINYINT," +
            "review_remark VARCHAR(500)," +
            "status TINYINT DEFAULT 0," +
            "create_time DATETIME," +
            "update_time DATETIME," +
            "deleted TINYINT DEFAULT 0," +
            "INDEX idx_hazard_id (hazard_id)" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

        // 特种设备表
        sqls.add("CREATE TABLE IF NOT EXISTS special_equipment (" +
            "id BIGINT AUTO_INCREMENT PRIMARY KEY," +
            "equipment_name VARCHAR(100) NOT NULL," +
            "equipment_type VARCHAR(50) NOT NULL," +
            "equipment_no VARCHAR(50) UNIQUE," +
            "model VARCHAR(100)," +
            "manufacturer VARCHAR(100)," +
            "manufacture_date DATE," +
            "install_date DATE," +
            "inspection_cert_no VARCHAR(50)," +
            "inspection_valid_date DATE," +
            "cert_status TINYINT DEFAULT 0," +
            "responsible_person VARCHAR(50)," +
            "responsible_phone VARCHAR(20)," +
            "location VARCHAR(200)," +
            "status TINYINT DEFAULT 1," +
            "remark VARCHAR(500)," +
            "create_time DATETIME," +
            "update_time DATETIME," +
            "deleted TINYINT DEFAULT 0," +
            "INDEX idx_equipment_type (equipment_type)," +
            "INDEX idx_inspection_valid (inspection_valid_date)" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

        // 培训记录表
        sqls.add("CREATE TABLE IF NOT EXISTS training (" +
            "id BIGINT AUTO_INCREMENT PRIMARY KEY," +
            "training_name VARCHAR(200) NOT NULL," +
            "training_type VARCHAR(50)," +
            "start_date DATE," +
            "end_date DATE," +
            "location VARCHAR(200)," +
            "trainer VARCHAR(50)," +
            "content TEXT," +
            "duration INT," +
            "status TINYINT DEFAULT 0," +
            "create_time DATETIME," +
            "update_time DATETIME," +
            "deleted TINYINT DEFAULT 0" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

        // 培训人员关联表
        sqls.add("CREATE TABLE IF NOT EXISTS training_worker (" +
            "id BIGINT AUTO_INCREMENT PRIMARY KEY," +
            "training_id BIGINT NOT NULL," +
            "worker_id BIGINT NOT NULL," +
            "attendance TINYINT DEFAULT 0," +
            "score INT," +
            "passed TINYINT DEFAULT 0," +
            "certificate_url VARCHAR(255)," +
            "create_time DATETIME," +
            "update_time DATETIME," +
            "deleted TINYINT DEFAULT 0," +
            "UNIQUE KEY uk_training_worker (training_id, worker_id)," +
            "INDEX idx_training_id (training_id)," +
            "INDEX idx_worker_id (worker_id)" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

        return sqls;
    }

    private void insertInitialData() {
        try {
            logger.info("开始插入初始化数据...");

            // 插入管理员用户 (密码: 123456 - MD5加密)
            jdbcTemplate.update(
                "INSERT INTO sys_user (username, password, real_name, phone, role, status) VALUES (?, ?, ?, ?, ?, ?)",
                "admin", "e10adc3949ba59abbe56e057f20f883e", 
                "系统管理员", "13800138000", "admin", 1
            );
            logger.info("插入管理员用户成功");

            // 插入班组数据
            Object[][] teams = {
                {"钢筋班组", "张三", "13800138001", "负责钢筋加工和绑扎", 1},
                {"木工班组", "李四", "13800138002", "负责模板制作和安装", 1},
                {"架子工班组", "王五", "13800138003", "负责脚手架搭建", 1},
                {"电工班组", "赵六", "13800138004", "负责电气安装和维护", 1}
            };
            for (Object[] team : teams) {
                jdbcTemplate.update(
                    "INSERT INTO team (team_name, team_leader, leader_phone, description, status) VALUES (?, ?, ?, ?, ?)",
                    team
                );
            }
            logger.info("插入班组数据成功: {} 条", teams.length);

            // 插入巡检点数据
            Object[][] points = {
                {"施工现场入口", "IP001", "工地正门入口", "人员和车辆进出检查点", 1},
                {"钢筋加工区", "IP002", "工地西北角", "钢筋加工和堆放区域", 1},
                {"模板堆放区", "IP003", "工地西南角", "模板和木材堆放区域", 1},
                {"脚手架区域", "IP004", "1号楼北侧", "脚手架搭设和使用区域", 1},
                {"临时用电区", "IP005", "工地配电室", "临时用电和配电设备", 1},
                {"起重设备区", "IP006", "工地中央", "塔吊和施工升降机区域", 1},
                {"消防设施区", "IP007", "工地各处", "消防器材和设施检查", 1}
            };
            for (Object[] point : points) {
                jdbcTemplate.update(
                    "INSERT INTO inspection_point (point_name, point_code, location, description, status) VALUES (?, ?, ?, ?, ?)",
                    point
                );
            }
            logger.info("插入巡检点数据成功: {} 条", points.length);

            // 插入检查项数据
            Object[][] items = {
                // 施工现场入口 (point_id=1)
                {1, "人员实名制", "检查进入工地人员是否进行实名登记", "所有进入人员必须实名登记，佩戴安全帽", 1, 1},
                {1, "安全警示标志", "检查入口处安全警示标志是否齐全", "入口处应有安全警示、佩戴安全帽等标志", 2, 1},
                {1, "门禁系统", "检查门禁系统是否正常运行", "门禁系统正常，外来人员登记完整", 3, 1},
                // 钢筋加工区 (point_id=2)
                {2, "加工设备安全", "检查钢筋加工设备安全防护", "设备防护罩完好，接地可靠", 1, 1},
                {2, "用电安全", "检查加工区临时用电", "线缆敷设规范，无破损漏电", 2, 1},
                {2, "堆放安全", "检查钢筋堆放情况", "堆放整齐，高度符合安全要求", 3, 1},
                // 模板堆放区 (point_id=3)
                {3, "堆放规范", "检查模板堆放是否规范", "堆放整齐，高度不超过规定", 1, 1},
                {3, "防火措施", "检查防火措施是否到位", "配备足够灭火器材，无易燃物堆积", 2, 1},
                // 脚手架区域 (point_id=4)
                {4, "架体稳固", "检查脚手架架体稳固性", "架体连接牢固，无松动变形", 1, 1},
                {4, "安全防护", "检查脚手架安全防护", "脚手板铺设严密，安全网完整", 2, 1},
                {4, "临边防护", "检查临边防护措施", "临边防护栏杆齐全有效", 3, 1},
                // 临时用电区 (point_id=5)
                {5, "配电设备", "检查配电箱状态", "配电箱完好，标识清晰，上锁管理", 1, 1},
                {5, "线缆敷设", "检查电缆线路敷设", "线缆无破损，架空或埋地规范", 2, 1},
                {5, "接地接零", "检查接地接零保护", "接地可靠，符合规范要求", 3, 1},
                // 起重设备区 (point_id=6)
                {6, "设备状态", "检查起重设备运行状态", "设备运行正常，无异常声响", 1, 1},
                {6, "限位装置", "检查安全限位装置", "限位装置齐全有效", 2, 1},
                {6, "钢丝绳", "检查钢丝绳状态", "钢丝绳无断丝、磨损超标", 3, 1},
                // 消防设施区 (point_id=7)
                {7, "灭火器", "检查灭火器状态", "灭火器在有效期内，压力正常", 1, 1},
                {7, "消防水源", "检查消防水源", "消防水源充足，消火栓完好", 2, 1},
                {7, "消防通道", "检查消防通道", "消防通道畅通，无堵塞", 3, 1}
            };
            for (Object[] item : items) {
                jdbcTemplate.update(
                    "INSERT INTO check_item (point_id, item_name, item_content, standard, sort_order, status) VALUES (?, ?, ?, ?, ?, ?)",
                    item
                );
            }
            logger.info("插入检查项数据成功: {} 条", items.length);
            logger.info("初始化数据插入完成！");

        } catch (Exception e) {
            logger.error("插入初始化数据失败: {}", e.getMessage(), e);
        }
    }
}
