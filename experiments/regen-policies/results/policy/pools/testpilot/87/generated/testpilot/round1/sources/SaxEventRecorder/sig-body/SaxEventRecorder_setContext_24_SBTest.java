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
        // Arrange: create a mock Context and a fresh SaxEventRecorder
        Context mockContext = Mockito.mock(Context.class);
        SaxEventRecorder recorder = new SaxEventRecorder();

        // Act: set the context on the recorder
        recorder.setContext(mockContext);

        // Assert: the internal ContextAwareImpl must hold the same context
        Field field = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        field.setAccessible(true);
        ContextAwareImpl impl = (ContextAwareImpl) field.get(recorder);
        assertSame("The context set on the recorder should be stored in its ContextAwareImpl",
                mockContext, impl.getContext());

        // Additionally, the public ContextAware contract should expose the same context
        assertSame("The recorder should return the same context via ContextAware#getContext()",
                mockContext, ((ch.qos.logback.core.spi.ContextAware) recorder).getContext());
    }
}
