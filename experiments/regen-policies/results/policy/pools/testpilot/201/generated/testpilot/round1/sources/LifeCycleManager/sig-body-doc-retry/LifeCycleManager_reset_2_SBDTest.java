package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LifeCycleManager_reset_2_SBDTest {

    @Test
    public void testReset() throws Exception {
        // Arrange: create manager and two mock LifeCycle components
        LifeCycleManager manager = new LifeCycleManager();

        LifeCycle startedComponent = mock(LifeCycle.class);
        when(startedComponent.isStarted()).thenReturn(true);

        LifeCycle stoppedComponent = mock(LifeCycle.class);
        when(stoppedComponent.isStarted()).thenReturn(false);

        // Register both components via reflection (LifeCycleManager does not expose a public add method)
        Field componentsField = LifeCycleManager.class.getDeclaredField("components");
        componentsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<LifeCycle> components = (List<LifeCycle>) componentsField.get(manager);
        components.add(startedComponent);
        components.add(stoppedComponent);

        // Act: invoke reset
        manager.reset();

        // Assert: started component should be stopped, stopped component should not be stopped
        verify(startedComponent, times(1)).stop();
        verify(stoppedComponent, never()).stop();

        // Assert: internal component collection must be cleared
        @SuppressWarnings("unchecked")
        List<LifeCycle> componentsAfterReset = (List<LifeCycle>) componentsField.get(manager);
        assertTrue("Components list should be empty after reset", componentsAfterReset.isEmpty());
    }
}
