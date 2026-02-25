package com.techblog.apijson;

import apijson.RequestMethod;
import apijson.framework.APIJSONController;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 真实 APIJSON 通用查询控制器
 * 继承腾讯 APIJSON 框架的 APIJSONController，提供零代码 CRUD 能力
 *
 * 支持的 APIJSON 标准接口：
 * - POST /apijson/get    通用查询（单条/列表/关联查询）
 * - POST /apijson/head   通用计数
 * - POST /apijson/gets   需登录的查询（安全模式）
 * - POST /apijson/heads  需登录的计数（安全模式）
 * - POST /apijson/post   新增数据
 * - POST /apijson/put    修改数据
 * - POST /apijson/delete 删除数据
 *
 * 请求示例（APIJSON 标准格式）：
 * 查询单条: {"sys_user":{"id":1}}
 * 查询列表: {"[]":{"sys_user":{"@column":"id,username,nickname"},"page":0,"count":10}}
 * 计数:     {"sys_user":{"status":1}}
 */
@Slf4j
@RestController
@RequestMapping("/apijson")
public class ApiJsonController extends APIJSONController<Long> {

    @Override
    public String getRequestURL() {
        return "/apijson";
    }

    /** 通用查询 - 不需要登录 */
    @PostMapping("/get")
    public String get(@RequestBody String request, HttpSession session) {
        return super.get(request, session);
    }

    /** 通用计数 - 不需要登录 */
    @PostMapping("/head")
    public String head(@RequestBody String request, HttpSession session) {
        return super.head(request, session);
    }

    /** 安全查询 - 需要登录 */
    @PostMapping("/gets")
    public String gets(@RequestBody String request, HttpSession session) {
        return super.gets(request, session);
    }

    /** 安全计数 - 需要登录 */
    @PostMapping("/heads")
    public String heads(@RequestBody String request, HttpSession session) {
        return super.heads(request, session);
    }

    /** 新增 */
    @PostMapping("/post")
    public String post(@RequestBody String request, HttpSession session) {
        return super.post(request, session);
    }

    /** 修改 */
    @PostMapping("/put")
    public String put(@RequestBody String request, HttpSession session) {
        return super.put(request, session);
    }

    /** 删除 */
    @PostMapping("/delete")
    public String delete(@RequestBody String request, HttpSession session) {
        return super.delete(request, session);
    }

    /** 统一 CRUD 入口 */
    @PostMapping("/crud")
    public String crud(@RequestBody String request, HttpSession session) {
        return super.crud(request, session);
    }
}
