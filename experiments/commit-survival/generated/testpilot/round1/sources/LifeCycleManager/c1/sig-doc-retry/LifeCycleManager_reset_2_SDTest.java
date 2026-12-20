package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.verify;

/**
 * Tests for {@link LifeCycleManager#reset()}.
 */
public class LifeCycleManager_reset_2_SDTest {

    @Test
    public void testReset() {
        // Arrange: create a manager and register two mock LifeCycle components.
        LifeCycleManager manager = new LifeCycleManager();

        LifeCycle lc1 = Mockito.mock(LifeCycle.class);
        LifeCycle lc2 = Mockito.mock(LifeCycle.class);

        // Use the correct API of LifeCycleManager.
        manager.add(lc1);
        manager.add(lc2);

        // Act: invoke reset, which should stop and remove all components.
        manager.reset();

        // Assert: each component's stop() method was called exactly once.
        verify(lc1).stop();
        verify(lc2).stop();

        // Assert: the manager no longer holds any components.
        assertTrue("Manager should have no registered components after reset",
                manager.getComponents().isEmpty());
    }
}
