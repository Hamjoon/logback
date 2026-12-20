package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.times;

/**
 * Tests the {@link SaxEventRecorder#addStatus(Status)} method.
 * The method should delegate the call to the internal {@code ContextAwareImpl}
 * instance. This test replaces the internal {@code contextAwareImpl} with a
 * Mockito mock and verifies that the delegation occurs exactly once.
 */
public class SaxEventRecorder_addStatus_20_SBTest {

    @Test
    public void testAddStatus() throws Exception {
        // Arrange: create a mock Context (required by SaxEventRecorder's constructor)
        Context mockContext = Mockito.mock(Context.class);
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext);

        // Obtain the private field that holds the ContextAwareImpl instance
        Field caField = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        caField.setAccessible(true);

        // Create a mock ContextAwareImpl and inject it
        ContextAwareImpl mockContextAware = Mockito.mock(ContextAwareImpl.class);
        caField.set(recorder, mockContextAware);

        // Create a simple Status instance
        Status status = new InfoStatus("test message", null);

        // Act: invoke the method under test
        recorder.addStatus(status);

        // Assert: verify that the mock's addStatus method was called once with the same status
        Mockito.verify(mockContextAware, times(1)).addStatus(status);
    }
}
