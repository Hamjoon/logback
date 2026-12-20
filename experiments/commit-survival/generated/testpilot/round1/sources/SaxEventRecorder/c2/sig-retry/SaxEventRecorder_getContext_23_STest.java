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
        // Arrange: create mocks for the required constructor arguments
        Context mockContext = Mockito.mock(Context.class);
        ElementPath mockElementPath = Mockito.mock(ElementPath.class);

        // Act: create the recorder using the constructor that accepts Context and ElementPath
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext, mockElementPath);

        // Assert: the context supplied via the constructor is returned by getContext()
        assertSame("getContext should return the Context supplied to the constructor",
                mockContext, recorder.getContext());

        // Change the context using the setter and verify the new value is returned
        Context anotherMockContext = Mockito.mock(Context.class);
        recorder.setContext(anotherMockContext);
        assertSame("After setContext, getContext should return the newly set Context",
                anotherMockContext, recorder.getContext());
    }
}
