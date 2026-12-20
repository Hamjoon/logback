package ch.qos.logback.core;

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
        // Ensure a clean state before the test runs
        LifeCycleManager.reset();

        // Arrange: create a mock LifeCycle component and register it with the manager
        LifeCycle component = Mockito.mock(LifeCycle.class);
        LifeCycleManager.add(component);

        // Act: start the manager (which should start the component) and then reset it
        LifeCycleManager.start();
        Mockito.verify(component, Mockito.times(1)).start();

        LifeCycleManager.reset();

        // Assert: the component must have been stopped exactly once
        Mockito.verify(component, Mockito.times(1)).stop();

        // The manager must report that it is no longer started
        assertFalse("Manager should not be started after reset", LifeCycleManager.isStarted());

        // The internal collection of components must be cleared
        Field componentsField = LifeCycleManager.class.getDeclaredField("components");
        componentsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<LifeCycle> components = (List<LifeCycle>) componentsField.get(null); // static field
        assertTrue("Components list should be empty after reset", components.isEmpty());
    }
}
