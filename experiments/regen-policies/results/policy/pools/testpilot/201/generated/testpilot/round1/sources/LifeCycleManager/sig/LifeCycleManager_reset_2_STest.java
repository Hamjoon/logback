package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class LifeCycleManager_reset_2_STest {

    @Test
    public void testReset() {
        // Arrange: create a LifeCycleManager and two mock LifeCycle components
        LifeCycleManager manager = new LifeCycleManager();
        LifeCycle comp1 = mock(LifeCycle.class);
        LifeCycle comp2 = mock(LifeCycle.class);

        // Act: add components, verify they are registered, then reset
        manager.add(comp1);
        manager.add(comp2);
        assertThat(manager.getComponents().size(), Matchers.is(2));

        manager.reset();

        // Assert: each component's stop() should have been invoked exactly once
        verify(comp1, times(1)).stop();
        verify(comp2, times(1)).stop();

        // The manager should no longer hold any components
        assertThat(manager.getComponents(), Matchers.empty());
    }
}
