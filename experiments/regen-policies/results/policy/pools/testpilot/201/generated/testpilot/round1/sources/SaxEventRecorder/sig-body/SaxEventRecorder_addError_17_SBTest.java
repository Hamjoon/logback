package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link SaxEventRecorder#addError(String)}.
 */
public class SaxEventRecorder_addError_17_SBTest {

    @Test
    public void testAddError() throws Exception {
        // Arrange: create a recorder with a mocked Context
        Context mockContext = Mockito.mock(Context.class);
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext);

        // Replace the internal ContextAwareImpl with a mock
        ContextAwareImpl mockImpl = Mockito.mock(ContextAwareImpl.class);
        Field field = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        field.setAccessible(true);
        field.set(recorder, mockImpl);

        String testMessage = "Test error message";

        // Act: invoke the method under test
        recorder.addError(testMessage);

        // Assert: verify that the mock ContextAwareImpl received the call
        Mockito.verify(mockImpl, Mockito.times(1)).addError(testMessage);
        Mockito.verifyNoMoreInteractions(mockImpl);
    }
}
