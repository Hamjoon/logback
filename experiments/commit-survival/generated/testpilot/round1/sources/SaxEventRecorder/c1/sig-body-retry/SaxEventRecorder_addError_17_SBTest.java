package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Tests the {@code addError(String, Throwable)} method of {@link SaxEventRecorder}.
 * The method should delegate the call to the internal {@link ContextAwareImpl}
 * instance.
 */
public class SaxEventRecorder_addError_17_SBTest {

    @Test
    public void testAddError() throws Exception {
        // Arrange: create a recorder with a mock Context and replace its internal ContextAwareImpl with a mock
        Context mockContext = Mockito.mock(Context.class);
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext);

        // Obtain the private field that holds the ContextAwareImpl instance
        Field implField = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        implField.setAccessible(true);

        // Create a mock ContextAwareImpl and inject it
        ContextAwareImpl mockImpl = Mockito.mock(ContextAwareImpl.class);
        implField.set(recorder, mockImpl);

        // Prepare test data
        String testMessage = "sample error message";
        RuntimeException testException = new RuntimeException("sample cause");

        // Act: invoke the method under test
        recorder.addError(testMessage, testException);

        // Assert: verify that the mock ContextAwareImpl received the call exactly once
        verify(mockImpl, times(1)).addError(testMessage, testException);
    }
}
