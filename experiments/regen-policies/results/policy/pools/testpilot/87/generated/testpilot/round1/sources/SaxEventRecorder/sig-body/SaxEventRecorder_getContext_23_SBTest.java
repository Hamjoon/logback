package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.assertSame;
import org.mockito.Mockito;

/**
 * Test for {@link SaxEventRecorder#getContext()}.
 */
public class SaxEventRecorder_getContext_23_SBTest {

    @Test
    public void testGetContext() {
        // Arrange: create a mock Context and a SaxEventRecorder instance
        Context mockContext = Mockito.mock(Context.class);
        SaxEventRecorder recorder = new SaxEventRecorder();

        // Act: set the mock context and retrieve it via getContext()
        recorder.setContext(mockContext);
        Context retrievedContext = recorder.getContext();

        // Assert: the retrieved context should be the same instance that was set
        assertSame("The context returned by getContext() should be the one that was set",
                mockContext, retrievedContext);
    }
}
