package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.LifeCycleManagerBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getLifeCycleManager_22_SBTest {

    @Test
    public void testGetLifeCycleManager() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: obtain the LifeCycleManager for the first time
        LifeCycleManagerBase managerFirst = context.getLifeCycleManager();

        // Assert: the returned manager is not null and implements LifeCycle
        assertNotNull("LifeCycleManager should not be null on first call", managerFirst);
        assertTrue("LifeCycleManager should implement LifeCycle", managerFirst instanceof LifeCycle);

        // Act: obtain the LifeCycleManager a second time
        LifeCycleManagerBase managerSecond = context.getLifeCycleManager();

        // Assert: the same instance is returned (singleton semantics)
        assertSame("Subsequent calls should return the same LifeCycleManager instance",
                managerFirst, managerSecond);
    }
}
