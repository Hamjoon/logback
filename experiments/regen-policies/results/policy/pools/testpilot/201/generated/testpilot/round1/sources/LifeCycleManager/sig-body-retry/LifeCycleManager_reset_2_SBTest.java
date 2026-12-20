package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collection;

/**
 * Tests for {@link LifeCycleManager#reset()}.
 */
public class LifeCycleManager_reset_2_SBTest {

    @Test
    public void testReset() throws Exception {
        // Arrange: create manager and two mock LifeCycle components
        LifeCycleManager manager = new LifeCycleManager();

        LifeCycle startedComponent = Mockito.mock(LifeCycle.class);
        Mockito.when(startedComponent.isStarted()).thenReturn(true);

        LifeCycle stoppedComponent = Mockito.mock(LifeCycle.class);
        Mockito.when(stoppedComponent.isStarted()).thenReturn(false);

        // add components to the manager via reflection (the public add method is not available)
        Field componentsField = LifeCycleManager.class.getDeclaredField("components");
        componentsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<LifeCycle> components = (Collection<LifeCycle>) componentsField.get(manager);
        components.add(startedComponent);
        components.add(stoppedComponent);

        // Act: invoke reset()
        manager.reset();

        // Assert: only the started component should have been stopped
        Mockito.verify(startedComponent, Mockito.times(1)).stop();
        Mockito.verify(stoppedComponent, Mockito.never()).stop();

        // Assert: internal collection of components must be empty after reset
        @SuppressWarnings("unchecked")
        Collection<LifeCycle> afterReset = (Collection<LifeCycle>) componentsField.get(manager);
        assertThat("components collection should be empty after reset", afterReset, is(empty()));
    }
}
