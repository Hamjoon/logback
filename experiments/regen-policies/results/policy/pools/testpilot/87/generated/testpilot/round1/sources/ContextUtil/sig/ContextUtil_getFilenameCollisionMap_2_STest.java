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
        // Arrange: a fresh Context with no pre‑existing filename‑collision map
        Context context = new ContextBase();

        // Pre‑condition: the map is not present in the context
        assertNull("Context should not contain a filename‑collision map initially",
                context.getObject(CoreConstants.FILENAME_COLLISION_MAP));

        // Act: first call should create and store a new map
        Map<String, String> firstMap = ContextUtil.getFilenameCollisionMap(context);

        // Assert: a non‑null, empty map is returned and stored in the context
        assertNotNull("The returned map must not be null", firstMap);
        assertTrue("The newly created map should be empty", firstMap.isEmpty());
        assertSame("The map stored in the context must be the same instance returned",
                firstMap, context.getObject(CoreConstants.FILENAME_COLLISION_MAP));

        // Act: second call should return the same map instance (no new map created)
        Map<String, String> secondMap = ContextUtil.getFilenameCollisionMap(context);

        // Assert: both calls return the identical map instance
        assertSame("Subsequent calls must return the same map instance", firstMap, secondMap);

        // Mutate the map and verify the change is visible through the second reference
        firstMap.put("testFile.log", "testFile-1.log");
        assertEquals("The mutation must be reflected in the map returned by the second call",
                "testFile-1.log", secondMap.get("testFile.log"));
    }
}
