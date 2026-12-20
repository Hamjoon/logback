package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link SaxEventRecorder#getContext()}.
 */
public class SaxEventRecorder_getContext_23_STest {

    @Test
    public void testGetContext() {
        // Arrange: create a mock Context and a SaxEventRecorder instance
        Context mockContext = Mockito.mock(Context.class);
        SaxEventRecorder recorder = new SaxEventRecorder();

        // Act & Assert: initially the context should be null
        assertNull("Context should be null before being set", recorder.getContext());

        // Set the context
        recorder.setContext(mockContext);

        // Verify that getContext returns the same instance that was set
        assertSame("getContext should return the Context that was set", mockContext, recorder.getContext());
    }
}
