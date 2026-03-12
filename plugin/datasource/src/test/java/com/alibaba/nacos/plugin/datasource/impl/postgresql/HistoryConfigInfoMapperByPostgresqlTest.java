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

import java.sql.Timestamp;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class HistoryConfigInfoMapperByPostgresqlTest {
    
    private MapperContext context;
    
    private HistoryConfigInfoMapperByPostgresql mapper;
    
    private final Timestamp startTime = new Timestamp(System.currentTimeMillis());
    
    @BeforeEach
    void setUp() {
        mapper = new HistoryConfigInfoMapperByPostgresql();
        context = new MapperContext(0, 5);
        context.putWhereParameter(FieldConstant.START_TIME, startTime);
        context.putWhereParameter(FieldConstant.LIMIT_SIZE, 6);
        context.putWhereParameter(FieldConstant.LAST_MAX_ID, 123L);
        context.putWhereParameter(FieldConstant.PAGE_SIZE, 5);
        context.putWhereParameter(FieldConstant.PUBLISH_TYPE, "formal");
    }
    
    @Test
    void testGetTableName() {
        assertEquals(TableConstant.HIS_CONFIG_INFO, mapper.getTableName());
    }
    
    @Test
    void testGetDataSource() {
        assertEquals(DataSourceConstant.POSTGRESQL, mapper.getDataSource());
    }
    
    @Test
    void testRemoveConfigHistory() {
        MapperResult mapperResult = mapper.removeConfigHistory(context);
        assertEquals("DELETE FROM his_config_info WHERE nid IN( SELECT nid FROM his_config_info WHERE gmt_modified < ? "
                + "OFFSET 0 ROWS FETCH NEXT ? ROWS ONLY)", mapperResult.getSql());
        assertArrayEquals(new Object[] {startTime, 6}, mapperResult.getParamList().toArray());
    }
    
    @Test
    void testFindDeletedConfig() {
        MapperResult mapperResult = mapper.findDeletedConfig(context);
        assertEquals("SELECT id, nid, data_id, group_id, app_name, content, md5, gmt_create, "
                + "gmt_modified, src_user, src_ip, op_type, tenant_id, publish_type,gray_name, ext_info, "
                + "encrypted_data_key FROM his_config_info WHERE op_type = 'D' AND publish_type = ? "
                + "and gmt_modified >= ? and nid > ? order by nid OFFSET 0 ROWS FETCH NEXT ? ROWS ONLY",
                mapperResult.getSql());
        assertArrayEquals(new Object[] {"formal", startTime, 123L, 5}, mapperResult.getParamList().toArray());
    }
}
