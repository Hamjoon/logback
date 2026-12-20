package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ContextBase_initCollisionMaps_5_SBTest {

    /**
     * Subclass that makes the protected {@code initCollisionMaps()} method visible for testing.
     */
    private static class TestContext extends ContextBase {
        void invokeInitCollisionMaps() {
            super.initCollisionMaps();
        }
    }

    @Test
    public void testInitCollisionMaps() {
        // Arrange: create a fresh context
        TestContext ctx = new TestContext();

        // Pre‑condition: the collision‑map objects must not exist yet
        // Use the literal keys that ContextBase uses internally – the constants are not public in this version.
        assertNull("FA collision map should be null before init",
                ctx.getObject("FA_FILENAME_COLLISION_MAP"));
        assertNull("RFA collision map should be null before init",
                ctx.getObject("RFA_FILENAME_PATTERN_COLLISION_MAP"));

        // Act: initialise the collision maps
        ctx.invokeInitCollisionMaps();

        // Assert: the maps are now present
        Object faObj = ctx.getObject("FA_FILENAME_COLLISION_MAP");
        Object rfaObj = ctx.getObject("RFA_FILENAME_PATTERN_COLLISION_MAP");

        assertNotNull("FA collision map should be created", faObj);
        assertNotNull("RFA collision map should be created", rfaObj);

        // They must be HashMap instances of the expected generic types
        assertTrue("FA collision map should be a HashMap", faObj instanceof HashMap);
        assertTrue("RFA collision map should be a HashMap", rfaObj instanceof HashMap);

        // Verify the concrete generic types at runtime by performing type‑safe operations
        @SuppressWarnings("unchecked")
        Map<String, String> faMap = (Map<String, String>) faObj;
        @SuppressWarnings("unchecked")
        Map<String, FileNamePattern> rfaMap = (Map<String, FileNamePattern>) rfaObj;

        // Both maps should be empty immediately after creation
        assertTrue("FA map should be empty after init", faMap.isEmpty());
        assertTrue("RFA map should be empty after init", rfaMap.isEmpty());

        // Put a sample entry into each map and verify retrieval
        faMap.put("key1", "value1");
        assertEquals("value1", faMap.get("key1"));

        FileNamePattern pattern = new FileNamePattern("test-%d{yyyy-MM-dd}.log", ctx);
        rfaMap.put("key2", pattern);
        assertSame("Stored FileNamePattern should be retrievable", pattern, rfaMap.get("key2"));
    }
}
