package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SaxEventRecorder_setContext_24_SBTest {

    @Test
    public void testSetContext() throws Exception {
        // Arrange: create two mock Contexts – one for construction, one for the setContext call
        Context initialContext = Mockito.mock(Context.class);
        Context newContext = Mockito.mock(Context.class);

        // SaxEventRecorder does not have a no‑arg constructor; use the constructor that accepts a Context
        SaxEventRecorder recorder = new SaxEventRecorder(initialContext);

        // Act: replace the context on the recorder
        recorder.setContext(newContext);

        // Assert: the internal ContextAwareImpl must hold the new context
        Field field = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        field.setAccessible(true);
        ContextAwareImpl impl = (ContextAwareImpl) field.get(recorder);
        assertSame(
                "The context set on the recorder should be stored in its ContextAwareImpl",
                newContext,
                impl.getContext()
        );

        // Additionally, the public ContextAware contract should expose the same context
        assertSame(
                "The recorder should return the same context via ContextAware#getContext()",
                newContext,
                ((ch.qos.logback.core.spi.ContextAware) recorder).getContext()
        );
    }
}
