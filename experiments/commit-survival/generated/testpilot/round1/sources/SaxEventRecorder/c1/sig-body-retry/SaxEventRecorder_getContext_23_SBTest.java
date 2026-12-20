package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventRecorder#getContext()}.
 */
public class SaxEventRecorder_getContext_23_SBTest {

    @Test
    public void testGetContext() {
        // Arrange: create mocks for Context and ElementPath
        Context mockContext = Mockito.mock(Context.class);
        ElementPath mockElementPath = Mockito.mock(ElementPath.class);

        // Create the recorder using the constructor that requires a Context and an ElementPath
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext, mockElementPath);

        // Verify that getContext() returns the context supplied via the constructor
        assertSame("getContext() should return the context supplied to the constructor",
                mockContext, recorder.getContext());

        // Change the context using the setter
        Context newMockContext = Mockito.mock(Context.class);
        recorder.setContext(newMockContext);

        // Verify that getContext() now returns the newly set context
        assertSame("getContext() should return the context that was set via setContext()",
                newMockContext, recorder.getContext());
    }
}
