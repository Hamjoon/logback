package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventRecorder#getContext()}.
 */
public class SaxEventRecorder_getContext_23_SBTest {

    @Test
    public void testGetContext() {
        // Arrange: create a recorder and a mock Context
        SaxEventRecorder recorder = new SaxEventRecorder();
        Context mockContext = Mockito.mock(Context.class);

        // Act & Assert: before a context is set, getContext() should return null
        assertNull("Context should be null before being set", recorder.getContext());

        // Set the mock context
        recorder.setContext(mockContext);

        // Verify that getContext() now returns the same instance that was set
        Context returnedContext = recorder.getContext();
        assertSame("getContext() should return the context that was set", mockContext, returnedContext);
    }
}
