package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link SaxEventRecorder#getContext()}.
 */
public class SaxEventRecorder_getContext_24_STest {

    @Test
    public void testGetContext() {
        // Mock the required constructor arguments
        Context mockContext = Mockito.mock(Context.class);
        ElementPath mockElementPath = Mockito.mock(ElementPath.class);

        // Create a recorder instance using the constructor that requires Context and ElementPath
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext, mockElementPath);

        // Verify that the context supplied via the constructor is returned
        assertSame("Context should be the one passed to the constructor", mockContext, recorder.getContext());

        // Create a second mock Context and set it via the ContextAware API
        Context anotherMockContext = Mockito.mock(Context.class);
        recorder.setContext(anotherMockContext);

        // Verify that getContext now returns the newly set context
        assertSame("After setContext, getContext should return the new context", anotherMockContext, recorder.getContext());
    }
}
