package ch.qos.logback.core.joran.event;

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
        // Arrange: create the recorder and replace its internal ContextAwareImpl with a mock
        SaxEventRecorder recorder = new SaxEventRecorder();

        ContextAwareImpl mockImpl = Mockito.mock(ContextAwareImpl.class);
        Field field = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        field.setAccessible(true);
        field.set(recorder, mockImpl);

        Status mockStatus = Mockito.mock(Status.class);

        // Act: invoke the method under test
        recorder.addStatus(mockStatus);

        // Assert: verify that the delegate was called exactly once with the same status
        verify(mockImpl, times(1)).addStatus(mockStatus);
    }
}
