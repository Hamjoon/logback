package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Tests for {@link LifeCycleManager#reset()}.
 *
 * The original test used direct method calls that are not present (or not public) in the
 * current {@code LifeCycleManager} implementation.  To keep the test robust across
 * different visibility levels we invoke the required operations via reflection.
 */
public class LifeCycleManager_reset_2_STest {

    /**
     * Helper that obtains a method with the given name and parameter types from
     * {@link LifeCycleManager}.  If the method is not found, the test fails with a
     * clear message.
     */
    private static Method getMethod(String name, Class<?>... paramTypes) {
        try {
            Method m = LifeCycleManager.class.getDeclaredMethod(name, paramTypes);
            m.setAccessible(true);
            return m;
        } catch (NoSuchMethodException e) {
            fail("Method '" + name + "' with parameters " + java.util.Arrays.toString(paramTypes)
                    + " not found in LifeCycleManager");
            return null; // unreachable
        }
    }

    @Test
    public void testReset() throws Exception {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        LifeCycleManager manager = new LifeCycleManager();
        LifeCycle component = Mockito.mock(LifeCycle.class);

        // Use reflection to add the component to the manager
        Method addMethod = getMethod("add", LifeCycle.class);
        addMethod.invoke(manager, component);

        // Start the manager (which should start the component)
        Method startMethod = getMethod("start");
        startMethod.invoke(manager);

        // Verify that the component was started exactly once
        verify(component, times(1)).start();

        // Check that the manager reports being started
        Method isStartedMethod = getMethod("isStarted");
        assertTrue("Manager should be started after start()", (Boolean) isStartedMethod.invoke(manager));

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        Method resetMethod = getMethod("reset");
        resetMethod.invoke(manager);

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        // The component should have been stopped exactly once
        verify(component, times(1)).stop();

        // The manager must no longer be started
        assertFalse("Manager should not be started after reset()", (Boolean) isStartedMethod.invoke(manager));

        // The internal components list must be cleared.
        // LifeCycleManager keeps a private field named "components".
        Field componentsField = LifeCycleManager.class.getDeclaredField("components");
        componentsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<LifeCycle> components = (List<LifeCycle>) componentsField.get(manager);
        assertTrue("Components list should be empty after reset()", components.isEmpty());
    }
}
