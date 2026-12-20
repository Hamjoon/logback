package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Tests for {@link SaxEventRecorder#addWarn(String, Throwable)}.
 */
public class SaxEventRecorder_addWarn_22_SBTest {

    @Test
    public void testAddWarn() throws Exception {
        // Arrange: create a mock Context required by SaxEventRecorder's constructor
        Context mockContext = Mockito.mock(Context.class);
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext);

        // Replace the internal ContextAwareImpl with a mock to verify delegation
        ContextAwareImpl mockImpl = Mockito.mock(ContextAwareImpl.class);
        Field field = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        field.setAccessible(true);
        field.set(recorder, mockImpl);

        String warningMessage = "test warning";
        Throwable cause = new IllegalArgumentException("illegal argument");

        // Act: invoke the method under test
        recorder.addWarn(warningMessage, cause);

        // Assert: verify that the call was delegated to the mocked ContextAwareImpl
        verify(mockImpl, times(1)).addWarn(warningMessage, cause);
    }
}
