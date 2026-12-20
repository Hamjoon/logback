package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycleManagerBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getLifeCycleManager_22_SDTest {

    @Test
    public void testGetLifeCycleManager() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: obtain the LifeCycleManager twice
        LifeCycleManagerBase managerFirstCall = (LifeCycleManagerBase) context.getLifeCycleManager();
        LifeCycleManagerBase managerSecondCall = (LifeCycleManagerBase) context.getLifeCycleManager();

        // Assert: the manager should never be null
        assertNotNull("LifeCycleManager should be instantiated", managerFirstCall);

        // Assert: subsequent calls must return the same instance (lazy singleton)
        assertSame("Subsequent calls must return the same LifeCycleManager instance",
                managerFirstCall, managerSecondCall);
    }
}
