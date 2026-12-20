package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link LifeCycleManager#reset()}.
 */
public class LifeCycleManager_reset_2_SBTest {

    @Test
    public void testReset() throws Exception {
        // Arrange: create manager and two mock LifeCycle components
        LifeCycleManager manager = new LifeCycleManager();

        LifeCycle startedComponent = Mockito.mock(LifeCycle.class);
        LifeCycle stoppedComponent = Mockito.mock(LifeCycle.class);

        // startedComponent reports that it is started; stoppedComponent reports not started
        Mockito.when(startedComponent.isStarted()).thenReturn(true);
        Mockito.when(stoppedComponent.isStarted()).thenReturn(false);

        // Add both components to the manager via reflection (the public add method is not available)
        Field componentsField = LifeCycleManager.class.getDeclaredField("components");
        componentsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<LifeCycle> components = (List<LifeCycle>) componentsField.get(manager);
        components.add(startedComponent);
        components.add(stoppedComponent);

        // Act: invoke reset()
        manager.reset();

        // Assert: started component should have been stopped, stopped component should not
        Mockito.verify(startedComponent, Mockito.times(1)).stop();
        Mockito.verify(stoppedComponent, Mockito.never()).stop();

        // Verify that the internal components collection is cleared
        @SuppressWarnings("unchecked")
        List<LifeCycle> afterReset = (List<LifeCycle>) componentsField.get(manager);
        assertThat("components list should be empty after reset()", afterReset, is(empty()));
    }
}
