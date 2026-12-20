package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class DynamicConverter_addWarn_13_STest {

    @Test
    public void testAddWarn() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create a concrete instance of the abstract DynamicConverter
        DynamicConverter<String> converter = new DynamicConverter<String>() {
            @Override
            public String convert(String event) {
                return null; // not used in this test
            }
        };
        converter.setContext(mockContext);

        // Act: invoke addWarn with a message and an exception
        String warningMessage = "test warning";
        RuntimeException exception = new RuntimeException("boom");
        converter.addWarn(warningMessage, exception);

        // Assert: a WarnStatus should have been added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be a WarnStatus", capturedStatus instanceof WarnStatus);
        assertEquals("Message should match", warningMessage, capturedStatus.getMessage());
        assertSame("Throwable should be the same instance", exception, capturedStatus.getThrowable());
        assertEquals("Level should be WARN", Status.WARN, capturedStatus.getLevel());
        assertSame("Origin should be the converter instance", converter, capturedStatus.getOrigin());
    }
}
