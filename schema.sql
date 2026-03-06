-- ============================================================
--  山东省非物质文化遗产管理系统 — 数据库 Schema
--  数据库版本：MySQL 8.0+
--  字符集：utf8mb4 / utf8mb4_unicode_ci
--  设计规范：
--    1. 主键统一使用 BIGINT UNSIGNED AUTO_INCREMENT
--    2. 逻辑外键（不建物理 FK 约束，依赖应用层保证一致性）
--    3. 所有表含 create_time / update_time 审计字段
--    4. deleted TINYINT(1) DEFAULT 0 — 逻辑删除标志
--    5. 注释使用中文 COMMENT
-- ============================================================

CREATE DATABASE IF NOT EXISTS `ich_shandong`
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE `ich_shandong`;

-- ============================================================
-- ① 系统用户表（统一登录入口，三角色共用）
-- ============================================================
CREATE TABLE IF NOT EXISTS `sys_user` (
  `id`           BIGINT UNSIGNED  NOT NULL AUTO_INCREMENT COMMENT '用户ID，主键',
  `username`     VARCHAR(64)      NOT NULL                COMMENT '登录用户名（唯一）',
  `password`     VARCHAR(128)     NOT NULL                COMMENT 'BCrypt 加密密码',
  `role`         ENUM('ADMIN','INHERITOR','USER') NOT NULL DEFAULT 'USER' COMMENT '角色类型',
  `nickname`     VARCHAR(64)                              COMMENT '昵称/显示名',
  `avatar`       VARCHAR(512)                             COMMENT '头像 URL',
  `email`        VARCHAR(128)                             COMMENT '邮箱',
  `phone`        VARCHAR(20)                              COMMENT '手机号',
  `status`       TINYINT(1)       NOT NULL DEFAULT 1      COMMENT '账号状态：1=正常，0=禁用',
  `deleted`      TINYINT(1)       NOT NULL DEFAULT 0      COMMENT '逻辑删除：0=正常，1=已删除',
  `create_time`  DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`  DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_role` (`role`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='系统用户表（管理员/传承人/普通用户统一登录）';


-- ============================================================
-- ② 传承人业务档案表（与 sys_user 1:1）
-- ============================================================
CREATE TABLE IF NOT EXISTS `inheritor_profile` (
  `id`              BIGINT UNSIGNED  NOT NULL AUTO_INCREMENT COMMENT '档案ID，主键',
  `user_id`         BIGINT UNSIGNED  NOT NULL                COMMENT '关联 sys_user.id（逻辑外键，1:1）',
  `real_name`       VARCHAR(64)      NOT NULL                COMMENT '真实姓名',
  `gender`          TINYINT(1)                               COMMENT '性别：0=女，1=男，2=保密',
  `birth_date`      DATE                                     COMMENT '出生日期',
  `id_card`         VARCHAR(18)                              COMMENT '身份证号（加密存储）',
  `region_code`     VARCHAR(20)                              COMMENT '所属地区编码（逻辑外键 sys_region.code）',
  `address`         VARCHAR(256)                             COMMENT '详细地址',
  `level`           ENUM('NATIONAL','PROVINCIAL','MUNICIPAL','COUNTY') COMMENT '传承人级别',
  `specialty`       VARCHAR(512)                             COMMENT '技艺特长（简述）',
  `bio`             TEXT                                     COMMENT '个人简介/从艺经历（富文本）',
  `honor`           TEXT                                     COMMENT '所获荣誉与成就（富文本）',
  `cert_url`        VARCHAR(512)                             COMMENT '资质证明文件 URL',
  `apply_status`    ENUM('PENDING','APPROVED','REJECTED') NOT NULL DEFAULT 'PENDING' COMMENT '入驻审核状态',
  `apply_remark`    VARCHAR(512)                             COMMENT '审核备注（驳回原因等）',
  `follower_count`  INT UNSIGNED     NOT NULL DEFAULT 0      COMMENT '粉丝数（冗余缓存）',
  `view_count`      INT UNSIGNED     NOT NULL DEFAULT 0      COMMENT '主页浏览量（冗余缓存）',
  `deleted`         TINYINT(1)       NOT NULL DEFAULT 0      COMMENT '逻辑删除',
  `create_time`     DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`     DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id` (`user_id`),
  KEY `idx_region_code` (`region_code`),
  KEY `idx_apply_status` (`apply_status`),
  KEY `idx_level` (`level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='传承人业务档案表（与 sys_user 1:1，记录传承人专属业务信息）';


-- ============================================================
-- ③ 普通用户业务档案表（与 sys_user 1:1）
-- ============================================================
CREATE TABLE IF NOT EXISTS `user_profile` (
  `id`           BIGINT UNSIGNED  NOT NULL AUTO_INCREMENT COMMENT '档案ID，主键',
  `user_id`      BIGINT UNSIGNED  NOT NULL                COMMENT '关联 sys_user.id（逻辑外键，1:1）',
  `real_name`    VARCHAR(64)                              COMMENT '真实姓名（选填）',
  `gender`       TINYINT(1)                               COMMENT '性别：0=女，1=男，2=保密',
  `birth_date`   DATE                                     COMMENT '出生日期（选填）',
  `region_code`  VARCHAR(20)                              COMMENT '所在地区编码（逻辑外键 sys_region.code）',
  `bio`          VARCHAR(512)                             COMMENT '个人简介',
  `deleted`      TINYINT(1)       NOT NULL DEFAULT 0      COMMENT '逻辑删除',
  `create_time`  DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`  DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='普通用户业务档案表（与 sys_user 1:1，记录用户个人信息）';


-- ============================================================
-- ④ 地区字典表（山东省三级行政区划，支持树形结构）
-- ============================================================
CREATE TABLE IF NOT EXISTS `sys_region` (
  `id`          BIGINT UNSIGNED  NOT NULL AUTO_INCREMENT COMMENT '主键',
  `code`        VARCHAR(20)      NOT NULL                COMMENT '行政区划编码（国标，如 370000/370100/370102）',
  `name`        VARCHAR(64)      NOT NULL                COMMENT '地区名称',
  `parent_code` VARCHAR(20)                              COMMENT '父级区划编码（顶级为 NULL，即山东省）',
  `level`       TINYINT(1)       NOT NULL                COMMENT '层级：1=省，2=市，3=区/县',
  `sort_order`  INT              NOT NULL DEFAULT 0      COMMENT '排序权重',
  `longitude`   DECIMAL(10,6)                            COMMENT '地图经度（用于非遗文化地图）',
  `latitude`    DECIMAL(10,6)                            COMMENT '地图纬度（用于非遗文化地图）',
  `create_time` DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`),
  KEY `idx_parent_code` (`parent_code`),
  KEY `idx_level` (`level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='山东省行政区划字典表（支持省/市/区县三级树形结构）';


-- ============================================================
-- ⑤ 非遗类别字典表
-- ============================================================
CREATE TABLE IF NOT EXISTS `sys_category` (
  `id`          BIGINT UNSIGNED  NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name`        VARCHAR(64)      NOT NULL                COMMENT '类别名称（如：传统技艺、传统美术）',
  `parent_id`   BIGINT UNSIGNED                          COMMENT '父类ID（支持二级分类，0或NULL为顶级）',
  `icon`        VARCHAR(512)                             COMMENT '类别图标 URL',
  `sort_order`  INT              NOT NULL DEFAULT 0      COMMENT '排序权重',
  `description` VARCHAR(512)                             COMMENT '类别描述',
  `deleted`     TINYINT(1)       NOT NULL DEFAULT 0      COMMENT '逻辑删除',
  `create_time` DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='非物质文化遗产类别字典表（传统技艺/传统美术/民俗等十大类）';


-- ============================================================
-- ⑥ 非遗级别字典表
-- ============================================================
CREATE TABLE IF NOT EXISTS `sys_level` (
  `id`          BIGINT UNSIGNED  NOT NULL AUTO_INCREMENT COMMENT '主键',
  `code`        VARCHAR(20)      NOT NULL                COMMENT '级别编码（如：NATIONAL/PROVINCIAL/MUNICIPAL/COUNTY）',
  `name`        VARCHAR(64)      NOT NULL                COMMENT '级别名称（如：国家级、省级）',
  `sort_order`  INT              NOT NULL DEFAULT 0      COMMENT '排序权重（数字越小越高）',
  `deleted`     TINYINT(1)       NOT NULL DEFAULT 0      COMMENT '逻辑删除',
  `create_time` DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='非遗保护级别字典表（国家级/省级/市级/县级）';


-- ============================================================
-- ⑦ 标签字典表
-- ============================================================
CREATE TABLE IF NOT EXISTS `sys_tag` (
  `id`          BIGINT UNSIGNED  NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name`        VARCHAR(32)      NOT NULL                COMMENT '标签名称',
  `color`       VARCHAR(16)                              COMMENT '标签颜色（十六进制，如 #FF5733）',
  `sort_order`  INT              NOT NULL DEFAULT 0      COMMENT '排序权重',
  `deleted`     TINYINT(1)       NOT NULL DEFAULT 0      COMMENT '逻辑删除',
  `create_time` DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='非遗项目标签字典表（用于前端精准筛选）';


-- ============================================================
-- ⑧ 非遗项目主表
-- ============================================================
CREATE TABLE IF NOT EXISTS `ich_project` (
  `id`              BIGINT UNSIGNED  NOT NULL AUTO_INCREMENT COMMENT '项目ID，主键',
  `name`            VARCHAR(128)     NOT NULL                COMMENT '项目名称',
  `category_id`     BIGINT UNSIGNED  NOT NULL                COMMENT '所属类别ID（逻辑外键 sys_category.id）',
  `level_code`      VARCHAR(20)      NOT NULL                COMMENT '保护级别编码（逻辑外键 sys_level.code）',
  `region_code`     VARCHAR(20)      NOT NULL                COMMENT '所属地区编码（逻辑外键 sys_region.code）',
  `summary`         VARCHAR(512)                             COMMENT '项目简介',
  `history`         LONGTEXT                                 COMMENT '历史渊源（富文本）',
  `craft_process`   LONGTEXT                                 COMMENT '工艺流程（富文本）',
  `cover_image`     VARCHAR(512)                             COMMENT '封面图 URL',
  `protect_status`  ENUM('GOOD','NORMAL','ENDANGERED') NOT NULL DEFAULT 'NORMAL' COMMENT '保护状态：GOOD=良好，NORMAL=一般，ENDANGERED=濒危',
  `audit_status`    ENUM('DRAFT','PENDING','APPROVED','REJECTED') NOT NULL DEFAULT 'DRAFT' COMMENT '审核状态',
  `audit_remark`    VARCHAR(512)                             COMMENT '审核备注',
  `submitter_id`    BIGINT UNSIGNED                          COMMENT '提交者 sys_user.id（可为传承人或用户线索转正）',
  `view_count`      INT UNSIGNED     NOT NULL DEFAULT 0      COMMENT '浏览量（冗余缓存）',
  `collect_count`   INT UNSIGNED     NOT NULL DEFAULT 0      COMMENT '收藏数（冗余缓存）',
  `comment_count`   INT UNSIGNED     NOT NULL DEFAULT 0      COMMENT '评论数（冗余缓存）',
  `score_avg`       DECIMAL(3,1)     NOT NULL DEFAULT 0.0    COMMENT '平均评分（冗余缓存）',
  `longitude`       DECIMAL(10,6)                            COMMENT '地理经度（文化地图定位）',
  `latitude`        DECIMAL(10,6)                            COMMENT '地理纬度（文化地图定位）',
  `deleted`         TINYINT(1)       NOT NULL DEFAULT 0      COMMENT '逻辑删除',
  `create_time`     DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`     DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_category_id` (`category_id`),
  KEY `idx_level_code` (`level_code`),
  KEY `idx_region_code` (`region_code`),
  KEY `idx_protect_status` (`protect_status`),
  KEY `idx_audit_status` (`audit_status`),
  KEY `idx_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='非物质文化遗产项目主表（核心业务实体）';


-- ============================================================
-- ⑨ 项目-标签 关联表（多对多）
-- ============================================================
CREATE TABLE IF NOT EXISTS `ich_project_tag` (
  `id`         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `project_id` BIGINT UNSIGNED NOT NULL                COMMENT '非遗项目ID（逻辑外键 ich_project.id）',
  `tag_id`     BIGINT UNSIGNED NOT NULL                COMMENT '标签ID（逻辑外键 sys_tag.id）',
  `create_time` DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_project_tag` (`project_id`, `tag_id`),
  KEY `idx_tag_id` (`tag_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='非遗项目-标签 多对多关联表';


-- ============================================================
-- ⑩ 项目-传承人 绑定关联表（多对多）
-- ============================================================
CREATE TABLE IF NOT EXISTS `ich_project_inheritor` (
  `id`            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `project_id`    BIGINT UNSIGNED NOT NULL                COMMENT '非遗项目ID（逻辑外键 ich_project.id）',
  `inheritor_id`  BIGINT UNSIGNED NOT NULL                COMMENT '传承人档案ID（逻辑外键 inheritor_profile.id）',
  `is_primary`    TINYINT(1)      NOT NULL DEFAULT 0      COMMENT '是否为代表性传承人：1=是，0=否',
  `create_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '绑定时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_project_inheritor` (`project_id`, `inheritor_id`),
  KEY `idx_inheritor_id` (`inheritor_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='非遗项目与传承人的绑定关联表（多对多）';


-- ============================================================
-- ⑪ 传承谱系师徒关系表（核心难点）
-- ============================================================
CREATE TABLE IF NOT EXISTS `inheritor_lineage` (
  `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `master_id`      BIGINT UNSIGNED NOT NULL                COMMENT '师傅的传承人档案ID（逻辑外键 inheritor_profile.id）',
  `apprentice_id`  BIGINT UNSIGNED NOT NULL                COMMENT '徒弟的传承人档案ID（逻辑外键 inheritor_profile.id）',
  `project_id`     BIGINT UNSIGNED NOT NULL                COMMENT '关联的非遗项目ID（逻辑外键 ich_project.id）；同一师傅可在不同项目收不同徒弟',
  `start_year`     YEAR                                    COMMENT '拜师年份',
  `end_year`       YEAR                                    COMMENT '师徒关系结束年份（NULL=延续中）',
  `relation_desc`  VARCHAR(512)                            COMMENT '关系描述（如：正式收徒、学艺启蒙等）',
  `create_time`    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_master_apprentice_project` (`master_id`, `apprentice_id`, `project_id`),
  -- 查询热点索引：按项目查询完整谱系图
  KEY `idx_project_master` (`project_id`, `master_id`),
  -- 查询热点索引：按徒弟查询其所有师承关系
  KEY `idx_apprentice_id` (`apprentice_id`),
  -- 查询热点索引：按师傅查询其所有徒弟
  KEY `idx_master_id` (`master_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='传承谱系师徒关系表（核心：master_id=师傅，apprentice_id=徒弟，project_id=所属项目）';


-- ============================================================
-- ⑫ 非遗多媒体资料表
-- ============================================================
CREATE TABLE IF NOT EXISTS `ich_media` (
  `id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `project_id`   BIGINT UNSIGNED                         COMMENT '关联非遗项目ID（可为NULL，表示传承人个人资料）',
  `uploader_id`  BIGINT UNSIGNED NOT NULL                COMMENT '上传者 sys_user.id',
  `type`         ENUM('IMAGE','VIDEO','DOCUMENT') NOT NULL COMMENT '资料类型：IMAGE=图片，VIDEO=视频，DOCUMENT=文献档案',
  `title`        VARCHAR(128)                            COMMENT '资料标题',
  `description`  VARCHAR(512)                            COMMENT '资料描述',
  `file_url`     VARCHAR(512)    NOT NULL                COMMENT '文件存储 URL',
  `file_name`    VARCHAR(256)                            COMMENT '原始文件名',
  `file_size`    BIGINT UNSIGNED                         COMMENT '文件大小（字节）',
  `duration`     INT UNSIGNED                            COMMENT '视频/音频时长（秒，非视频类为 NULL）',
  `cover_url`    VARCHAR(512)                            COMMENT '视频封面图 URL',
  `audit_status` ENUM('PENDING','APPROVED','REJECTED') NOT NULL DEFAULT 'PENDING' COMMENT '审核状态',
  `audit_remark` VARCHAR(512)                            COMMENT '审核备注',
  `sort_order`   INT             NOT NULL DEFAULT 0      COMMENT '排序权重',
  `deleted`      TINYINT(1)      NOT NULL DEFAULT 0      COMMENT '逻辑删除',
  `create_time`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
  `update_time`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_project_id` (`project_id`),
  KEY `idx_uploader_id` (`uploader_id`),
  KEY `idx_type_audit` (`type`, `audit_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='非遗多媒体资料表（图片/视频/文献，统一管理）';


-- ============================================================
-- ⑬ 工艺流程步骤表（项目的图文步骤拆解）
-- ============================================================
CREATE TABLE IF NOT EXISTS `ich_craft_step` (
  `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `project_id`  BIGINT UNSIGNED NOT NULL                COMMENT '关联非遗项目ID（逻辑外键 ich_project.id）',
  `step_no`     INT             NOT NULL                COMMENT '步骤序号（从1开始）',
  `title`       VARCHAR(128)    NOT NULL                COMMENT '步骤标题',
  `content`     TEXT                                    COMMENT '步骤详细描述（富文本）',
  `image_url`   VARCHAR(512)                            COMMENT '步骤配图 URL',
  `create_time` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_project_step` (`project_id`, `step_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='非遗工艺流程步骤表（图文并茂的结构化制作步骤）';


-- ============================================================
-- ⑭ 活动表
-- ============================================================
CREATE TABLE IF NOT EXISTS `ich_activity` (
  `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `title`          VARCHAR(128)    NOT NULL                COMMENT '活动标题',
  `type`           ENUM('EXHIBITION','WORKSHOP','TRAINING','OTHER') NOT NULL DEFAULT 'OTHER' COMMENT '活动类型：EXHIBITION=展览，WORKSHOP=体验工坊，TRAINING=培训课程',
  `project_id`     BIGINT UNSIGNED                         COMMENT '关联非遗项目ID（可为NULL，表示综合活动）',
  `organizer_id`   BIGINT UNSIGNED                         COMMENT '主办传承人ID（若无则为管理员发布）',
  `description`    TEXT                                    COMMENT '活动详情（富文本）',
  `cover_image`    VARCHAR(512)                            COMMENT '活动封面图 URL',
  `start_time`     DATETIME        NOT NULL                COMMENT '活动开始时间',
  `end_time`       DATETIME        NOT NULL                COMMENT '活动结束时间',
  `location`       VARCHAR(256)                            COMMENT '活动地点',
  `region_code`    VARCHAR(20)                             COMMENT '所属地区编码',
  `max_capacity`   INT UNSIGNED                            COMMENT '活动最大人数限制（NULL=不限制）',
  `enrolled_count` INT UNSIGNED    NOT NULL DEFAULT 0      COMMENT '已报名人数（冗余缓存）',
  `checked_count`  INT UNSIGNED    NOT NULL DEFAULT 0      COMMENT '实际签到人数（冗余缓存）',
  `status`         ENUM('DRAFT','PUBLISHED','CANCELLED','FINISHED') NOT NULL DEFAULT 'DRAFT' COMMENT '活动状态',
  `deleted`        TINYINT(1)      NOT NULL DEFAULT 0      COMMENT '逻辑删除',
  `create_time`    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_project_id` (`project_id`),
  KEY `idx_status_time` (`status`, `start_time`),
  KEY `idx_region_code` (`region_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='非遗活动表（展览/体验工坊/培训课程）';


-- ============================================================
-- ⑮ 活动报名表
-- ============================================================
CREATE TABLE IF NOT EXISTS `ich_enrollment` (
  `id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `activity_id`  BIGINT UNSIGNED NOT NULL                COMMENT '关联活动ID（逻辑外键 ich_activity.id）',
  `user_id`      BIGINT UNSIGNED NOT NULL                COMMENT '报名用户ID（逻辑外键 sys_user.id）',
  `real_name`    VARCHAR(64)                             COMMENT '报名人真实姓名',
  `phone`        VARCHAR(20)                             COMMENT '报名联系电话',
  `remark`       VARCHAR(256)                            COMMENT '备注信息',
  `status`       ENUM('PENDING','APPROVED','REJECTED','CANCELLED') NOT NULL DEFAULT 'PENDING' COMMENT '报名审核状态',
  `checked_in`   TINYINT(1)      NOT NULL DEFAULT 0      COMMENT '是否已签到：0=未签到，1=已签到',
  `check_in_time` DATETIME                               COMMENT '签到时间',
  `qr_code`      VARCHAR(512)                            COMMENT '活动电子凭证（二维码 URL 或内容）',
  `create_time`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
  `update_time`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_activity_user` (`activity_id`, `user_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='活动报名表（含签到状态与电子凭证）';


-- ============================================================
-- ⑯ 传承日志表（传承人的博客/日记）
-- ============================================================
CREATE TABLE IF NOT EXISTS `inheritor_log` (
  `id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `inheritor_id` BIGINT UNSIGNED NOT NULL                COMMENT '传承人档案ID（逻辑外键 inheritor_profile.id）',
  `title`        VARCHAR(128)    NOT NULL                COMMENT '日志标题',
  `content`      LONGTEXT        NOT NULL                COMMENT '日志内容（富文本）',
  `project_id`   BIGINT UNSIGNED                         COMMENT '关联非遗项目ID（可选）',
  `images`       TEXT                                    COMMENT '图片URL列表（JSON数组）',
  `status`       TINYINT(1)      NOT NULL DEFAULT 1      COMMENT '状态：1=公开，0=私密',
  `deleted`      TINYINT(1)      NOT NULL DEFAULT 0      COMMENT '逻辑删除',
  `create_time`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_inheritor_id` (`inheritor_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='传承日志表（传承人的日常传习记录/技艺心得）';



-- ============================================================
-- ⑰ 传承人作品档案表
-- ============================================================
CREATE TABLE IF NOT EXISTS `inheritor_artwork` (
  `id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `inheritor_id` BIGINT UNSIGNED NOT NULL                COMMENT '传承人档案ID（逻辑外键 inheritor_profile.id）',
  `project_id`   BIGINT UNSIGNED                         COMMENT '关联非遗项目ID（可选）',
  `title`        VARCHAR(128)    NOT NULL                COMMENT '作品名称',
  `description`  TEXT                                    COMMENT '作品描述',
  `images`       TEXT                                    COMMENT '作品图片 URL 列表（JSON 数组存储）',
  `create_year`  YEAR                                    COMMENT '创作年份',
  `view_count`   INT UNSIGNED    NOT NULL DEFAULT 0      COMMENT '浏览量（冗余缓存）',
  `deleted`      TINYINT(1)      NOT NULL DEFAULT 0      COMMENT '逻辑删除',
  `create_time`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_inheritor_id` (`inheritor_id`),
  KEY `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='传承人作品档案表（结构化作品登记与图片展示）';


-- ============================================================
-- ⑱ 传承人动态表（朋友圈功能）
-- ============================================================
CREATE TABLE IF NOT EXISTS `inheritor_post` (
  `id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `inheritor_id` BIGINT UNSIGNED NOT NULL                COMMENT '传承人档案ID（逻辑外键 inheritor_profile.id）',
  `content`      VARCHAR(2000)   NOT NULL                COMMENT '动态文字内容',
  `images`       TEXT                                    COMMENT '动态图片 URL 列表（JSON 数组，最多9张）',
  `like_count`   INT UNSIGNED    NOT NULL DEFAULT 0      COMMENT '点赞数（冗余缓存）',
  `deleted`      TINYINT(1)      NOT NULL DEFAULT 0      COMMENT '逻辑删除',
  `create_time`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  `update_time`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_inheritor_id` (`inheritor_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='传承人动态表（类朋友圈，发布非遗相关日常动态）';


-- ============================================================
-- ⑲ 评论表（统一评论模型，支持多业务对象）
-- ============================================================
CREATE TABLE IF NOT EXISTS `uc_comment` (
  `id`            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `target_type`   ENUM('PROJECT','ARTWORK','POST','LOG') NOT NULL COMMENT '评论目标类型',
  `target_id`     BIGINT UNSIGNED NOT NULL               COMMENT '评论目标ID',
  `user_id`       BIGINT UNSIGNED NOT NULL               COMMENT '评论者 sys_user.id',
  `parent_id`     BIGINT UNSIGNED                        COMMENT '父评论ID（NULL=顶级评论，非NULL=回复）',
  `content`       VARCHAR(1000)   NOT NULL               COMMENT '评论内容',
  `score`         TINYINT UNSIGNED                       COMMENT '评分（1-5星，仅 PROJECT 类型有效）',
  `status`        TINYINT(1)      NOT NULL DEFAULT 1     COMMENT '状态：1=正常，0=已屏蔽',
  `deleted`       TINYINT(1)      NOT NULL DEFAULT 0     COMMENT '逻辑删除',
  `create_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
  `update_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_target` (`target_type`, `target_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='统一评论表（支持非遗项目/作品/动态等多类型评论与评分）';


-- ============================================================
-- ⑳ 收藏表
-- ============================================================
CREATE TABLE IF NOT EXISTS `uc_collection` (
  `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`     BIGINT UNSIGNED NOT NULL               COMMENT '收藏者 sys_user.id',
  `target_type` ENUM('PROJECT','ARTWORK','INHERITOR') NOT NULL COMMENT '收藏目标类型',
  `target_id`   BIGINT UNSIGNED NOT NULL               COMMENT '收藏目标ID',
  `create_time` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_target` (`user_id`, `target_type`, `target_id`),
  KEY `idx_target` (`target_type`, `target_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='用户收藏表（支持非遗项目/作品/传承人收藏）';


-- ============================================================
-- ㉑ 关注表（用户关注传承人）
-- ============================================================
CREATE TABLE IF NOT EXISTS `uc_follow` (
  `id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `follower_id`  BIGINT UNSIGNED NOT NULL               COMMENT '粉丝（关注者）sys_user.id',
  `inheritor_id` BIGINT UNSIGNED NOT NULL               COMMENT '被关注的传承人档案ID（逻辑外键 inheritor_profile.id）',
  `create_time`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '关注时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_follower_inheritor` (`follower_id`, `inheritor_id`),
  KEY `idx_inheritor_id` (`inheritor_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='用户关注传承人关系表';


-- ============================================================
-- ㉒ 在线咨询/问答表
-- ============================================================
CREATE TABLE IF NOT EXISTS `uc_consultation` (
  `id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`      BIGINT UNSIGNED NOT NULL               COMMENT '提问用户 sys_user.id',
  `inheritor_id` BIGINT UNSIGNED NOT NULL               COMMENT '被咨询的传承人档案ID（逻辑外键 inheritor_profile.id）',
  `project_id`   BIGINT UNSIGNED                        COMMENT '关联的非遗项目ID（可选）',
  `question`     VARCHAR(1000)   NOT NULL               COMMENT '咨询问题内容',
  `answer`       TEXT                                   COMMENT '传承人回复内容（NULL=未回复）',
  `answer_time`  DATETIME                               COMMENT '回复时间',
  `status`       ENUM('PENDING','ANSWERED','CLOSED') NOT NULL DEFAULT 'PENDING' COMMENT '问答状态',
  `deleted`      TINYINT(1)      NOT NULL DEFAULT 0     COMMENT '逻辑删除',
  `create_time`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提问时间',
  `update_time`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_inheritor_id` (`inheritor_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='在线咨询/问答表（用户向传承人提问，传承人回复）';


-- ============================================================
-- ㉓ 非遗线索上报表
-- ============================================================
CREATE TABLE IF NOT EXISTS `ich_clue` (
  `id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `reporter_id`  BIGINT UNSIGNED NOT NULL               COMMENT '上报用户 sys_user.id',
  `name`         VARCHAR(128)    NOT NULL               COMMENT '非遗线索名称',
  `category_id`  BIGINT UNSIGNED                        COMMENT '所属类别ID（可选）',
  `region_code`  VARCHAR(20)                            COMMENT '所属地区编码',
  `description`  TEXT                                   COMMENT '线索描述（历史背景、现状等）',
  `images`       TEXT                                   COMMENT '线索图片 URL 列表（JSON 数组）',
  `contact_info` VARCHAR(256)                           COMMENT '上报人联系方式',
  `status`       ENUM('PENDING','APPROVED','REJECTED') NOT NULL DEFAULT 'PENDING' COMMENT '审核状态',
  `audit_remark` VARCHAR(512)                           COMMENT '审核备注/驳回原因',
  `auditor_id`   BIGINT UNSIGNED                        COMMENT '审核管理员 sys_user.id',
  `audit_time`   DATETIME                               COMMENT '审核时间',
  `deleted`      TINYINT(1)      NOT NULL DEFAULT 0     COMMENT '逻辑删除',
  `create_time`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上报时间',
  `update_time`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_reporter_id` (`reporter_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='非遗线索上报表（公众上报新发现的非遗线索，待管理员审核）';


-- ============================================================
-- ㉔ UGC 内容共建表（用户上传老照片/分享故事）
-- ============================================================
CREATE TABLE IF NOT EXISTS `uc_ugc_content` (
  `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`     BIGINT UNSIGNED NOT NULL               COMMENT '上传用户 sys_user.id',
  `project_id`  BIGINT UNSIGNED NOT NULL               COMMENT '关联的非遗项目ID',
  `type`        ENUM('PHOTO','STORY') NOT NULL          COMMENT '内容类型：PHOTO=老照片，STORY=小故事',
  `content`     TEXT                                   COMMENT '文字内容（故事/描述）',
  `images`      TEXT                                   COMMENT '图片 URL 列表（JSON 数组）',
  `status`      TINYINT(1)      NOT NULL DEFAULT 1     COMMENT '状态：1=正常，0=隐藏',
  `deleted`     TINYINT(1)      NOT NULL DEFAULT 0     COMMENT '逻辑删除',
  `create_time` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  `update_time` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_project_id` (`project_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='UGC用户共建内容表（用户在项目详情页上传老照片或分享家乡故事）';


-- ============================================================
-- ㉕ 系统消息/通知表
-- ============================================================
CREATE TABLE IF NOT EXISTS `sys_notification` (
  `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `receiver_id` BIGINT UNSIGNED NOT NULL               COMMENT '接收者 sys_user.id',
  `type`        ENUM('SYSTEM','AUDIT_RESULT','ACTIVITY_REMIND','FOLLOW_UPDATE','CONSULTATION_REPLY','CLUE_RESULT') NOT NULL COMMENT '通知类型',
  `title`       VARCHAR(128)    NOT NULL               COMMENT '通知标题',
  `content`     VARCHAR(1000)   NOT NULL               COMMENT '通知内容',
  `target_type` VARCHAR(32)                            COMMENT '关联业务对象类型（如 CLUE/ACTIVITY/PROJECT）',
  `target_id`   BIGINT UNSIGNED                        COMMENT '关联业务对象ID',
  `is_read`     TINYINT(1)      NOT NULL DEFAULT 0     COMMENT '是否已读：0=未读，1=已读',
  `create_time` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
  PRIMARY KEY (`id`),
  KEY `idx_receiver_read` (`receiver_id`, `is_read`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='系统消息/通知表（审核结果/活动提醒/关注更新/咨询回复等）';


-- ============================================================
-- ㉖ 公告表
-- ============================================================
CREATE TABLE IF NOT EXISTS `sys_announcement` (
  `id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `title`        VARCHAR(128)    NOT NULL               COMMENT '公告标题',
  `content`      TEXT            NOT NULL               COMMENT '公告内容（富文本）',
  `target_role`  ENUM('ALL','ADMIN','INHERITOR','USER') NOT NULL DEFAULT 'ALL' COMMENT '目标受众角色',
  `publisher_id` BIGINT UNSIGNED NOT NULL               COMMENT '发布者 sys_user.id（管理员）',
  `is_top`       TINYINT(1)      NOT NULL DEFAULT 0     COMMENT '是否置顶',
  `status`       TINYINT(1)      NOT NULL DEFAULT 1     COMMENT '状态：1=发布，0=草稿',
  `deleted`      TINYINT(1)      NOT NULL DEFAULT 0     COMMENT '逻辑删除',
  `create_time`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_target_role` (`target_role`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='系统公告表（面向全平台或特定角色发布）';


-- ============================================================
-- ㉗ 轮播图配置表
-- ============================================================
CREATE TABLE IF NOT EXISTS `sys_banner` (
  `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `title`       VARCHAR(128)                           COMMENT '轮播图标题/描述',
  `image_url`   VARCHAR(512)    NOT NULL               COMMENT '轮播图片 URL',
  `link_url`    VARCHAR(512)                           COMMENT '点击跳转链接（可选）',
  `target_type` VARCHAR(32)                            COMMENT '关联目标类型（如 PROJECT）',
  `target_id`   BIGINT UNSIGNED                        COMMENT '关联目标ID',
  `sort_order`  INT             NOT NULL DEFAULT 0     COMMENT '排序权重',
  `status`      TINYINT(1)      NOT NULL DEFAULT 1     COMMENT '状态：1=启用，0=停用',
  `deleted`     TINYINT(1)      NOT NULL DEFAULT 0     COMMENT '逻辑删除',
  `create_time` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_status_sort` (`status`, `sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='首页轮播图配置表';


-- ============================================================
-- ㉘ 浏览记录表（用于热门排行与用户活跃度统计）
-- ============================================================
CREATE TABLE IF NOT EXISTS `uc_view_record` (
  `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`     BIGINT UNSIGNED                        COMMENT '浏览用户ID（NULL=匿名访客）',
  `target_type` ENUM('PROJECT','INHERITOR','ARTWORK') NOT NULL COMMENT '浏览目标类型',
  `target_id`   BIGINT UNSIGNED NOT NULL               COMMENT '浏览目标ID',
  `ip`          VARCHAR(64)                            COMMENT '访客IP（用于去重统计）',
  `create_time` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '浏览时间',
  PRIMARY KEY (`id`),
  KEY `idx_target` (`target_type`, `target_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='内容浏览记录表（支持热门排行与活跃度趋势统计）';

-- ============================================================
--  ✅ Schema 生成完毕
--  共 28 张表，覆盖三角色 RBAC、传承谱系图谱、地域字典、
--  非遗项目、多媒体资料、活动报名、社区互动全部业务场景。
-- ============================================================
