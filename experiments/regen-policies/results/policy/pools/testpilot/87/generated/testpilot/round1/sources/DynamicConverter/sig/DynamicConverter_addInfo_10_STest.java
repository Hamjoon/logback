package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class DynamicConverter_addInfo_10_STest {

    @Test
    public void testAddInfo() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create a concrete instance of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // not needed for this test
            }
        };
        converter.setContext(mockContext);

        // Act: invoke the method under test
        String testMessage = "test info message";
        converter.addInfo(testMessage);

        // Assert: a Status with the correct message and type was added
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertEquals("The status message should match the supplied string", testMessage, capturedStatus.getMessage());
        assertTrue("The status should be an InfoStatus", capturedStatus instanceof InfoStatus);
        assertNull("The throwable associated with the status should be null", capturedStatus.getThrowable());
    }
}
