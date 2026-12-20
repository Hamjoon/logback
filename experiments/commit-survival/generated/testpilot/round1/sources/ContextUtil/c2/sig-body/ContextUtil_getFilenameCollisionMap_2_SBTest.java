package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.Test;
import java.util.Map;
import java.util.HashMap;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextUtil_getFilenameCollisionMap_2_SBTest {

    @Test
    public void testGetFilenameCollisionMap() {
        // 1. Verify that a null context yields a null result
        assertNull("Expected null when context is null", ContextUtil.getFilenameCollisionMap(null));

        // 2. Verify that a non‑null context returns the map stored under the
        //    FA_FILENAME_COLLISION_MAP key
        @SuppressWarnings("unchecked")
        Map<String, String> expectedMap = new HashMap<>();
        expectedMap.put("key1", "value1");
        expectedMap.put("key2", "value2");

        // Create a mock Context
        Context mockContext = mock(Context.class);
        // Stub getObject to return our map when queried with the correct key
        when(mockContext.getObject(ContextUtil.FA_FILENAME_COLLISION_MAP)).thenReturn(expectedMap);

        // Invoke the method under test
        Map<String, String> actualMap = ContextUtil.getFilenameCollisionMap(mockContext);

        // Verify that the returned map is exactly the one we stored
        assertSame("The returned map should be the same instance stored in the context",
                expectedMap, actualMap);

        // Additionally, verify that the map contents are as expected
        assertEquals("Map size should match", 2, actualMap.size());
        assertEquals("value1", actualMap.get("key1"));
        assertEquals("value2", actualMap.get("key2"));

        // Verify that getObject was called exactly once with the proper key
        verify(mockContext, times(1)).getObject(ContextUtil.FA_FILENAME_COLLISION_MAP);
        verifyNoMoreInteractions(mockContext);
    }
}
