package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

/**
 * Tests {@link DynamicConverter#addWarn(String, Throwable)}.
 */
public class DynamicConverter_addWarn_13_STest {

    @Test
    public void testAddWarn() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Concrete instance of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return "";
            }
        };
        converter.setContext(mockContext);

        String warningMessage = "test warning";
        RuntimeException cause = new RuntimeException("test cause");

        // Act: invoke the method under test
        converter.addWarn(warningMessage, cause);

        // Assert: a WarnStatus with the correct data was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be a WarnStatus", capturedStatus instanceof WarnStatus);
        WarnStatus warnStatus = (WarnStatus) capturedStatus;

        assertEquals("Message should match", warningMessage, warnStatus.getMessage());
        assertSame("Throwable should be the one passed in", cause, warnStatus.getThrowable());
        assertSame("Origin should be the converter instance", converter, warnStatus.getOrigin());
    }
}
