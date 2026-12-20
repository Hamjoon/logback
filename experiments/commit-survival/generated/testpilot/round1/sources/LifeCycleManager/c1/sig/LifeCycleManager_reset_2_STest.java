package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

/**
 * Tests for {@link LifeCycleManager#reset()}.
 */
public class LifeCycleManager_reset_2_STest {

    @Test
    public void testReset() {
        // Arrange: create a manager and a mock LifeCycle component
        LifeCycleManager manager = new LifeCycleManager();
        LifeCycle mockComponent = Mockito.mock(LifeCycle.class);

        // Add the mock component to the manager
        manager.add(mockComponent);

        // Act: invoke reset
        manager.reset();

        // Assert: the manager should have called stop() on the component exactly once
        verify(mockComponent, times(1)).stop();

        // The internal list should be cleared – a second reset must not invoke stop again
        manager.reset();
        // No further interactions with the mock should have occurred
        verifyNoMoreInteractions(mockComponent);
    }
}
