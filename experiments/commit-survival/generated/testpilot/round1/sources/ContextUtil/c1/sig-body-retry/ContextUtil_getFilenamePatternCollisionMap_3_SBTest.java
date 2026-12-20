package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link ContextUtil#getFilenamePatternCollisionMap(Context)}.
 */
public class ContextUtil_getFilenamePatternCollisionMap_3_SBTest {

    private static final String COLLISION_MAP_KEY = "RFA_FILENAME_PATTERN_COLLISION_MAP";

    @Test
    public void testGetFilenamePatternCollisionMap() {
        // 1. Null context should yield null.
        assertNull(ContextUtil.getFilenamePatternCollisionMap(null));

        // 2. Context present but without the map should also yield null.
        Context ctxWithoutMap = Mockito.mock(Context.class);
        Mockito.when(ctxWithoutMap.getObject(COLLISION_MAP_KEY))
               .thenReturn(null);
        assertNull(ContextUtil.getFilenamePatternCollisionMap(ctxWithoutMap));

        // 3. Context containing a map should return that exact map.
        Context ctxWithMap = Mockito.mock(Context.class);
        Map<String, FileNamePattern> expectedMap = new HashMap<>();

        // FileNamePattern requires a Context argument; we can reuse a mock.
        Context dummyContext = Mockito.mock(Context.class);
        FileNamePattern pattern = new FileNamePattern("test-%d{yyyy-MM-dd}.log", dummyContext);
        expectedMap.put("myKey", pattern);

        Mockito.when(ctxWithMap.getObject(COLLISION_MAP_KEY))
               .thenReturn(expectedMap);

        Map<String, FileNamePattern> actualMap = ContextUtil.getFilenamePatternCollisionMap(ctxWithMap);
        assertNotNull(actualMap);
        // The method returns the same instance stored in the context.
        assertSame(expectedMap, actualMap);
        // Verify the content of the map.
        assertThat(actualMap, Matchers.hasEntry("myKey", pattern));
    }
}
