package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Test for {@link ContextBase#initCollisionMaps()}.
 */
public class ContextBase_initCollisionMaps_5_STest {

    /**
     * Subclass that exposes the protected {@code initCollisionMaps()} method.
     */
    static class TestableContext extends ContextBase {
        void callInitCollisionMaps() {
            super.initCollisionMaps();
        }
    }

    @Test
    public void testInitCollisionMaps() throws Exception {
        // Arrange – create a fresh context and invoke the method under test
        TestableContext ctx = new TestableContext();
        ctx.callInitCollisionMaps();

        // Act – obtain the private collision map via reflection
        java.lang.reflect.Field collisionMapField = ContextBase.class.getDeclaredField("collisionMap");
        collisionMapField.setAccessible(true);
        Object mapObj = collisionMapField.get(ctx);

        // Assert – the map must be non‑null, of type Map and initially empty
        assertNotNull("collisionMap should be initialized", mapObj);
        assertTrue("collisionMap should be a Map", mapObj instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> collisionMap = (Map<String, Object>) mapObj;
        assertTrue("collisionMap should be empty after initCollisionMaps()", collisionMap.isEmpty());

        // Act – add an object to the context
        String key = "testKey";
        Object value = new Object();
        ctx.putObject(key, value);

        // Assert – the collision map must now contain the entry
        assertTrue("collisionMap should contain the key after putObject()", collisionMap.containsKey(key));
        assertSame("collisionMap should map the key to the same object", value, collisionMap.get(key));
    }
}
