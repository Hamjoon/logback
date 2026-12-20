package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.LifeCycleManager;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getLifeCycleManager_23_SBTest {

    @Test
    public void testGetLifeCycleManager() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: obtain the LifeCycleManager for the first time
        LifeCycleManager managerFirst = context.getLifeCycleManager();

        // Assert: the manager must be non‑null and implement LifeCycle
        assertNotNull("The LifeCycleManager returned by getLifeCycleManager() must not be null", managerFirst);
        assertTrue("The returned manager must implement LifeCycle", managerFirst instanceof LifeCycle);

        // Act: obtain the manager a second time
        LifeCycleManager managerSecond = context.getLifeCycleManager();

        // Assert: both calls must return the same instance (singleton per ContextBase)
        assertSame("Subsequent calls to getLifeCycleManager() must return the same instance",
                managerFirst, managerSecond);

        // Additional sanity check: the manager can be started and stopped without error
        managerFirst.start();
        assertTrue("LifeCycleManager should be started after start()", managerFirst.isStarted());

        managerFirst.stop();
        assertFalse("LifeCycleManager should be stopped after stop()", managerFirst.isStarted());
    }
}
