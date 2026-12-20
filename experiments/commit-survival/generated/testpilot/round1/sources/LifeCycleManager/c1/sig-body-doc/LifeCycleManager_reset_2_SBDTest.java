package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Unit test for {@link LifeCycleManager#reset()}.
 *
 * The test verifies two aspects:
 * <ul>
 *   <li>All started components are stopped.</li>
 *   <li>The internal component collection is cleared after the call.</li>
 * </ul>
 *
 * The test uses Mockito to create mock {@link LifeCycle} instances and
 * reflection to inspect the private {@code components} field of
 * {@link LifeCycleManager}.
 */
public class LifeCycleManager_reset_2_SBDTest {

    @Test
    public void testReset() throws Exception {
        // Arrange: create a manager and two mock components
        LifeCycleManager manager = new LifeCycleManager();

        LifeCycle startedComponent = mock(LifeCycle.class);
        when(startedComponent.isStarted()).thenReturn(true);

        LifeCycle stoppedComponent = mock(LifeCycle.class);
        when(stoppedComponent.isStarted()).thenReturn(false);

        // The manager does not expose a public add method in the source snippet,
        // but the real Logback class provides one. If it is not present, we fall
        // back to reflection to inject the mocks directly.
        try {
            // Try the public API first
            manager.add(startedComponent);
            manager.add(stoppedComponent);
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // Use reflection to set the private 'components' list
            Field componentsField = LifeCycleManager.class.getDeclaredField("components");
            componentsField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<LifeCycle> components = (List<LifeCycle>) componentsField.get(manager);
            components.add(startedComponent);
            components.add(stoppedComponent);
        }

        // Act: invoke reset
        manager.reset();

        // Assert: started component should have been stopped, stopped component not
        verify(startedComponent, times(1)).stop();
        verify(stoppedComponent, never()).stop();

        // Assert: internal component list must be empty after reset
        Field componentsField = LifeCycleManager.class.getDeclaredField("components");
        componentsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<LifeCycle> componentsAfterReset = (List<LifeCycle>) componentsField.get(manager);
        assertTrue("components list should be empty after reset", componentsAfterReset.isEmpty());
    }
}
