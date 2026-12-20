package ch.qos.logback.core;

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
        // Create the manager and a mock LifeCycle component.
        LifeCycleManager manager = new LifeCycleManager();
        LifeCycle component = Mockito.mock(LifeCycle.class);

        // -----------------------------------------------------------------
        // 1. Register while the manager is NOT started.
        // -----------------------------------------------------------------
        manager.register(component);

        // The component must be stored inside the manager.
        assertTrue("Component should be registered", manager.getComponents().contains(component));

        // Since the manager is not started, the component must NOT be started.
        Mockito.verify(component, Mockito.never()).start();

        // -----------------------------------------------------------------
        // 2. Start the manager – the already‑registered component should be started now.
        // -----------------------------------------------------------------
        Mockito.reset(component); // clear previous interactions
        manager.start();

        // The start() method of the component should have been invoked exactly once.
        Mockito.verify(component, Mockito.times(1)).start();

        // -----------------------------------------------------------------
        // 3. Register a new component while the manager IS already started.
        // -----------------------------------------------------------------
        LifeCycle component2 = Mockito.mock(LifeCycle.class);
        manager.register(component2);

        // The new component must be present in the internal list.
        assertTrue("Second component should be registered", manager.getComponents().contains(component2));

        // Because the manager is already started, the new component must be started immediately.
        Mockito.verify(component2, Mockito.times(1)).start();
    }
}
