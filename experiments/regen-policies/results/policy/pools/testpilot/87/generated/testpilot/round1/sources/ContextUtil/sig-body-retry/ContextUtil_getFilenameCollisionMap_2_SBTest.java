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
        // 1. Null context should yield null
        assertNull("When context is null the method must return null",
                ContextUtil.getFilenameCollisionMap(null));

        // 2. Context without the map attribute should also yield null
        Context emptyContext = mock(Context.class);
        // Use the literal key because the constant is not public
        when(emptyContext.getObject("FA_FILENAME_COLLISION_MAP")).thenReturn(null);
        assertNull("When the context does not contain the map the method must return null",
                ContextUtil.getFilenameCollisionMap(emptyContext));

        // 3. Context containing a map should return the exact same map instance
        Map<String, String> expectedMap = new HashMap<>();
        expectedMap.put("file1.log", "file1-1.log");
        expectedMap.put("file2.log", "file2-1.log");

        Context populatedContext = mock(Context.class);
        // Use the literal key here as well
        when(populatedContext.getObject("FA_FILENAME_COLLISION_MAP")).thenReturn(expectedMap);

        Map<String, String> actualMap = ContextUtil.getFilenameCollisionMap(populatedContext);
        assertSame("The returned map must be the same instance stored in the context",
                expectedMap, actualMap);
        assertEquals("The returned map must contain the expected entries",
                expectedMap, actualMap);
    }
}
