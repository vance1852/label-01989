package com.techblog.apijson;

import apijson.RequestMethod;
import apijson.framework.APIJSONSQLConfig;

/**
 * APIJSON SQL 配置 - 连接 PostgreSQL
 * 继承 APIJSONSQLConfig，配置数据库连接信息
 *
 * APIJSON 在 [] 数组查询中要求表名使用 PascalCase（首字母大写），
 * 通过 TABLE_KEY_MAP 将 PascalCase 映射到实际的 snake_case SQL 表名。
 */
public class DemoSQLConfig extends APIJSONSQLConfig<Long> {

    // 从环境变量或默认值获取数据库配置
    private static String DB_HOST = System.getenv("DB_HOST") != null ? System.getenv("DB_HOST") : "localhost";
    private static String DB_PORT = System.getenv("DB_PORT") != null ? System.getenv("DB_PORT") : "5432";
    private static String DB_NAME = System.getenv("DB_NAME") != null ? System.getenv("DB_NAME") : "tech_blog";
    private static String DB_USER = System.getenv("DB_USER") != null ? System.getenv("DB_USER") : "postgres";
    private static String DB_PASS = System.getenv("DB_PASS") != null ? System.getenv("DB_PASS") : "18675306";

    static {
        DEFAULT_DATABASE = DATABASE_POSTGRESQL;
        DEFAULT_SCHEMA = "public";

        // APIJSON 在 [] 数组查询中要求 PascalCase 表名
        // 映射 PascalCase → 实际 SQL 表名（snake_case）
        TABLE_KEY_MAP.put("Sys_user", "sys_user");
        TABLE_KEY_MAP.put("Blog_article", "blog_article");
        TABLE_KEY_MAP.put("Blog_category", "blog_category");
        TABLE_KEY_MAP.put("Blog_comment", "blog_comment");
        TABLE_KEY_MAP.put("Blog_tag", "blog_tag");
        TABLE_KEY_MAP.put("Blog_article_tag", "blog_article_tag");
        TABLE_KEY_MAP.put("Operation_log", "operation_log");
    }

    public DemoSQLConfig() {
        super();
    }

    public DemoSQLConfig(RequestMethod method) {
        super(method);
    }

    public DemoSQLConfig(RequestMethod method, int count, int page) {
        super(method, count, page);
    }

    @Override
    public String getDBVersion() {
        return "16.0"; // PostgreSQL 16
    }

    @Override
    public String getDBUri() {
        return "jdbc:postgresql://" + DB_HOST + ":" + DB_PORT + "/" + DB_NAME;
    }

    @Override
    public String getDBAccount() {
        return DB_USER;
    }

    @Override
    public String getDBPassword() {
        return DB_PASS;
    }

    @Override
    public String getConfigDatabase() {
        return DB_NAME;
    }

    @Override
    public String getConfigSchema() {
        return "public";
    }

    @Override
    public String getSQLDatabase() {
        return DB_NAME;
    }

    @Override
    public String getSQLSchema() {
        return "public";
    }
}
