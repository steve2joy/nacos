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

import com.alibaba.nacos.common.utils.CollectionUtils;
import com.alibaba.nacos.plugin.datasource.constants.DataSourceConstant;
import com.alibaba.nacos.plugin.datasource.constants.FieldConstant;
import com.alibaba.nacos.plugin.datasource.constants.TableConstant;
import com.alibaba.nacos.plugin.datasource.model.MapperContext;
import com.alibaba.nacos.plugin.datasource.model.MapperResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigTagsRelationMapperByPostgresqlTest {
    
    private MapperContext context;
    
    private ConfigTagsRelationMapperByPostgresql mapper;
    
    private final String[] tagArr = new String[] {"tag1", "tag2"};
    
    @BeforeEach
    void setUp() {
        mapper = new ConfigTagsRelationMapperByPostgresql();
        context = new MapperContext(0, 5);
        context.putWhereParameter(FieldConstant.TENANT_ID, "tenantId");
        context.putWhereParameter(FieldConstant.TAG_ARR, tagArr);
    }
    
    @Test
    void testGetTableName() {
        assertEquals(TableConstant.CONFIG_TAGS_RELATION, mapper.getTableName());
    }
    
    @Test
    void testGetDataSource() {
        assertEquals(DataSourceConstant.POSTGRESQL, mapper.getDataSource());
    }
    
    @Test
    void testFindConfigInfo4PageFetchRows() {
        MapperResult mapperResult = mapper.findConfigInfo4PageFetchRows(context);
        assertTrue(mapperResult.getSql().contains("STRING_AGG(DISTINCT d.tag_name, ',') as config_tags"));
        assertTrue(mapperResult.getSql().contains("OFFSET 0 ROWS FETCH NEXT 5 ROWS ONLY"));
        List<Object> list = CollectionUtils.list("tenantId");
        list.addAll(Arrays.asList(tagArr));
        assertArrayEquals(list.toArray(), mapperResult.getParamList().toArray());
    }
    
    @Test
    void testFindConfigInfoLike4PageFetchRows() {
        context.putWhereParameter(FieldConstant.TYPE, new String[] {"yaml", "json"});
        MapperResult mapperResult = mapper.findConfigInfoLike4PageFetchRows(context);
        assertTrue(mapperResult.getSql().contains("STRING_AGG(DISTINCT d.tag_name, ',') as config_tags"));
        assertTrue(mapperResult.getSql().contains("OFFSET 0 ROWS FETCH NEXT 5 ROWS ONLY"));
    }
}
