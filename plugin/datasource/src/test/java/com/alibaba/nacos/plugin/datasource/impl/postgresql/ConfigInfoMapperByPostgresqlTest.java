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

import com.alibaba.nacos.common.utils.NamespaceUtil;
import com.alibaba.nacos.plugin.datasource.constants.ContextConstant;
import com.alibaba.nacos.plugin.datasource.constants.DataSourceConstant;
import com.alibaba.nacos.plugin.datasource.constants.FieldConstant;
import com.alibaba.nacos.plugin.datasource.constants.TableConstant;
import com.alibaba.nacos.plugin.datasource.model.MapperContext;
import com.alibaba.nacos.plugin.datasource.model.MapperResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Timestamp;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigInfoMapperByPostgresqlTest {
    
    private MapperContext context;
    
    private ConfigInfoMapperByPostgresql mapper;
    
    private final Timestamp startTime = new Timestamp(System.currentTimeMillis());
    
    @BeforeEach
    void setUp() {
        mapper = new ConfigInfoMapperByPostgresql();
        context = new MapperContext(0, 5);
        context.putWhereParameter(FieldConstant.TENANT_ID, "tenantId");
        context.putWhereParameter(FieldConstant.APP_NAME, "appName");
        context.putWhereParameter(FieldConstant.ID, "123");
        context.putWhereParameter(FieldConstant.LAST_MAX_ID, 100L);
        context.putWhereParameter(FieldConstant.START_TIME, startTime);
        context.putWhereParameter(FieldConstant.PAGE_SIZE, 5);
    }
    
    @Test
    void testGetTableName() {
        assertEquals(TableConstant.CONFIG_INFO, mapper.getTableName());
    }
    
    @Test
    void testGetDataSource() {
        assertEquals(DataSourceConstant.POSTGRESQL, mapper.getDataSource());
    }
    
    @Test
    void testFindConfigInfoByAppFetchRows() {
        MapperResult mapperResult = mapper.findConfigInfoByAppFetchRows(context);
        assertEquals("SELECT id,data_id,group_id,tenant_id,app_name,content FROM config_info WHERE tenant_id LIKE ? "
                + "AND app_name = ? OFFSET 0 ROWS FETCH NEXT 5 ROWS ONLY", mapperResult.getSql());
        assertArrayEquals(new Object[] {"tenantId", "appName"}, mapperResult.getParamList().toArray());
    }
    
    @Test
    void testFindAllConfigInfoFragment() {
        context.putContextParameter(ContextConstant.NEED_CONTENT, "true");
        MapperResult mapperResult = mapper.findAllConfigInfoFragment(context);
        assertEquals("SELECT id,data_id,group_id,tenant_id,app_name,content,md5,gmt_modified,type,encrypted_data_key "
                + "FROM config_info WHERE id > ? ORDER BY id ASC OFFSET 0 ROWS FETCH NEXT 5 ROWS ONLY",
                mapperResult.getSql());
    }
    
    @Test
    void testFindChangeConfig() {
        MapperResult mapperResult = mapper.findChangeConfig(context);
        assertEquals("SELECT id, data_id, group_id, tenant_id, app_name,md5, gmt_modified, encrypted_data_key "
                + "FROM config_info WHERE gmt_modified >= ? and id > ? order by id OFFSET 0 ROWS FETCH NEXT ? ROWS ONLY",
                mapperResult.getSql());
        assertArrayEquals(new Object[] {startTime, 100L, 5}, mapperResult.getParamList().toArray());
    }
    
    @Test
    void testFindConfigInfoBaseLikeFetchRows() {
        MapperResult mapperResult = mapper.findConfigInfoBaseLikeFetchRows(context);
        assertEquals("SELECT id,data_id,group_id,tenant_id,content FROM config_info WHERE  1=1 AND tenant_id='"
                + NamespaceUtil.getNamespaceDefaultId() + "'  OFFSET 0 ROWS FETCH NEXT 5 ROWS ONLY",
                mapperResult.getSql());
    }
    
    @Test
    void testFindConfigInfo4PageFetchRows() {
        MapperResult mapperResult = mapper.findConfigInfo4PageFetchRows(context);
        assertTrue(mapperResult.getSql().contains("STRING_AGG(b.tag_name, ',') as config_tags"));
        assertTrue(mapperResult.getSql().contains("OFFSET 0 ROWS FETCH NEXT 5 ROWS ONLY"));
        assertArrayEquals(new Object[] {"tenantId", "appName"}, mapperResult.getParamList().toArray());
    }
    
    @Test
    void testFindConfigInfoLike4PageFetchRows() {
        context.putWhereParameter(FieldConstant.TYPE, new String[] {"yaml", "json"});
        MapperResult mapperResult = mapper.findConfigInfoLike4PageFetchRows(context);
        assertTrue(mapperResult.getSql().contains("STRING_AGG(b.tag_name, ',') as config_tags"));
        assertTrue(mapperResult.getSql().contains("OFFSET 0 ROWS FETCH NEXT 5 ROWS ONLY"));
        assertArrayEquals(new Object[] {"tenantId", "appName", "yaml", "json"}, mapperResult.getParamList().toArray());
    }
    
    @Test
    void testFindAllConfigInfoFetchRows() {
        MapperResult mapperResult = mapper.findAllConfigInfoFetchRows(context);
        assertEquals("SELECT t.id,data_id,group_id,tenant_id,app_name,content,md5 FROM ( SELECT id FROM config_info "
                + "WHERE tenant_id LIKE ? ORDER BY id OFFSET ? ROWS FETCH NEXT ? ROWS ONLY ) g, config_info t WHERE g.id = t.id",
                mapperResult.getSql());
        assertArrayEquals(new Object[] {"tenantId", 0, 5}, mapperResult.getParamList().toArray());
    }
    
    @Test
    void testUpdateConfigInfoAtomicCas() {
        context.putUpdateParameter(FieldConstant.CONTENT, "content");
        context.putUpdateParameter(FieldConstant.MD5, "newMd5");
        context.putUpdateParameter(FieldConstant.SRC_IP, "1.1.1.1");
        context.putUpdateParameter(FieldConstant.SRC_USER, "nacos");
        context.putUpdateParameter(FieldConstant.APP_NAME, "appName");
        context.putUpdateParameter(FieldConstant.C_DESC, "desc");
        context.putUpdateParameter(FieldConstant.C_USE, "use");
        context.putUpdateParameter(FieldConstant.EFFECT, "effect");
        context.putUpdateParameter(FieldConstant.TYPE, "yaml");
        context.putUpdateParameter(FieldConstant.C_SCHEMA, "schema");
        context.putUpdateParameter(FieldConstant.ENCRYPTED_DATA_KEY, "key");
        context.putWhereParameter(FieldConstant.DATA_ID, "dataId");
        context.putWhereParameter(FieldConstant.GROUP_ID, "group");
        context.putWhereParameter(FieldConstant.MD5, "oldMd5");
        MapperResult mapperResult = mapper.updateConfigInfoAtomicCas(context);
        assertTrue(mapperResult.getSql().contains("gmt_modified=CURRENT_TIMESTAMP"));
    }
}
