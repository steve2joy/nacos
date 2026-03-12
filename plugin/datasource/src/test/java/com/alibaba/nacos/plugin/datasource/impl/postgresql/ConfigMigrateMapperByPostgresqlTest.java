/*
 * Copyright 1999-2024 Alibaba Group Holding Ltd.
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

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ConfigMigrateMapperByPostgresqlTest {
    
    private MapperContext context;
    
    private ConfigMigrateMapperByPostgresql mapper;
    
    @BeforeEach
    void setUp() {
        mapper = new ConfigMigrateMapperByPostgresql();
        context = new MapperContext(0, 100);
    }
    
    @Test
    void testGetTableName() {
        assertEquals(TableConstant.MIGRATE_CONFIG, mapper.getTableName());
    }
    
    @Test
    void testGetDataSource() {
        assertEquals(DataSourceConstant.POSTGRESQL, mapper.getDataSource());
    }
    
    @Test
    void testFindConfigIdNeedInsertMigrate() {
        context.putWhereParameter(FieldConstant.ID, 10L);
        MapperResult mapperResult = mapper.findConfigIdNeedInsertMigrate(context);
        assertEquals("SELECT ci.id FROM config_info ci WHERE ci.tenant_id = '' AND NOT EXISTS "
                + " ( SELECT 1 FROM config_info ci2 WHERE ci2.data_id = ci.data_id AND ci2.group_id = ci.group_id "
                + "AND ci2.tenant_id = 'public' ) AND ci.id > ? ORDER BY ci.id OFFSET 0 ROWS FETCH NEXT ? ROWS ONLY",
                mapperResult.getSql());
        assertArrayEquals(new Object[] {10L, 100}, mapperResult.getParamList().toArray());
    }
    
    @Test
    void testMigrateConfigInsertByIds() {
        context.putWhereParameter(FieldConstant.ID, 11L);
        context.putWhereParameter(FieldConstant.SRC_USER, "nacos");
        context.putWhereParameter(FieldConstant.TARGET_ID, 22L);
        MapperResult mapperResult = mapper.migrateConfigInsertByIds(context);
        assertEquals("INSERT INTO config_info (id, data_id, group_id, content, md5, src_user, src_ip, app_name, "
                + "tenant_id, c_desc, type, encrypted_data_key) select ?, data_id, group_id, content, md5, ?, src_ip, "
                + "app_name, 'public', c_desc, type, encrypted_data_key from config_info WHERE id = ? ",
                mapperResult.getSql());
        assertArrayEquals(new Object[] {11L, "nacos", 22L}, mapperResult.getParamList().toArray());
    }
}
