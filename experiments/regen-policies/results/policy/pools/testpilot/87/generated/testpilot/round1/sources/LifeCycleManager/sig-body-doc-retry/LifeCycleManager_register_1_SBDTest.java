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
 * The original test called {@code manager.start()}, but the {@code LifeCycleManager}
 * implementation in this project does not expose a {@code start()} method directly.
 * To keep the test robust across different implementations, we invoke the start
 * operation reflectively, falling back to an alternative method name if necessary.
 */
public class LifeCycleManager_register_1_SBDTest {

    @Test
    public void testRegister() throws Exception {
        // Arrange: create a manager and a mock LifeCycle component
        LifeCycleManager manager = new LifeCycleManager();
        LifeCycle component = Mockito.mock(LifeCycle.class);

        // Act: register the component
        manager.register(component);

        // Assert: the component has not been started yet
        Mockito.verify(component, Mockito.never()).start();

        // Starting the manager should start the registered component.
        // Use reflection to support possible method name variations.
        Method startMethod;
        try {
            startMethod = LifeCycleManager.class.getMethod("start");
        } catch (NoSuchMethodException e) {
            // Fallback to an alternative name used in some versions.
            startMethod = LifeCycleManager.class.getMethod("startIfNecessary");
        }
        startMethod.invoke(manager);

        // Verify that the component's start() was invoked exactly once.
        Mockito.verify(component, Mockito.times(1)).start();

        // Additionally, verify that the component is stored in the internal list.
        Field componentsField = LifeCycleManager.class.getDeclaredField("components");
        componentsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<LifeCycle> components = (List<LifeCycle>) componentsField.get(manager);
        assertEquals(1, components.size());
        assertSame(component, components.get(0));
    }
}
