package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.LogbackLock;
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

        assertSame("Key \"logbackLock\" must map to the ContextBase's LogbackLock",
                ctx.getLogbackLock(), collisionMap.get("logbackLock"));

        assertSame("Key \"sequenceNumberGenerator\" must map to the ContextBase's SequenceNumberGenerator",
                ctx.getSequenceNumberGenerator(), collisionMap.get("sequenceNumberGenerator"));

        assertSame("Key \"executorServiceUtil\" must map to the ContextBase's ExecutorServiceUtil",
                ctx.getExecutorServiceUtil(), collisionMap.get("executorServiceUtil"));

        assertSame("Key \"networkAddressUtil\" must map to the ContextBase's NetworkAddressUtil",
                ctx.getNetworkAddressUtil(), collisionMap.get("networkAddressUtil"));

        // The last reserved key is the configuration event listener (it may be null by default)
        // Ensure the map contains the key even if the value is null.
        assertTrue("Collision map must contain the key \"configurationEventListener\"",
                collisionMap.containsKey("configurationEventListener"));
    }
}
