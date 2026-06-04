-- =====================================================================
-- 通用报销审批 Demo - PostgreSQL 数据库初始化脚本
--
-- 说明:
--   1. Flowable 6.x 在 Spring Boot 启动时会根据 application.properties 中
--      `flowable.database-schema-update=true` 自动创建并维护 ACT_* 系列表:
--        ACT_GE_*  通用 (属性、字节资源)
--        ACT_RE_*  流程定义、部署
--        ACT_RU_*  运行时 (执行实例、任务、变量、候选组)
--        ACT_HI_*  历史
--        ACT_ID_*  身份 (本 Demo 不使用 Flowable 自带身份模块,自己维护用户表)
--      这里只负责创建数据库 + 业务表 + 初始化用户。
--
-- 执行顺序:
--   step1) 连默认 postgres 库:psql -U postgres -h localhost -d postgres
--          只执行最上面 CREATE DATABASE 一段
--   step2) 切到新库: \c flowable_leave
--          执行业务表 + 初始化数据部分
-- =====================================================================

-- ========== Step 1: 建库(连 postgres 库执行) ==========
DROP DATABASE IF EXISTS flowable_leave;
CREATE DATABASE flowable_leave
    WITH ENCODING = 'UTF8'
         LC_COLLATE = 'C'
         LC_CTYPE = 'C'
         TEMPLATE = template0;

-- ========== Step 2: 切到 flowable_leave 后执行 ==========
-- \c flowable_leave

-- 业务表 1: 用户表(简化身份系统,登录靠下拉框切 userId)
CREATE TABLE IF NOT EXISTS t_user (
    user_id   VARCHAR(32) PRIMARY KEY,
    name      VARCHAR(64) NOT NULL,
    role      VARCHAR(32) NOT NULL
);
COMMENT ON TABLE  t_user      IS '简化用户表';
COMMENT ON COLUMN t_user.role IS 'ROLE_EMPLOYEE / ROLE_MANAGER / ROLE_FINANCE / ROLE_HR';

-- 业务表 2: 报销单
CREATE TABLE IF NOT EXISTS t_reimbursement (
    id          BIGSERIAL PRIMARY KEY,
    money       NUMERIC(12,2) NOT NULL,
    reason      VARCHAR(500),
    applicant   VARCHAR(32)   NOT NULL,
    proc_ins_id VARCHAR(64)   NOT NULL,
    status      VARCHAR(32)   NOT NULL,
    create_time TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_proc_ins_id UNIQUE (proc_ins_id)
);
CREATE INDEX IF NOT EXISTS idx_reim_applicant ON t_reimbursement (applicant);

COMMENT ON TABLE  t_reimbursement             IS '报销业务单';
COMMENT ON COLUMN t_reimbursement.money       IS '报销金额';
COMMENT ON COLUMN t_reimbursement.reason      IS '报销事由';
COMMENT ON COLUMN t_reimbursement.applicant   IS '发起人 user_id';
COMMENT ON COLUMN t_reimbursement.proc_ins_id IS '关联 Flowable 流程实例 ID';
COMMENT ON COLUMN t_reimbursement.status      IS '审批中 / 已通过 / 已驳回';

-- update_time 自动刷新
CREATE OR REPLACE FUNCTION trg_t_reimbursement_set_update_time()
RETURNS TRIGGER AS $$
BEGIN
    NEW.update_time := CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS t_reimbursement_update_time ON t_reimbursement;
CREATE TRIGGER t_reimbursement_update_time
    BEFORE UPDATE ON t_reimbursement
    FOR EACH ROW EXECUTE FUNCTION trg_t_reimbursement_set_update_time();

-- 初始化 4 个用户(对应需求 2 中的角色映射)
INSERT INTO t_user (user_id, name, role) VALUES
    ('zhangsan', '张三', 'ROLE_EMPLOYEE'),
    ('lisi',     '李四', 'ROLE_MANAGER'),
    ('wangwu',   '王五', 'ROLE_FINANCE'),
    ('zhaoliu', '赵六', 'ROLE_HR')
ON CONFLICT (user_id) DO NOTHING;
