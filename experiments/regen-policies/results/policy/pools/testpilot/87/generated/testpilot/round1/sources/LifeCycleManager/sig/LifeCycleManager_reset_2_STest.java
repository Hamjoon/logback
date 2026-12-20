package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Tests for {@link LifeCycleManager#reset()}.
 */
public class LifeCycleManager_reset_2_STest {

    @Test
    public void testReset() throws Exception {
        // Arrange: create manager and a mock LifeCycle component
        LifeCycleManager manager = new LifeCycleManager();
        LifeCycle component = Mockito.mock(LifeCycle.class);

        // Add the component and start the manager (which should start the component)
        manager.add(component);
        manager.start();

        // Verify that the component was started exactly once
        verify(component, times(1)).start();
        assertTrue("Manager should be started after start()", manager.isStarted());

        // Act: reset the manager
        manager.reset();

        // Assert: the component should have been stopped exactly once
        verify(component, times(1)).stop();

        // The manager must no longer be started
        assertFalse("Manager should not be started after reset()", manager.isStarted());

        // The internal components list must be cleared.
        // LifeCycleManager keeps a private field named "components".
        Field componentsField = LifeCycleManager.class.getDeclaredField("components");
        componentsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<LifeCycle> components = (List<LifeCycle>) componentsField.get(manager);
        assertTrue("Components list should be empty after reset()", components.isEmpty());
    }
}
