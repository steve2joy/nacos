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

class ConfigInfoGrayMapperByPostgresqlTest {
    
    private MapperContext context;
    
    private ConfigInfoGrayMapperByPostgresql mapper;
    
    @BeforeEach
    void setUp() {
        mapper = new ConfigInfoGrayMapperByPostgresql();
        context = new MapperContext(0, 5);
    }
    
    @Test
    void testGetTableName() {
        assertEquals(TableConstant.CONFIG_INFO_GRAY, mapper.getTableName());
    }
    
    @Test
    void testGetDataSource() {
        assertEquals(DataSourceConstant.POSTGRESQL, mapper.getDataSource());
    }
    
    @Test
    void testFindChangeConfig() {
        Timestamp startTime = new Timestamp(System.currentTimeMillis());
        context.putWhereParameter(FieldConstant.START_TIME, startTime);
        context.putWhereParameter(FieldConstant.LAST_MAX_ID, 100L);
        context.putWhereParameter(FieldConstant.PAGE_SIZE, 5);
        MapperResult mapperResult = mapper.findChangeConfig(context);
        assertEquals("SELECT id, data_id, group_id, tenant_id, app_name,content,gray_name,gray_rule,md5, gmt_modified, "
                + "encrypted_data_key FROM config_info_gray WHERE gmt_modified >= ? and id > ? order by id OFFSET 0 ROWS "
                + "FETCH NEXT ? ROWS ONLY", mapperResult.getSql());
        assertArrayEquals(new Object[] {startTime, 100L, 5}, mapperResult.getParamList().toArray());
    }
}
