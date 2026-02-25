package com.techblog.apijson;

import apijson.RequestMethod;
import apijson.framework.APIJSONApplication;
import apijson.framework.APIJSONCreator;
import apijson.orm.AbstractVerifier;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * APIJSON 框架初始化器
 * 在 Spring Boot 启动后初始化 APIJSON 框架，配置数据库连接和访问权限
 */
@Slf4j
@Component
@Order(1)
public class ApiJsonInitializer implements ApplicationRunner {

    @Override
    public void run(ApplicationArguments args) {
        log.info("========== 初始化 APIJSON 框架 ==========");
        try {
            // 注册自定义 Creator
            DemoCreator creator = new DemoCreator();
            APIJSONApplication.DEFAULT_APIJSON_CREATOR = creator;

            // 配置表的访问权限
            // ACCESS_MAP: tableName -> Map<RequestMethod, String[]>
            // String[] 是允许的角色列表: UNKNOWN(未登录), LOGIN(已登录), ADMIN(管理员)
            String[] publicRoles = {"UNKNOWN", "LOGIN", "ADMIN"};
            String[] loginRoles = {"LOGIN", "ADMIN"};
            String[] adminRoles = {"ADMIN"};

            // APIJSON 在 [] 数组查询中使用 PascalCase 表名
            // ACCESS_MAP 需要同时注册 PascalCase 和 lowercase 两种形式
            // PascalCase 用于 [] 数组查询，lowercase 用于单对象查询
            String[] tablesPascal = {
                "Sys_user", "Blog_article", "Blog_category",
                "Blog_comment", "Blog_tag", "Blog_article_tag", "Operation_log"
            };
            String[] tablesLower = {
                "sys_user", "blog_article", "blog_category",
                "blog_comment", "blog_tag", "blog_article_tag", "operation_log"
            };

            for (String table : tablesPascal) {
                Map<RequestMethod, String[]> accessConfig = new HashMap<>();
                accessConfig.put(RequestMethod.GET, publicRoles);
                accessConfig.put(RequestMethod.HEAD, publicRoles);
                accessConfig.put(RequestMethod.GETS, loginRoles);
                accessConfig.put(RequestMethod.HEADS, loginRoles);
                accessConfig.put(RequestMethod.POST, loginRoles);
                accessConfig.put(RequestMethod.PUT, loginRoles);
                accessConfig.put(RequestMethod.DELETE, adminRoles);
                AbstractVerifier.ACCESS_MAP.put(table, accessConfig);
            }
            for (String table : tablesLower) {
                Map<RequestMethod, String[]> accessConfig = new HashMap<>();
                // 所有表允许公开 GET 和 HEAD
                accessConfig.put(RequestMethod.GET, publicRoles);
                accessConfig.put(RequestMethod.HEAD, publicRoles);
                // 写操作需要登录
                accessConfig.put(RequestMethod.GETS, loginRoles);
                accessConfig.put(RequestMethod.HEADS, loginRoles);
                accessConfig.put(RequestMethod.POST, loginRoles);
                accessConfig.put(RequestMethod.PUT, loginRoles);
                accessConfig.put(RequestMethod.DELETE, adminRoles);
                AbstractVerifier.ACCESS_MAP.put(table, accessConfig);
            }

            // 初始化 APIJSON（false = 不从数据库加载 Access/Request 配置表）
            APIJSONApplication.init(false, creator);

            log.info("========== APIJSON 框架初始化完成 ==========");
        } catch (Exception e) {
            log.warn("APIJSON 初始化异常（不影响主业务）: {}", e.getMessage());
        }
    }
}
