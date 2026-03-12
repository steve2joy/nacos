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

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConfigInfoTagMapperByPostgresqlTest {
    
    private MapperContext context;
    
    private ConfigInfoTagMapperByPostgresql mapper;
    
    @BeforeEach
    void setUp() {
        mapper = new ConfigInfoTagMapperByPostgresql();
        context = new MapperContext(0, 5);
    }
    
    @Test
    void testGetTableName() {
        assertEquals(TableConstant.CONFIG_INFO_TAG, mapper.getTableName());
    }
    
    @Test
    void testGetDataSource() {
        assertEquals(DataSourceConstant.POSTGRESQL, mapper.getDataSource());
    }
    
    @Test
    void testFindAllConfigInfoTagForDumpAllFetchRows() {
        MapperResult mapperResult = mapper.findAllConfigInfoTagForDumpAllFetchRows(context);
        assertEquals("SELECT t.id,data_id,group_id,tenant_id,tag_id,app_name,content,md5,gmt_modified "
                + "FROM ( SELECT id FROM config_info_tag ORDER BY id OFFSET 0 ROWS FETCH NEXT 5 ROWS ONLY ) g, "
                + "config_info_tag t WHERE g.id = t.id", mapperResult.getSql());
    }
    
    @Test
    void testUpdateConfigInfo4TagCas() {
        context.putUpdateParameter(FieldConstant.CONTENT, "content");
        context.putUpdateParameter(FieldConstant.MD5, "md5");
        context.putUpdateParameter(FieldConstant.SRC_IP, "1.1.1.1");
        context.putUpdateParameter(FieldConstant.SRC_USER, "nacos");
        context.putUpdateParameter(FieldConstant.GMT_MODIFIED, new java.sql.Timestamp(System.currentTimeMillis()));
        context.putUpdateParameter(FieldConstant.APP_NAME, "app");
        context.putWhereParameter(FieldConstant.DATA_ID, "dataId");
        context.putWhereParameter(FieldConstant.GROUP_ID, "group");
        context.putWhereParameter(FieldConstant.TENANT_ID, "tenant");
        context.putWhereParameter(FieldConstant.TAG_ID, "tag");
        context.putWhereParameter(FieldConstant.MD5, "oldMd5");
        MapperResult mapperResult = mapper.updateConfigInfo4TagCas(context);
        assertEquals("UPDATE config_info_tag SET content = ?, md5 = ?, src_ip = ?,src_user = ?,gmt_modified = ?,app_name = ? "
                + "WHERE data_id = ? AND group_id = ? AND tenant_id = ? AND tag_id = ? AND (md5 = ? OR md5 IS NULL OR md5 = '')",
                mapperResult.getSql());
    }
}
