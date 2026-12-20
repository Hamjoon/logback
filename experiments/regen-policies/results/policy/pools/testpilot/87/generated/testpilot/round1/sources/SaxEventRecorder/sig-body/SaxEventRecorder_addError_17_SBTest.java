package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Tests for {@link SaxEventRecorder#addError(String, Throwable)}.
 */
public class SaxEventRecorder_addError_17_SBTest {

    @Test
    public void testAddError() throws Exception {
        // Arrange: create a recorder and replace its internal ContextAwareImpl with a mock
        SaxEventRecorder recorder = new SaxEventRecorder();

        ContextAwareImpl mockImpl = Mockito.mock(ContextAwareImpl.class);

        // The field is private; use reflection to inject the mock
        Field field = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        field.setAccessible(true);
        field.set(recorder, mockImpl);

        String expectedMsg = "test error message";
        Throwable expectedThrowable = new IllegalStateException("boom");

        // Act: invoke the method under test
        recorder.addError(expectedMsg, expectedThrowable);

        // Assert: verify that the mock ContextAwareImpl received the call with the same arguments
        verify(mockImpl, times(1)).addError(expectedMsg, expectedThrowable);
    }
}
