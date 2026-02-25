package com.techblog.apijson;

import apijson.framework.APIJSONCreator;
import apijson.orm.Parser;
import apijson.orm.SQLConfig;

/**
 * APIJSON Creator - 工厂类，创建自定义的 Parser 和 SQLConfig
 */
public class DemoCreator extends APIJSONCreator<Long> {

    @Override
    public Parser<Long> createParser() {
        return new DemoParser();
    }

    @Override
    public SQLConfig createSQLConfig() {
        return new DemoSQLConfig();
    }
}
