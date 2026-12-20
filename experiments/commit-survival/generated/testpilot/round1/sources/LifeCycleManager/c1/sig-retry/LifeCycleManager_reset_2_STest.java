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

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link LifeCycleManager#reset()}.
 *
 * The original test used {@code manager.add(mockComponent)} which does not exist
 * in the current version of {@code LifeCycleManager}.  To keep the test
 * independent of the internal API we add the mock component via reflection.
 */
public class LifeCycleManager_reset_2_STest {

    @Test
    public void testReset() throws Exception {
        // Arrange: create a manager and a mock LifeCycle component
        LifeCycleManager manager = new LifeCycleManager();
        LifeCycle mockComponent = Mockito.mock(LifeCycle.class);

        // Add the mock component to the manager using reflection.
        // The internal list is named "components" in the current implementation.
        Field componentsField = LifeCycleManager.class.getDeclaredField("components");
        componentsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<LifeCycle> components = (List<LifeCycle>) componentsField.get(manager);
        components.add(mockComponent);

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
