package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link LifeCycleManager#register(LifeCycle)}.
 */
public class LifeCycleManager_register_1_SDTest {

    @Test
    public void testRegister() throws Exception {
        // Create a fresh manager (not started)
        LifeCycleManager manager = new LifeCycleManager();

        // Access the private collection that holds the registered components
        Field componentsField = LifeCycleManager.class.getDeclaredField("components");
        componentsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<LifeCycle> components = (List<LifeCycle>) componentsField.get(manager);

        // Initially the collection must be empty
        assertTrue("components list should be empty before registration", components.isEmpty());

        // Register a mock component before the manager is started
        LifeCycle first = Mockito.mock(LifeCycle.class);
        manager.register(first);

        // The component must be stored
        assertEquals("components list should contain one element after first registration", 1, components.size());
        assertTrue("components list should contain the first mock", components.contains(first));

        // Since the manager is not started yet, the component's start() must NOT have been called
        Mockito.verify(first, Mockito.never()).start();

        // Start the manager – this should start all already‑registered components
        ((LifeCycle) manager).start();

        // Verify that start() was invoked exactly once on the first component
        Mockito.verify(first, Mockito.times(1)).start();

        // Register a second mock after the manager has been started
        LifeCycle second = Mockito.mock(LifeCycle.class);
        manager.register(second);

        // The second component must be stored as well
        assertEquals("components list should contain two elements after second registration", 2, components.size());
        assertTrue("components list should contain the second mock", components.contains(second));

        // Because the manager is already started, the second component's start() must be called immediately
        Mockito.verify(second, Mockito.times(1)).start();
    }
}
