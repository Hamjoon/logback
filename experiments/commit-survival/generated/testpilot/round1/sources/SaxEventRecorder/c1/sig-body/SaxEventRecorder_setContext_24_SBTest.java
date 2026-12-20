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

        // Act: invoke the method under test
        recorder.setContext(mockContext);

        // Assert: the internal ContextAwareImpl must hold the same Context instance
        Field field = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        field.setAccessible(true);
        Object implObj = field.get(recorder);
        assertNotNull("contextAwareImpl should not be null after setContext", implObj);
        assertTrue("contextAwareImpl should be an instance of ContextAwareImpl",
                implObj instanceof ContextAwareImpl);

        ContextAwareImpl impl = (ContextAwareImpl) implObj;
        assertSame("The Context stored in ContextAwareImpl must be the one passed to setContext",
                mockContext, impl.getContext());
    }
}
