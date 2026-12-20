package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.ExecutorServiceUtil;
import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ContextBase_initCollisionMaps_5_STest {

    /**
     * Subclass that exposes the protected {@code initCollisionMaps()} method.
     */
    private static class TestableContext extends ContextBase {
        void invokeInitCollisionMaps() {
            // call the protected method from the subclass
            super.initCollisionMaps();
        }
    }

    /**
     * Helper that reads a private field from {@link ContextBase} via reflection.
     */
    private static Object getPrivateField(ContextBase ctx, String fieldName) throws Exception {
        Field f = ContextBase.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(ctx);
    }

    @Test
    public void testInitCollisionMaps() throws Exception {
        TestableContext ctx = new TestableContext();

        // Access the private collision map via reflection
        Field collisionMapField = ContextBase.class.getDeclaredField("collisionMap");
        collisionMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> collisionMap = (Map<String, Object>) collisionMapField.get(ctx);

        // Before initialization the map should be empty
        assertTrue("Collision map should be empty before init", collisionMap.isEmpty());

        // Invoke the protected method
        ctx.invokeInitCollisionMaps();

        // After init the map must contain the well‑known reserved keys
        assertEquals("Collision map should contain exactly 8 entries after init",
                8, collisionMap.size());

        // Verify each reserved key maps to the expected object
        assertSame("Key \"context\" must map to the ContextBase instance itself",
                ctx, collisionMap.get("context"));

        assertSame("Key \"statusManager\" must map to the ContextBase's StatusManager",
                ctx.getStatusManager(), collisionMap.get("statusManager"));

        assertSame("Key \"lifeCycle\" must map to the ContextBase instance (implements LifeCycle)",
                ctx, collisionMap.get("lifeCycle"));

        // The lock field is named "lock" inside ContextBase
        Object lock = getPrivateField(ctx, "lock");
        assertSame("Key \"logbackLock\" must map to the ContextBase's LogbackLock",
                lock, collisionMap.get("logbackLock"));

        // SequenceNumberGenerator field is named "sequenceNumberGenerator"
        SequenceNumberGenerator seqGen = (SequenceNumberGenerator) getPrivateField(ctx, "sequenceNumberGenerator");
        assertSame("Key \"sequenceNumberGenerator\" must map to the ContextBase's SequenceNumberGenerator",
                seqGen, collisionMap.get("sequenceNumberGenerator"));

        // ExecutorServiceUtil field is named "executorServiceUtil"
        ExecutorServiceUtil execUtil = (ExecutorServiceUtil) getPrivateField(ctx, "executorServiceUtil");
        assertSame("Key \"executorServiceUtil\" must map to the ContextBase's ExecutorServiceUtil",
                execUtil, collisionMap.get("executorServiceUtil"));

        // NetworkAddressUtil field is named "networkAddressUtil"
        NetworkAddressUtil netUtil = (NetworkAddressUtil) getPrivateField(ctx, "networkAddressUtil");
        assertSame("Key \"networkAddressUtil\" must map to the ContextBase's NetworkAddressUtil",
                netUtil, collisionMap.get("networkAddressUtil"));

        // The last reserved key is the configuration event listener (it may be null by default)
        // Ensure the map contains the key even if the value is null.
        assertTrue("Collision map must contain the key \"configurationEventListener\"",
                collisionMap.containsKey("configurationEventListener"));
    }
}
