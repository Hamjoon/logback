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
 * Tests for {@link LifeCycleManager#register(LifeCycle)}.
 *
 * The test verifies that:
 * <ul>
 *   <li>The component is added to the manager's internal collection.</li>
 *   <li>The component is not started when the manager is not yet started.</li>
 *   <li>If the manager is already started, the newly‑registered component is started immediately.</li>
 * </ul>
 */
public class LifeCycleManager_register_1_STest {

    @Test
    public void testRegister() throws Exception {
        // Create the manager under test
        LifeCycleManager manager = new LifeCycleManager();

        // -----------------------------------------------------------------
        // 1. Register a component while the manager is NOT started
        // -----------------------------------------------------------------
        LifeCycle componentBeforeStart = Mockito.mock(LifeCycle.class);
        manager.register(componentBeforeStart);

        // Verify that the component was added to the internal list
        Field componentsField = LifeCycleManager.class.getDeclaredField("components");
        componentsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<LifeCycle> components = (List<LifeCycle>) componentsField.get(manager);
        assertThat("Component should be present in the manager's collection",
                components, Matchers.hasItem(componentBeforeStart));

        // The component must NOT have been started yet
        Mockito.verify(componentBeforeStart, Mockito.never()).start();

        // -----------------------------------------------------------------
        // 2. Start the manager and then register another component
        // -----------------------------------------------------------------
        // LifeCycleManager implements LifeCycle, so we invoke start via the interface
        ((LifeCycle) manager).start(); // now the manager is in the STARTED state

        LifeCycle componentAfterStart = Mockito.mock(LifeCycle.class);
        manager.register(componentAfterStart);

        // The new component should be added to the collection as well
        assertThat("Second component should also be present",
                components, Matchers.hasItem(componentAfterStart));

        // Because the manager is already started, the newly‑registered component
        // must be started immediately.
        Mockito.verify(componentAfterStart, Mockito.times(1)).start();

        // Existing component (registered before start) should still have never been started
        // (LifeCycleManager does not retro‑activate previously registered components)
        Mockito.verify(componentBeforeStart, Mockito.never()).start();
    }
}
