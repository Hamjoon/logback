package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link SaxEventRecorder#getContext()}.
 */
public class SaxEventRecorder_getContext_24_STest {

    @Test
    public void testGetContext() {
        // Create a recorder instance
        SaxEventRecorder recorder = new SaxEventRecorder();

        // By default the context should be null
        assertNull("Context should be null before it is set", recorder.getContext());

        // Create a mock Context
        Context mockContext = Mockito.mock(Context.class);

        // Set the context using the ContextAware API (inherited from ContextAwareImpl)
        recorder.setContext(mockContext);

        // Verify that getContext returns the same instance that was set
        assertSame("getContext should return the context that was set", mockContext, recorder.getContext());
    }
}
