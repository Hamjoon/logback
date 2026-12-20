package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SaxEventRecorder_setContext_25_SBTest {

    @Test
    public void testSetContext() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a recorder using the constructor that requires a Context.
        // -----------------------------------------------------------------
        Context initialContext = Mockito.mock(Context.class);
        SaxEventRecorder recorder = new SaxEventRecorder(initialContext);

        // ---------------------------------------------------------------
        // 2. Verify that the internal ContextAwareImpl was created and holds
        //    the Context supplied to the constructor.
        // ---------------------------------------------------------------
        Field field = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        field.setAccessible(true);
        ContextAwareImpl impl = (ContextAwareImpl) field.get(recorder);
        assertNotNull("ContextAwareImpl should be initialised by the constructor", impl);
        assertSame("ContextAwareImpl must contain the Context passed to the constructor",
                initialContext, impl.getContext());

        // ---------------------------------------------------------------
        // 3. Call setContext with a different Context and verify the change.
        // ---------------------------------------------------------------
        Context newContext = Mockito.mock(Context.class);
        recorder.setContext(newContext);
        assertSame("ContextAwareImpl must be updated to the new Context after setContext",
                newContext, impl.getContext());
    }
}
