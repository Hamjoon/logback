package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ContextUtil_getFilenamePatternCollisionMap_3_SBTest {

    @Test
    public void testGetFilenamePatternCollisionMap() {
        // 1. Null context should yield null
        assertNull(ContextUtil.getFilenamePatternCollisionMap(null));

        // 2. Context without the map attribute should also yield null
        Context ctxWithoutMap = Mockito.mock(Context.class);
        Mockito.when(ctxWithoutMap.getObject(ContextUtil.RFA_FILENAME_PATTERN_COLLISION_MAP))
               .thenReturn(null);
        assertNull(ContextUtil.getFilenamePatternCollisionMap(ctxWithoutMap));

        // 3. Context with a pre‑populated map should return the same map instance
        Context ctxWithMap = Mockito.mock(Context.class);
        Map<String, FileNamePattern> expectedMap = new HashMap<>();
        FileNamePattern mockPattern = Mockito.mock(FileNamePattern.class);
        expectedMap.put("myKey", mockPattern);
        Mockito.when(ctxWithMap.getObject(ContextUtil.RFA_FILENAME_PATTERN_COLLISION_MAP))
               .thenReturn(expectedMap);

        Map<String, FileNamePattern> actualMap = ContextUtil.getFilenamePatternCollisionMap(ctxWithMap);
        assertSame("The returned map should be the exact instance stored in the context", expectedMap, actualMap);
        assertEquals("Map should contain exactly one entry", 1, actualMap.size());
        assertThat(actualMap, hasEntry("myKey", mockPattern));
    }
}
