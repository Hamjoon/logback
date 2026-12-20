package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Test for {@link SaxEventRecorder#addStatus(Status)}.
 * The method should delegate the call to the internal {@code ContextAwareImpl}
 * instance. This test replaces the private {@code contextAwareImpl} field with a
 * Mockito mock and verifies that the delegation occurs exactly once.
 */
public class SaxEventRecorder_addStatus_20_SBTest {

    @Test
    public void testAddStatus() throws Exception {
        // Arrange: mock a Context required by the SaxEventRecorder constructor
        Context mockContext = Mockito.mock(Context.class);
        // Create the recorder using the mocked Context
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext);

        // Replace the internal ContextAwareImpl with a Mockito mock
        ContextAwareImpl mockImpl = Mockito.mock(ContextAwareImpl.class);
        Field field = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        field.setAccessible(true);
        field.set(recorder, mockImpl);

        // Create a simple Status instance
        Status status = new InfoStatus("test message", null);

        // Act: invoke the method under test
        recorder.addStatus(status);

        // Assert: verify that the mock's addStatus was called exactly once with the same status
        verify(mockImpl, times(1)).addStatus(status);
    }
}
