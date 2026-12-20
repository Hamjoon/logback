package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Tests for {@link LifeCycleManager#register(LifeCycle)}.
 *
 * The original test relied on public {@code getComponents()} and {@code start()}
 * methods that are not part of the public API of {@code LifeCycleManager}.
 * This version accesses the internal state via reflection, which keeps the
 * test behaviour unchanged while compiling against the actual Logback API.
 */
public class LifeCycleManager_register_1_SDTest {

    /**
     * Helper that invokes a (possibly non‑public) method on the given object.
     */
    private static void invoke(Object target, String methodName) throws Exception {
        Method m;
        try {
            m = target.getClass().getMethod(methodName);
        } catch (NoSuchMethodException e) {
            m = target.getClass().getDeclaredMethod(methodName);
        }
        m.setAccessible(true);
        m.invoke(target);
    }

    /**
     * Helper that returns the (possibly non‑public) {@code components} list from a
     * {@code LifeCycleManager} instance.
     */
    @SuppressWarnings("unchecked")
    private static List<LifeCycle> getComponents(LifeCycleManager manager) throws Exception {
        Field f;
        try {
            f = manager.getClass().getField("components");
        } catch (NoSuchFieldException e) {
            f = manager.getClass().getDeclaredField("components");
        }
        f.setAccessible(true);
        return (List<LifeCycle>) f.get(manager);
    }

    @Test
    public void testRegister() throws Exception {
        // Create the manager and a mock LifeCycle component.
        LifeCycleManager manager = new LifeCycleManager();
        LifeCycle component = Mockito.mock(LifeCycle.class);

        // -----------------------------------------------------------------
        // 1. Register while the manager is NOT started.
        // -----------------------------------------------------------------
        manager.register(component);

        // The component must be stored inside the manager.
        List<LifeCycle> components = getComponents(manager);
        assertTrue("Component should be registered", components.contains(component));

        // Since the manager is not started, the component must NOT be started.
        Mockito.verify(component, Mockito.never()).start();

        // -----------------------------------------------------------------
        // 2. Start the manager – the already‑registered component should be started now.
        // -----------------------------------------------------------------
        Mockito.reset(component); // clear previous interactions
        invoke(manager, "start"); // manager.start() (may be non‑public)

        // The start() method of the component should have been invoked exactly once.
        Mockito.verify(component, Mockito.times(1)).start();

        // -----------------------------------------------------------------
        // 3. Register a new component while the manager IS already started.
        // -----------------------------------------------------------------
        LifeCycle component2 = Mockito.mock(LifeCycle.class);
        manager.register(component2);

        // The new component must be present in the internal list.
        components = getComponents(manager);
        assertTrue("Second component should be registered", components.contains(component2));

        // Because the manager is already started, the new component must be started immediately.
        Mockito.verify(component2, Mockito.times(1)).start();
    }
}
