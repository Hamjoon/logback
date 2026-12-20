package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;

public class ContextUtil_getFilenamePatternCollisionMap_3_STest {

    @Test
    public void testGetFilenamePatternCollisionMap() {
        // Create a fresh Context instance
        Context context = new ContextBase();

        // Initially the context should not contain the collision map
        assertNull("Collision map should not exist before first call",
                context.getObject(CoreConstants.FILENAME_PATTERN_COLLISION_MAP));

        // First invocation must create and store a new map
        Map<String, FileNamePattern> map1 = ContextUtil.getFilenamePatternCollisionMap(context);
        assertNotNull("Returned map must not be null", map1);
        assertTrue("Newly created map should be empty", map1.isEmpty());

        // The map must now be stored inside the context under the proper key
        Object stored = context.getObject(CoreConstants.FILENAME_PATTERN_COLLISION_MAP);
        assertSame("Stored map should be the same instance returned", map1, stored);

        // Add a dummy entry to the map
        FileNamePattern fnp = new FileNamePattern("test-%d{yyyy-MM-dd}.log", context);
        map1.put("testKey", fnp);

        // Subsequent calls must return the same map instance with the entry preserved
        Map<String, FileNamePattern> map2 = ContextUtil.getFilenamePatternCollisionMap(context);
        assertSame("Subsequent call should return the same map instance", map1, map2);
        assertEquals("Map should contain exactly one entry", 1, map2.size());
        assertSame("The stored FileNamePattern should be the same instance", fnp, map2.get("testKey"));
    }
}
