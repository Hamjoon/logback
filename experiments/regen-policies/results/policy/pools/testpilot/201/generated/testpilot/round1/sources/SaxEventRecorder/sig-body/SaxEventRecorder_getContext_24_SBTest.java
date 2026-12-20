package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventRecorder#getContext()}.
 */
public class SaxEventRecorder_getContext_24_SBTest {

    @Test
    public void testGetContext() {
        // Arrange: create a recorder and a mock Context
        SaxEventRecorder recorder = new SaxEventRecorder();
        assertNull("Context should be null before it is set", recorder.getContext());

        Context mockContext = Mockito.mock(Context.class);

        // Act: set the context on the recorder
        recorder.setContext(mockContext);

        // Assert: getContext should return the same instance that was set
        Context returnedContext = recorder.getContext();
        assertSame("getContext() must return the Context that was set via setContext()", mockContext, returnedContext);
    }
}
