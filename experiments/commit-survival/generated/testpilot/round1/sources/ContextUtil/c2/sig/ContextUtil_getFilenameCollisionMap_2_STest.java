package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link ContextUtil#getFilenameCollisionMap(Context)}.
 */
public class ContextUtil_getFilenameCollisionMap_2_STest {

    @Test
    public void testGetFilenameCollisionMap() {
        // Arrange: create a fresh Context instance
        Context context = new ContextBase();

        // Act: obtain the collision map for the first time
        Map<String, String> firstMap = ContextUtil.getFilenameCollisionMap(context);

        // Assert: the map should be non‑null and initially empty
        assertNotNull("The returned map must not be null", firstMap);
        assertTrue("The map should be empty on first retrieval", firstMap.isEmpty());

        // Act: put a value into the map
        firstMap.put("testFile.log", "testFile.1.log");

        // Retrieve the map again
        Map<String, String> secondMap = ContextUtil.getFilenameCollisionMap(context);

        // Assert: the same map instance is returned and contains the previously added entry
        assertSame("Subsequent calls must return the same map instance", firstMap, secondMap);
        assertEquals("The previously stored entry must be present", "testFile.1.log",
                secondMap.get("testFile.log"));

        // Additionally verify that the map is stored in the context under the expected key
        Object stored = context.getObject(CoreConstants.FILENAME_COLLISION_MAP);
        assertSame("The map stored in the context must be the same instance", firstMap, stored);
    }
}
