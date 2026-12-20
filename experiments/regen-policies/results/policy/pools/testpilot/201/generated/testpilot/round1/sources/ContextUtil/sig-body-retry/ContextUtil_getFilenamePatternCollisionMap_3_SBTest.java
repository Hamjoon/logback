package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ContextUtil_getFilenamePatternCollisionMap_3_SBTest {

    @Test
    public void testGetFilenamePatternCollisionMap() {
        // 1. Null context should yield null
        assertNull(ContextUtil.getFilenamePatternCollisionMap(null));

        // 2. Context with a populated map should return the same map instance
        Context mockContextWithMap = Mockito.mock(Context.class);
        Map<String, FileNamePattern> expectedMap = new HashMap<>();
        FileNamePattern pattern = new FileNamePattern("test-%d{yyyy-MM-dd}.log", null);
        expectedMap.put("myKey", pattern);
        // Use the literal key that ContextUtil uses internally
        Mockito.when(mockContextWithMap.getObject("RFA_FILENAME_PATTERN_COLLISION_MAP"))
               .thenReturn(expectedMap);

        Map<String, FileNamePattern> actualMap = ContextUtil.getFilenamePatternCollisionMap(mockContextWithMap);
        assertSame("The map returned should be the exact instance stored in the context", expectedMap, actualMap);
        assertEquals("Map should contain the expected entry", pattern, actualMap.get("myKey"));

        // 3. Context that does not contain the map (returns null) should also yield null
        Context mockContextWithoutMap = Mockito.mock(Context.class);
        Mockito.when(mockContextWithoutMap.getObject("RFA_FILENAME_PATTERN_COLLISION_MAP"))
               .thenReturn(null);
        assertNull("When the context does not hold a map, the method should return null",
                ContextUtil.getFilenamePatternCollisionMap(mockContextWithoutMap));
    }
}
