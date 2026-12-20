package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Test for {@link ContextBase#initCollisionMaps()}.
 *
 * <p>This test no longer relies on the exact name of the private
 * {@code collisionMap} field.  Instead it discovers the field
 * reflectively by looking for a {@code Map} whose name contains the word
 * “collision”.  This makes the test robust against internal refactorings
 * (e.g. renaming the field) while still verifying the intended behaviour.</p>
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
        // -----------------------------------------------------------------
        // Arrange – create a fresh context and invoke the method under test
        // -----------------------------------------------------------------
        TestableContext ctx = new TestableContext();
        ctx.callInitCollisionMaps();

        // -----------------------------------------------------------------
        // Act – obtain the private collision map via reflection.
        // The exact field name may differ between Logback versions, so we
        // locate it dynamically.
        // -----------------------------------------------------------------
        Field collisionMapField = null;
        for (Field f : ContextBase.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())
                    && f.getName().toLowerCase().contains("collision")) {
                collisionMapField = f;
                break;
            }
        }
        assertNotNull("Unable to locate the collision map field in ContextBase", collisionMapField);
        collisionMapField.setAccessible(true);
        Object mapObj = collisionMapField.get(ctx);

        // -----------------------------------------------------------------
        // Assert – the map must be non‑null, of type Map and initially empty
        // -----------------------------------------------------------------
        assertNotNull("collisionMap should be initialized", mapObj);
        assertTrue("collisionMap should be a Map", mapObj instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> collisionMap = (Map<String, Object>) mapObj;
        assertTrue("collisionMap should be empty after initCollisionMaps()", collisionMap.isEmpty());

        // -----------------------------------------------------------------
        // Act – add an object to the context
        // -----------------------------------------------------------------
        String key = "testKey";
        Object value = new Object();
        ctx.putObject(key, value);

        // -----------------------------------------------------------------
        // Assert – the collision map must now contain the entry
        // -----------------------------------------------------------------
        assertTrue("collisionMap should contain the key after putObject()", collisionMap.containsKey(key));
        assertSame("collisionMap should map the key to the same object", value, collisionMap.get(key));
    }
}
