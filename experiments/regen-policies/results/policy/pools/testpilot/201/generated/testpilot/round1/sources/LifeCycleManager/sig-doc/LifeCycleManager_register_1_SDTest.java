package ch.qos.logback.core;

import ch.qos.logback.core.LifeCycleManager;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LifeCycleManager#register(LifeCycle)}.
 */
public class LifeCycleManager_register_1_SDTest {

    @Test
    public void testRegister() {
        // Arrange: create a manager and a mock LifeCycle component
        LifeCycleManager manager = new LifeCycleManager();
        LifeCycle component = Mockito.mock(LifeCycle.class);

        // Act: register the component
        manager.register(component);

        // Assert: the component must not have been started yet
        Mockito.verify(component, Mockito.never()).start();

        // Act: start the manager, which should start all registered components
        manager.start();

        // Assert: the component's start method should have been invoked exactly once
        Mockito.verify(component, Mockito.times(1)).start();

        // Additionally, the manager itself should now be in the started state
        assertTrue("Manager should be started after start()", manager.isStarted());
    }
}
