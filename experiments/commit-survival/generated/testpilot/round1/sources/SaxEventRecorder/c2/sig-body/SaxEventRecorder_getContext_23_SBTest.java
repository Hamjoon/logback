package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SaxEventRecorder_getContext_23_SBTest {

    @Test
    public void testGetContext() {
        // create the recorder
        SaxEventRecorder recorder = new SaxEventRecorder();

        // 1. By default the context should be null
        assertNull("Context should be null before it is set", recorder.getContext());

        // 2. Set a mock Context and verify that getContext returns the same instance
        Context mockContext = Mockito.mock(Context.class);
        recorder.setContext(mockContext);
        assertSame("getContext should return the Context that was set", mockContext, recorder.getContext());

        // 3. Verify that the ContextAware view of the recorder behaves identically
        ContextAware ca = recorder;
        assertSame("ContextAware#getContext should delegate to the same Context", mockContext, ca.getContext());
    }
}
