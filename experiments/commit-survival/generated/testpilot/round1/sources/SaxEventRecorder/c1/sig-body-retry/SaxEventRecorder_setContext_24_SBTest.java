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
        // Arrange: create two mock Context instances – one for construction,
        // another for the setContext call.
        Context initialContext = Mockito.mock(Context.class);
        Context newContext = Mockito.mock(Context.class);

        // SaxEventRecorder does not have a no‑arg constructor; use the one‑arg ctor.
        SaxEventRecorder recorder = new SaxEventRecorder(initialContext);

        // Act: invoke the method under test with the new context.
        recorder.setContext(newContext);

        // Assert: the internal ContextAwareImpl must hold the new Context instance.
        Field field = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        field.setAccessible(true);
        Object implObj = field.get(recorder);
        assertNotNull("contextAwareImpl should not be null after setContext", implObj);
        assertTrue("contextAwareImpl should be an instance of ContextAwareImpl",
                implObj instanceof ContextAwareImpl);

        ContextAwareImpl impl = (ContextAwareImpl) implObj;
        assertSame("The Context stored in ContextAwareImpl must be the one passed to setContext",
                newContext, impl.getContext());
    }
}
