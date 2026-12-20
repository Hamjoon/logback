package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Tests the {@code addStatus(Status)} method of {@link SaxEventRecorder}.
 * The method should delegate the call to the internal {@code ContextAwareImpl}
 * instance.
 */
public class SaxEventRecorder_addStatus_21_SBTest {

    @Test
    public void testAddStatus() throws Exception {
        // Arrange: create a mock Context required by SaxEventRecorder's constructor
        Context mockContext = Mockito.mock(Context.class);
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext);

        // Replace the internal ContextAwareImpl with a mock so we can verify delegation
        ContextAwareImpl mockImpl = Mockito.mock(ContextAwareImpl.class);
        Field field = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        field.setAccessible(true);
        field.set(recorder, mockImpl);

        // Mock a Status instance to pass to the method under test
        Status mockStatus = Mockito.mock(Status.class);

        // Act: invoke the method under test
        recorder.addStatus(mockStatus);

        // Assert: verify that the delegate was called exactly once with the same status
        verify(mockImpl, times(1)).addStatus(mockStatus);
    }
}
