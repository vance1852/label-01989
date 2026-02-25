package com.techblog.apijson;

import apijson.RequestMethod;
import apijson.framework.APIJSONParser;
import apijson.orm.SQLConfig;

/**
 * APIJSON 解析器 - 自定义 Parser
 * 继承 APIJSONParser，可扩展自定义解析逻辑
 */
public class DemoParser extends APIJSONParser<Long> {

    public DemoParser() {
        super();
    }

    public DemoParser(RequestMethod method) {
        super(method);
    }

    public DemoParser(RequestMethod method, boolean needVerify) {
        super(method, needVerify);
    }

    @Override
    public SQLConfig createSQLConfig() {
        return new DemoSQLConfig();
    }
}
