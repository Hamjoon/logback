package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link SaxEventRecorder#getContext()}.
 * Verifies that the context supplied at construction (or via {@code setContext})
 * is the same instance returned by {@code getContext()}.
 */
public class SaxEventRecorder_getContext_23_STest {

    @Test
    public void testGetContext() {
        // Arrange: create a mock Context and a SaxEventRecorder using it
        Context mockContext = Mockito.mock(Context.class);
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext);

        // Act: retrieve the context from the recorder
        Context returnedContext = recorder.getContext();

        // Assert: the returned context is the exact same instance that was supplied
        assertSame("SaxEventRecorder should return the Context it was constructed with",
                mockContext, returnedContext);
    }
}
