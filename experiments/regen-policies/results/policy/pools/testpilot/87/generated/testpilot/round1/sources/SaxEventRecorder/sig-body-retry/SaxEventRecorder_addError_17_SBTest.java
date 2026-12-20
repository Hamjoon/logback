package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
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
        // Arrange: create a recorder with a dummy Context (required by the constructor)
        Context dummyContext = Mockito.mock(Context.class);
        // The two‑argument constructor is also available; we can pass a mock ElementPath.
        ElementPath dummyPath = Mockito.mock(ElementPath.class);
        SaxEventRecorder recorder = new SaxEventRecorder(dummyContext, dummyPath);

        // Replace the internal ContextAwareImpl with a mock so we can verify the delegation.
        ContextAwareImpl mockImpl = Mockito.mock(ContextAwareImpl.class);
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
