-- AI ENN Memory Gateway 数据库表结构

-- 内存记录表
CREATE TABLE IF NOT EXISTS memory_record (
    id          BIGSERIAL PRIMARY KEY,
    content     TEXT        NOT NULL,
    create_time TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_memory_record_create_time ON memory_record(create_time);

-- 添加更新时间触发器（自动更新 update_time）
CREATE OR REPLACE FUNCTION update_updated_time_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.update_time = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER update_memory_record_updated_time
    BEFORE UPDATE ON memory_record
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_time_column();

-- 注释
COMMENT ON TABLE memory_record IS '内存记录表';
COMMENT ON COLUMN memory_record.id IS '主键 ID';
COMMENT ON COLUMN memory_record.content IS '内存内容';
COMMENT ON COLUMN memory_record.create_time IS '创建时间';
COMMENT ON COLUMN memory_record.update_time IS '更新时间';
