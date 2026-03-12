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

class GroupCapacityMapperByPostgresqlTest {
    
    private MapperContext context;
    
    private GroupCapacityMapperByPostgresql mapper;
    
    private final Object modified = new Timestamp(System.currentTimeMillis());
    
    @BeforeEach
    void setUp() {
        mapper = new GroupCapacityMapperByPostgresql();
        context = new MapperContext(0, 5);
        context.putUpdateParameter(FieldConstant.GMT_MODIFIED, modified);
        context.putWhereParameter(FieldConstant.GROUP_ID, "group");
    }
    
    @Test
    void testGetTableName() {
        assertEquals(TableConstant.GROUP_CAPACITY, mapper.getTableName());
    }
    
    @Test
    void testGetDataSource() {
        assertEquals(DataSourceConstant.POSTGRESQL, mapper.getDataSource());
    }
    
    @Test
    void testSelectGroupInfoBySize() {
        context.putWhereParameter(FieldConstant.ID, 1L);
        MapperResult mapperResult = mapper.selectGroupInfoBySize(context);
        assertEquals("SELECT id, group_id FROM group_capacity WHERE id > ? OFFSET 0 ROWS FETCH NEXT ? ROWS ONLY",
                mapperResult.getSql());
        assertArrayEquals(new Object[] {1L, 5}, mapperResult.getParamList().toArray());
    }
    
    @Test
    void testUpdateUsageByWhere() {
        MapperResult mapperResult = mapper.updateUsageByWhere(context);
        assertEquals("UPDATE group_capacity SET usage = (SELECT count(*) FROM config_info "
                + "WHERE group_id=? AND tenant_id = 'public'), gmt_modified = ? WHERE group_id= ?",
                mapperResult.getSql());
        assertArrayEquals(new Object[] {"group", modified, "group"}, mapperResult.getParamList().toArray());
    }
}
