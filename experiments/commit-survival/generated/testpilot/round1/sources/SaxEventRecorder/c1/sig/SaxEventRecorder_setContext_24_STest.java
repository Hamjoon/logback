package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventRecorder#setContext(Context)}.
 */
public class SaxEventRecorder_setContext_24_STest {

    @Test
    public void testSetContext() {
        // Arrange: create a recorder and a mock context
        SaxEventRecorder recorder = new SaxEventRecorder();
        assertNull("Context should be null before setContext()", recorder.getContext());

        Context mockContext = Mockito.mock(Context.class);

        // Act: set the context
        recorder.setContext(mockContext);

        // Assert: the recorder should now return the same context
        assertSame("Recorder should return the context that was set", mockContext, recorder.getContext());

        // Additionally, verify that the recorder is a ContextAware and that its internal
        // ContextAwareImpl (the superclass) also reports the same context.
        // Since SaxEventRecorder extends ContextAwareImpl, getContext() already covers this,
        // but we double‑check via the ContextAware interface.
        assertTrue("Recorder should implement ContextAware", recorder instanceof ch.qos.logback.core.spi.ContextAware);
        assertSame("ContextAware view should return the same context",
                mockContext,
                ((ch.qos.logback.core.spi.ContextAware) recorder).getContext());
    }
}
