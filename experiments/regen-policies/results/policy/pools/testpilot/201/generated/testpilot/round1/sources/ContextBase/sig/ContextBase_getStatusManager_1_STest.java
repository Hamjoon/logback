package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import static org.junit.Assert.*;

public class ContextBase_getStatusManager_1_STest {

    @Test
    public void testGetStatusManager() {
        // Create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // First call should lazily create a non‑null StatusManager
        StatusManager sm1 = context.getStatusManager();
        assertNotNull("The first call to getStatusManager() must not return null", sm1);

        // The concrete implementation in logback‑core is BasicStatusManager.
        // We verify that the returned object is of that type without importing it directly.
        String className = sm1.getClass().getSimpleName();
        assertTrue("Expected a BasicStatusManager implementation, got: " + className,
                className.equals("BasicStatusManager") || className.endsWith("BasicStatusManager"));

        // Subsequent calls must return the same instance (no new objects are created)
        StatusManager sm2 = context.getStatusManager();
        assertSame("Subsequent calls to getStatusManager() must return the same instance", sm1, sm2);

        // Verify that the manager works – add a status and check the list size
        sm1.add(new InfoStatus("test message", this));
        assertEquals("Status list should contain exactly one entry after adding a status", 1,
                sm1.getCopyOfStatusList().size());
    }
}
