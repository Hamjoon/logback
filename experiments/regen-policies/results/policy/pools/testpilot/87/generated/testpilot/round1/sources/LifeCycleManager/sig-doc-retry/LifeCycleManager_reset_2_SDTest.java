package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.LifeCycleManager;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LifeCycleManager#reset()}.
 */
public class LifeCycleManager_reset_2_SDTest {

    @Test
    public void testReset() {
        // Arrange: create a manager and two mock LifeCycle components
        LifeCycleManager manager = new LifeCycleManager();

        LifeCycle comp1 = Mockito.mock(LifeCycle.class);
        LifeCycle comp2 = Mockito.mock(LifeCycle.class);

        // Register the components with the manager
        manager.add(comp1);
        manager.add(comp2);

        // Act: invoke reset()
        manager.reset();

        // Assert: each component must have been stopped exactly once
        Mockito.verify(comp1, Mockito.times(1)).stop();
        Mockito.verify(comp2, Mockito.times(1)).stop();

        // The manager must no longer hold any components
        assertThat("components list should be empty after reset", manager.getComponents(), is(empty()));

        // The manager itself should be stopped
        assertFalse("manager should not be started after reset", manager.isStarted());
    }
}
