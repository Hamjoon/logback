package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.sameInstance;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventRecorder#setContext(Context)}.
 */
public class SaxEventRecorder_setContext_24_SBTest {

    @Test
    public void testSetContext() {
        // Arrange: create a recorder and a mock Context
        SaxEventRecorder recorder = new SaxEventRecorder();
        Context mockContext = Mockito.mock(Context.class);

        // Act: set the context on the recorder
        recorder.setContext(mockContext);

        // Assert: the recorder should now return the same context via getContext()
        // (SaxEventRecorder implements ContextAware and delegates to its internal ContextAwareImpl)
        assertThat("Recorder should return the context that was set", recorder.getContext(),
                sameInstance(mockContext));
    }
}
