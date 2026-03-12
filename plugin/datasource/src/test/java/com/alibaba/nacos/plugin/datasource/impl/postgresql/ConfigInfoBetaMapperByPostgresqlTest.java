/*
 * Copyright 1999-2022 Alibaba Group Holding Ltd.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.alibaba.nacos.plugin.datasource.impl.postgresql;

import com.alibaba.nacos.plugin.datasource.constants.DataSourceConstant;
import com.alibaba.nacos.plugin.datasource.constants.FieldConstant;
import com.alibaba.nacos.plugin.datasource.constants.TableConstant;
import com.alibaba.nacos.plugin.datasource.model.MapperContext;
import com.alibaba.nacos.plugin.datasource.model.MapperResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConfigInfoBetaMapperByPostgresqlTest {
    
    private MapperContext context;
    
    private ConfigInfoBetaMapperByPostgresql mapper;
    
    @BeforeEach
    void setUp() {
        mapper = new ConfigInfoBetaMapperByPostgresql();
        context = new MapperContext(0, 5);
    }
    
    @Test
    void testGetTableName() {
        assertEquals(TableConstant.CONFIG_INFO_BETA, mapper.getTableName());
    }
    
    @Test
    void testGetDataSource() {
        assertEquals(DataSourceConstant.POSTGRESQL, mapper.getDataSource());
    }
    
    @Test
    void testUpdateConfigInfo4BetaCas() {
        context.putUpdateParameter(FieldConstant.CONTENT, "newContent");
        context.putUpdateParameter(FieldConstant.MD5, "newMd5");
        context.putUpdateParameter(FieldConstant.BETA_IPS, "1.1.1.1");
        context.putUpdateParameter(FieldConstant.SRC_IP, "2.2.2.2");
        context.putUpdateParameter(FieldConstant.SRC_USER, "nacos");
        context.putUpdateParameter(FieldConstant.APP_NAME, "app");
        context.putWhereParameter(FieldConstant.DATA_ID, "dataId");
        context.putWhereParameter(FieldConstant.GROUP_ID, "group");
        context.putWhereParameter(FieldConstant.TENANT_ID, "tenant");
        context.putWhereParameter(FieldConstant.MD5, "oldMd5");
        MapperResult mapperResult = mapper.updateConfigInfo4BetaCas(context);
        assertEquals("UPDATE config_info_beta SET content = ?,md5 = ?,beta_ips = ?,src_ip = ?,src_user = ?,"
                + "gmt_modified = CURRENT_TIMESTAMP,app_name = ? WHERE data_id = ? AND group_id = ? AND tenant_id = ? "
                + "AND (md5 = ? OR md5 is null OR md5 = '')", mapperResult.getSql());
    }
    
    @Test
    void testFindAllConfigInfoBetaForDumpAllFetchRows() {
        MapperResult mapperResult = mapper.findAllConfigInfoBetaForDumpAllFetchRows(context);
        assertEquals("SELECT t.id,data_id,group_id,tenant_id,app_name,content,md5,gmt_modified,beta_ips,encrypted_data_key "
                + "FROM ( SELECT id FROM config_info_beta ORDER BY id OFFSET 0 ROWS FETCH NEXT 5 ROWS ONLY ) g, "
                + "config_info_beta t WHERE g.id = t.id", mapperResult.getSql());
        assertEquals(Arrays.asList(0, 5), mapperResult.getParamList());
    }
}
