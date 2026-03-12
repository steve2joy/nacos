/*
 * Copyright 1999-2023 Alibaba Group Holding Ltd.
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

package com.alibaba.nacos.plugin.auth.impl.persistence.handler.support;

import com.alibaba.nacos.persistence.constants.PersistenceConstant;
import com.alibaba.nacos.plugin.auth.impl.model.OffsetFetchResult;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * PostgresqlPageHandlerAdapterTest.
 *
 * @author huangKeMing
 */
class PostgresqlPageHandlerAdapterTest {
    
    private final PostgresqlPageHandlerAdapter adapter = new PostgresqlPageHandlerAdapter();
    
    @Test
    void testSupports() {
        assertTrue(adapter.supports(PersistenceConstant.POSTGRESQL));
    }
    
    @Test
    void testAddOffsetAndFetchNext() {
        OffsetFetchResult result = adapter.addOffsetAndFetchNext("SELECT * FROM users", new Object[] {"nacos"}, 2, 10);
        assertEquals("SELECT * FROM users OFFSET ? ROWS FETCH NEXT ? ROWS ONLY", result.getFetchSql());
        assertArrayEquals(new Object[] {"nacos", 10, 10}, result.getNewArgs());
    }
}
