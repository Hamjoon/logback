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
        // Arrange: create the recorder and a mock Context
        SaxEventRecorder recorder = new SaxEventRecorder();
        Context mockContext = Mockito.mock(Context.class);

        // Act: set the context on the recorder
        recorder.setContext(mockContext);

        // Assert: the internal ContextAwareImpl must hold the same context instance
        Field field = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        field.setAccessible(true);
        ContextAwareImpl impl = (ContextAwareImpl) field.get(recorder);
        assertNotNull("ContextAwareImpl should not be null after setContext", impl);
        assertSame("The context stored in ContextAwareImpl must be the one supplied", mockContext, impl.getContext());
    }
}
