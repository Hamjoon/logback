package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventRecorder#setContext(Context)}.
 *
 * The original test tried to instantiate {@link SaxEventRecorder} with a no‑arg
 * constructor, but the class only provides constructors that require a
 * {@link Context} (and optionally an {@link ch.qos.logback.core.joran.spi.ElementPath}).
 * This fixed version creates the recorder with an initial mock {@link Context},
 * verifies that the initial context is correctly stored, then calls {@code setContext}
 * with a different mock and checks that the new context is returned both via the
 * concrete class and via the {@link ContextAware} interface.
 */
public class SaxEventRecorder_setContext_24_STest {

    @Test
    public void testSetContext() {
        // Arrange: create a recorder with an initial mock context
        Context initialContext = Mockito.mock(Context.class);
        SaxEventRecorder recorder = new SaxEventRecorder(initialContext);

        // The recorder should initially return the context we passed to the constructor
        assertSame("Recorder should return the initial context supplied to the constructor",
                initialContext, recorder.getContext());

        // Act: set a new context
        Context newContext = Mockito.mock(Context.class);
        recorder.setContext(newContext);

        // Assert: the recorder should now return the new context
        assertSame("Recorder should return the context that was set via setContext()",
                newContext, recorder.getContext());

        // Additionally, verify that the recorder implements ContextAware and that the
        // ContextAware view also reports the new context.
        assertTrue("Recorder should implement ContextAware", recorder instanceof ContextAware);
        assertSame("ContextAware view should return the same context set via setContext()",
                newContext,
                ((ContextAware) recorder).getContext());
    }
}
