package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.LifeCycleManager;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getLifeCycleManager_22_SDTest {

    @Test
    public void testGetLifeCycleManager() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: retrieve the LifeCycleManager twice
        LifeCycleManager managerFirstCall = context.getLifeCycleManager();
        LifeCycleManager managerSecondCall = context.getLifeCycleManager();

        // Assert: the manager should never be null
        assertNotNull("LifeCycleManager should be instantiated", managerFirstCall);

        // Assert: subsequent calls must return the same instance (lazy‑initialized singleton)
        assertSame("Subsequent calls must return the same LifeCycleManager instance",
                managerFirstCall, managerSecondCall);
    }
}
