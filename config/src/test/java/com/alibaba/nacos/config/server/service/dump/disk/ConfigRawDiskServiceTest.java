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

package com.alibaba.nacos.config.server.service.dump.disk;

import com.alibaba.nacos.api.exception.runtime.NacosRuntimeException;
import com.alibaba.nacos.common.pathencoder.PathEncoderManager;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ConfigRawDiskServiceTest {
    
    /**
     * 测试获取文件路径.
     */
    @Test
    void testTargetFile() throws NoSuchMethodException, IllegalAccessException, InvocationTargetException {
        Method method = ConfigRawDiskService.class.getDeclaredMethod("targetFile", String.class, String.class,
                String.class);
        method.setAccessible(true);
        File result = (File) method.invoke(null, "aaaa-dsaknkf", "aaaa.dsaknkf", "aaaa:dsaknkf");
        // 分解路径
        Path path = Paths.get(result.getPath());
        Path parent = path.getParent();
        Path grandParent = parent.getParent();
        // 获取最后三段路径
        String lastSegment = path.getFileName().toString();
        String secondLastSegment = parent.getFileName().toString();
        String thirdLastSegment = grandParent.getFileName().toString();
        assertEquals(PathEncoderManager.getInstance().encode("aaaa:dsaknkf"), thirdLastSegment);
        assertEquals(PathEncoderManager.getInstance().encode("aaaa.dsaknkf"), secondLastSegment);
        assertEquals(PathEncoderManager.getInstance().encode("aaaa-dsaknkf"), lastSegment);
    }
    
    @Test
    void testTargetFileWithInvalidParam() {
        assertThrows(NacosRuntimeException.class, () -> ConfigRawDiskService.targetFile("../aaa", "testG", "testNS"));
        assertThrows(NacosRuntimeException.class, () -> ConfigRawDiskService.targetFile("testD", "../aaa", "testNS"));
        assertThrows(NacosRuntimeException.class, () -> ConfigRawDiskService.targetFile("testD", "testG", "../aaa"));
    }
    
    /**
     * 测试获取beta文件路径.
     */
    @Test
    void testTargetGrayFile() throws NoSuchMethodException, IllegalAccessException, InvocationTargetException {
        Method method = ConfigRawDiskService.class.getDeclaredMethod("targetGrayFile", String.class, String.class,
                String.class, String.class);
        method.setAccessible(true);
        File result = (File) method.invoke(null, "data345678", "group3456", "tenant1234", "graynem4567");
        // 分解路径
        Path path = Paths.get(result.getPath());
        Path parent = path.getParent();
        Path grandParent = parent.getParent();
        Path grand2Parent = grandParent.getParent();
        
        // 获取最后三段路径
        String fourthLastSegment = grand2Parent.getFileName().toString();
        assertEquals(fourthLastSegment, "tenant1234");
        String thirdLastSegment = grandParent.getFileName().toString();
        assertEquals(PathEncoderManager.getInstance().encode("group3456"), thirdLastSegment);
        String secondLastSegment = parent.getFileName().toString();
        assertEquals(PathEncoderManager.getInstance().encode("data345678"), secondLastSegment);
        String lastSegment = path.getFileName().toString();
        assertEquals("graynem4567", lastSegment);
        
    }
    
}
