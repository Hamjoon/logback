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
        // Arrange: create a recorder with an initial (dummy) context
        Context initialContext = Mockito.mock(Context.class);
        SaxEventRecorder recorder = new SaxEventRecorder(initialContext);

        // Create a new mock Context that will be set later
        Context newContext = Mockito.mock(Context.class);

        // Act: set the new context on the recorder
        recorder.setContext(newContext);

        // Assert: the recorder should now return the same context via getContext()
        // (SaxEventRecorder implements ContextAware and delegates to its internal ContextAwareImpl)
        assertThat("Recorder should return the context that was set", recorder.getContext(),
                sameInstance(newContext));
    }
}
