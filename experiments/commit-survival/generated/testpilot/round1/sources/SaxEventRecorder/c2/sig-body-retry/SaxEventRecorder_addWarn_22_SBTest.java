package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Tests that {@link SaxEventRecorder#addWarn(String, Throwable)} correctly delegates
 * to its internal {@link ContextAwareImpl}.
 */
public class SaxEventRecorder_addWarn_22_SBTest {

    @Test
    public void testAddWarn() throws Exception {
        // Arrange: mock the Context required by SaxEventRecorder's constructor
        Context mockContext = Mockito.mock(Context.class);
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext);

        // Replace the internal ContextAwareImpl with a mock
        ContextAwareImpl mockImpl = Mockito.mock(ContextAwareImpl.class);
        Field field = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        field.setAccessible(true);
        field.set(recorder, mockImpl);

        String expectedMsg = "warning message";
        RuntimeException expectedEx = new RuntimeException("boom");

        // Act: invoke the method under test
        recorder.addWarn(expectedMsg, expectedEx);

        // Assert: verify that the mock ContextAwareImpl received the call exactly once
        verify(mockImpl, times(1)).addWarn(expectedMsg, expectedEx);
    }
}
