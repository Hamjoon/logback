package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventRecorder#getContext()}.
 */
public class SaxEventRecorder_getContext_23_STest {

    @Test
    public void testGetContext() {
        // Create the recorder – it implements ContextAware via ContextAwareImpl
        SaxEventRecorder recorder = new SaxEventRecorder();

        // By default the context should be null
        assertNull("Context should be null before it is set", recorder.getContext());

        // Prepare a mock Context
        Context mockContext = Mockito.mock(Context.class);

        // Set the context using the ContextAware API
        recorder.setContext(mockContext);

        // Verify that getContext returns the same instance that was set
        assertSame("getContext should return the Context that was set", mockContext, recorder.getContext());

        // Additionally, verify that the recorder reports the same context via the inherited method
        // (ContextAwareImpl stores the context in a protected field; this is just a sanity check)
        assertEquals("The stored context should be equal to the mock", mockContext, recorder.getContext());
    }
}
