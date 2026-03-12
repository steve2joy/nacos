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

class TenantCapacityMapperByPostgresqlTest {
    
    private static final String TENANT_ID = "tenantId";
    
    private MapperContext context;
    
    private TenantCapacityMapperByPostgresql mapper;
    
    private final Object modified = new Timestamp(System.currentTimeMillis());
    
    @BeforeEach
    void setUp() {
        mapper = new TenantCapacityMapperByPostgresql();
        context = new MapperContext();
        context.putUpdateParameter(FieldConstant.GMT_MODIFIED, modified);
        context.putWhereParameter(FieldConstant.TENANT_ID, TENANT_ID);
        context.putWhereParameter(FieldConstant.USAGE, 1);
    }
    
    @Test
    void testGetTableName() {
        assertEquals(TableConstant.TENANT_CAPACITY, mapper.getTableName());
    }
    
    @Test
    void testGetDataSource() {
        assertEquals(DataSourceConstant.POSTGRESQL, mapper.getDataSource());
    }
    
    @Test
    void testIncrementUsageWithDefaultQuotaLimit() {
        MapperResult mapperResult = mapper.incrementUsageWithDefaultQuotaLimit(context);
        assertEquals(
                "UPDATE tenant_capacity SET usage = usage + 1, gmt_modified = ? WHERE tenant_id = ? AND usage < ? AND quota = 0",
                mapperResult.getSql());
        assertArrayEquals(new Object[] {modified, TENANT_ID, 1}, mapperResult.getParamList().toArray());
    }
    
    @Test
    void testGetCapacityList4CorrectUsage() {
        context.putWhereParameter(FieldConstant.ID, 1L);
        context.putWhereParameter(FieldConstant.LIMIT_SIZE, 10);
        MapperResult mapperResult = mapper.getCapacityList4CorrectUsage(context);
        assertEquals("SELECT id, tenant_id FROM tenant_capacity WHERE id>? OFFSET 0 ROWS FETCH NEXT ? ROWS ONLY",
                mapperResult.getSql());
        assertArrayEquals(new Object[] {1L, 10}, mapperResult.getParamList().toArray());
    }
    
    @Test
    void testInsertTenantCapacity() {
        context.putUpdateParameter(FieldConstant.TENANT_ID, TENANT_ID);
        context.putUpdateParameter(FieldConstant.QUOTA, "quota");
        context.putUpdateParameter(FieldConstant.MAX_SIZE, 1);
        context.putUpdateParameter(FieldConstant.MAX_AGGR_COUNT, 3);
        context.putUpdateParameter(FieldConstant.MAX_AGGR_SIZE, 10);
        context.putUpdateParameter(FieldConstant.GMT_CREATE, new Timestamp(System.currentTimeMillis()));
        MapperResult mapperResult = mapper.insertTenantCapacity(context);
        assertEquals("INSERT INTO tenant_capacity (tenant_id, quota, usage, max_size, max_aggr_count, max_aggr_size, "
                + "gmt_create, gmt_modified) SELECT ?, ?, count(*), ?, ?, ?, ?, ? FROM config_info WHERE tenant_id=?",
                mapperResult.getSql());
    }
}
