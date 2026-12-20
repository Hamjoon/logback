package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collection;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LifeCycleManager_reset_2_SBDTest {

    @Test
    public void testReset() throws Exception {
        // Arrange: create manager and two mock components
        LifeCycleManager manager = new LifeCycleManager();

        LifeCycle startedComponent = mock(LifeCycle.class);
        when(startedComponent.isStarted()).thenReturn(true);

        LifeCycle stoppedComponent = mock(LifeCycle.class);
        when(stoppedComponent.isStarted()).thenReturn(false);

        // Register components directly via reflection (LifeCycleManager has no public add method)
        Field componentsField = LifeCycleManager.class.getDeclaredField("components");
        componentsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<LifeCycle> components = (Collection<LifeCycle>) componentsField.get(manager);
        components.add(startedComponent);
        components.add(stoppedComponent);

        // Act: invoke reset
        manager.reset();

        // Assert: started component should have been stopped, stopped component not
        verify(startedComponent, times(1)).stop();
        verify(stoppedComponent, never()).stop();

        // Assert: internal component collection must be empty after reset
        Object componentsObj = componentsField.get(manager);
        assertTrue("components collection should be empty after reset",
                ((Collection<?>) componentsObj).isEmpty());
    }
}
