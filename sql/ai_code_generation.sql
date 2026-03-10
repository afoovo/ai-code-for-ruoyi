-- ----------------------------
-- AI 代码生成模块数据库表
-- ----------------------------

-- ----------------------------
-- 1. AI 代码生成会话表
-- ----------------------------
DROP TABLE IF EXISTS sys_ai_code_session;
CREATE TABLE sys_ai_code_session (
    session_id          BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '会话 ID',
    user_id             BIGINT          NOT NULL                 COMMENT '用户 ID',
    title               VARCHAR(200)    DEFAULT ''               COMMENT '会话标题',
    content             TEXT                                     COMMENT '会话内容（JSON 格式存储对话历史）',
    code_snapshot       MEDIUMTEXT                               COMMENT '当前上下文代码快照',
    project_path        VARCHAR(500)    DEFAULT ''               COMMENT '使用的项目路径',
    status              CHAR(1)         DEFAULT '0'              COMMENT '会话状态：0-活跃 1-归档',
    last_access_time    DATETIME                                 COMMENT '最后访问时间',
    generation_id       BIGINT          DEFAULT NULL             COMMENT '关联的生成记录 ID',
    create_by           VARCHAR(64)     DEFAULT ''               COMMENT '创建者',
    create_time         DATETIME                                 COMMENT '创建时间',
    update_by           VARCHAR(64)     DEFAULT ''               COMMENT '更新者',
    update_time         DATETIME                                 COMMENT '更新时间',
    remark              VARCHAR(500)    DEFAULT ''               COMMENT '备注',
    PRIMARY KEY (session_id),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_last_access_time (last_access_time)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='AI 代码生成会话表';

-- ----------------------------
-- 2. AI 代码生成记录表
-- ----------------------------
DROP TABLE IF EXISTS sys_ai_code_generation;
CREATE TABLE sys_ai_code_generation (
    generation_id       BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '生成记录 ID',
    session_id          BIGINT          NOT NULL                 COMMENT '会话 ID',
    user_id             BIGINT          NOT NULL                 COMMENT '用户 ID',
    prompt              TEXT            NOT NULL                 COMMENT '请求内容',
    response            MEDIUMTEXT                               COMMENT 'AI 响应内容',
    file_path           VARCHAR(500)    DEFAULT ''               COMMENT '生成的代码文件路径',
    code_content        MEDIUMTEXT                               COMMENT '生成的代码内容',
    code_type           CHAR(1)         DEFAULT '0'              COMMENT '代码类型：0-新增 1-修改 2-删除',
    status              CHAR(1)         DEFAULT '0'              COMMENT '执行状态：0-成功 1-失败',
    error_message       TEXT                                     COMMENT '错误信息',
    execution_time      BIGINT          DEFAULT 0                COMMENT '执行时间（毫秒）',
    model_name          VARCHAR(100)    DEFAULT ''               COMMENT '使用模型',
    token_usage         INT             DEFAULT 0                COMMENT 'Token 消耗',
    create_time         DATETIME                                 COMMENT '创建时间',
    PRIMARY KEY (generation_id),
    INDEX idx_session_id (session_id),
    INDEX idx_user_id (user_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='AI 代码生成记录表';

-- ----------------------------
-- 3. 菜单权限配置
-- ----------------------------
-- 先删除已存在的菜单（避免重复执行时报错）
DELETE FROM sys_menu WHERE menu_name = 'AI 代码生成' AND parent_id = 1;

-- AI 代码生成菜单（放在系统管理下，parent_id=1）
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
VALUES ('AI 代码生成', 1, 99, 'aicode', 'ai/code/index', NULL, 'AiCode', 1, 0, 'C', '0', '0', 'ai:code:list', 'code', 'admin', sysdate(), 'AI 代码生成菜单');

-- 获取 AI 代码生成菜单的 ID
SET @parentId = LAST_INSERT_ID();

-- 删除已存在的按钮权限
DELETE FROM sys_menu WHERE parent_id = @parentId;

-- AI 代码生成按钮权限
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
VALUES 
('AI 代码生成查询', @parentId, 1, '', NULL, NULL, '', 1, 0, 'F', '0', '0', 'ai:code:query', '#', 'admin', sysdate(), ''),
('AI 代码生成新增', @parentId, 2, '', NULL, NULL, '', 1, 0, 'F', '0', '0', 'ai:code:add', '#', 'admin', sysdate(), ''),
('AI 代码生成修改', @parentId, 3, '', NULL, NULL, '', 1, 0, 'F', '0', '0', 'ai:code:edit', '#', 'admin', sysdate(), ''),
('AI 代码生成删除', @parentId, 4, '', NULL, NULL, '', 1, 0, 'F', '0', '0', 'ai:code:remove', '#', 'admin', sysdate(), ''),
('AI 代码生成导出', @parentId, 5, '', NULL, NULL, '', 1, 0, 'F', '0', '0', 'ai:code:export', '#', 'admin', sysdate(), '');


-- ----------------------------
-- 5. 还原 SQL（删除 AI 代码生成模块）
-- ----------------------------
-- 删除菜单权限（需要先删除按钮权限，再删除菜单）
-- SET @menu_id = (SELECT menu_id FROM sys_menu WHERE path = 'aicode' AND parent_id = 1 LIMIT 1);
-- DELETE FROM sys_menu WHERE parent_id = @menu_id;
-- DELETE FROM sys_menu WHERE menu_id = @menu_id;

-- 删除数据表
-- DROP TABLE IF EXISTS sys_ai_code_generation;
-- DROP TABLE IF EXISTS sys_ai_code_session;