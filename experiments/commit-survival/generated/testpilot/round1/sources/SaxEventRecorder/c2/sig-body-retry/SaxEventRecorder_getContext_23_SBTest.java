package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SaxEventRecorder_getContext_23_SBTest {

    @Test
    public void testGetContext() {
        // 1. Create a mock Context and pass it to the constructor
        Context initialContext = Mockito.mock(Context.class);
        SaxEventRecorder recorder = new SaxEventRecorder(initialContext);

        // The recorder should return the Context supplied via the constructor
        assertSame("getContext should return the Context passed to the constructor",
                initialContext, recorder.getContext());

        // 2. Set a different mock Context and verify that getContext returns the new instance
        Context newContext = Mockito.mock(Context.class);
        recorder.setContext(newContext);
        assertSame("After setContext, getContext should return the newly set Context",
                newContext, recorder.getContext());

        // 3. Verify that the ContextAware view of the recorder behaves identically
        ContextAware ca = recorder;
        assertSame("ContextAware#getContext should delegate to the same Context",
                newContext, ca.getContext());
    }
}
