package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

public class LifeCycleManager_reset_2_SBTest {

    @Test
    public void testReset() throws Exception {
        // Arrange: create manager and two mock components
        LifeCycleManager manager = new LifeCycleManager();

        LifeCycle startedComponent = Mockito.mock(LifeCycle.class);
        when(startedComponent.isStarted()).thenReturn(true);

        LifeCycle stoppedComponent = Mockito.mock(LifeCycle.class);
        when(stoppedComponent.isStarted()).thenReturn(false);

        // Register components directly via reflection (LifeCycleManager may not expose an add method)
        Field componentsField = LifeCycleManager.class.getDeclaredField("components");
        componentsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<LifeCycle> components = (List<LifeCycle>) componentsField.get(manager);
        if (components == null) {
            components = new ArrayList<>();
            componentsField.set(manager, components);
        }
        components.add(startedComponent);
        components.add(stoppedComponent);

        // Act: invoke reset()
        manager.reset();

        // Assert: only the started component should have been stopped
        verify(startedComponent, times(1)).stop();
        verify(stoppedComponent, never()).stop();

        // Assert: internal component collection must be cleared
        @SuppressWarnings("unchecked")
        List<LifeCycle> afterReset = (List<LifeCycle>) componentsField.get(manager);
        assertEquals("components list should be empty after reset", 0, afterReset.size());
    }
}
