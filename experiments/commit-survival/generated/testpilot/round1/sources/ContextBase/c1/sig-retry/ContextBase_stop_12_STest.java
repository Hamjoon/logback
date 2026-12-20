package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link ContextBase#stop()}.
 */
public class ContextBase_stop_12_STest {

    @Test
    public void testStop() throws Exception {
        // Create a fresh context and start it so that it is in the "started" state.
        ContextBase context = new ContextBase();
        context.start();
        assertTrue("Context should be started after start()", context.isStarted());

        // Create a mock LifeCycle component.
        LifeCycle mockComponent = Mockito.mock(LifeCycle.class);

        /*
         * Register the mock component with the context.
         *
         * In some versions of Logback the public method to add a LifeCycle component
         * (addLifeCycle) is not available.  To keep the test robust across versions we
         * use reflection to add the mock directly to the internal list that ContextBase
         * maintains.
         */
        Field lcField = ContextBase.class.getDeclaredField("lifeCycleList");
        lcField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<LifeCycle> lcList = (List<LifeCycle>) lcField.get(context);
        lcList.add(mockComponent);

        // Invoke stop() on the context.
        context.stop();

        // After stop the context must report that it is no longer started.
        assertFalse("Context should not be started after stop()", context.isStarted());

        // Verify that the component's stop() method was called exactly once.
        Mockito.verify(mockComponent, Mockito.times(1)).stop();

        // Calling stop() a second time must be a no‑op (the component should not be stopped again).
        context.stop();
        Mockito.verify(mockComponent, Mockito.times(1)).stop(); // still only one invocation
    }
}
