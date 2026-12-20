package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ContextUtil_getFilenameCollisionMap_2_STest {

    @Test
    public void testGetFilenameCollisionMap() {
        // Arrange: create a fresh Context instance
        Context context = new ContextBase();

        // Act: first call should create and store a new map
        Map<String, String> firstMap = ContextUtil.getFilenameCollisionMap(context);
        assertNotNull("The returned map must not be null on first call", firstMap);
        assertTrue("The map should be initially empty", firstMap.isEmpty());

        // Populate the map with a test entry
        firstMap.put("testKey", "testValue");

        // Act: second call should return the same map instance stored in the context
        Map<String, String> secondMap = ContextUtil.getFilenameCollisionMap(context);
        assertSame("Subsequent calls must return the same map instance", firstMap, secondMap);
        assertEquals("The previously stored entry must be present", "testValue", secondMap.get("testKey"));

        // Verify that the map is indeed stored under the expected context key
        @SuppressWarnings("unchecked")
        Map<String, String> storedMap = (Map<String, String>) context.getObject(CoreConstants.FILENAME_COLLISION_MAP);
        assertSame("The map stored in the context must be the same instance returned by the utility method",
                firstMap, storedMap);
    }
}
