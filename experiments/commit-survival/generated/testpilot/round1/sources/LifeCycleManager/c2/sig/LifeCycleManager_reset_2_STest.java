package ch.qos.logback.core;

import ch.qos.logback.core.LifeCycleManager;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link LifeCycleManager#reset()}.
 */
public class LifeCycleManager_reset_2_STest {

    @Test
    public void testReset() throws Exception {
        // Arrange: create a manager and a mock LifeCycle component
        LifeCycleManager manager = new LifeCycleManager();
        LifeCycle component = Mockito.mock(LifeCycle.class);

        // The manager should accept the component
        manager.add(component);

        // Act: start the manager (which should start the component) and then reset it
        manager.start();
        Mockito.verify(component, Mockito.times(1)).start();

        manager.reset();

        // Assert: the component must have been stopped exactly once
        Mockito.verify(component, Mockito.times(1)).stop();

        // The manager must report that it is no longer started
        assertFalse("Manager should not be started after reset", manager.isStarted());

        // The internal collection of components must be cleared
        Field componentsField = LifeCycleManager.class.getDeclaredField("components");
        componentsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<LifeCycle> components = (List<LifeCycle>) componentsField.get(manager);
        assertTrue("Components list should be empty after reset", components.isEmpty());
    }
}
