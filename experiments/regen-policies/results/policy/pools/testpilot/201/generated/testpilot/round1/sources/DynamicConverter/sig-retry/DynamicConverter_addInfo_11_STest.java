package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class DynamicConverter_addInfo_11_STest {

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
                return null; // not used in this test
            }
        };
        converter.setContext(mockContext);

        String testMessage = "test info message";
        Throwable testThrowable = new RuntimeException("test cause");

        // Act: invoke the method under test
        converter.addInfo(testMessage, testThrowable);

        // Assert: verify that a Status with the correct data was added
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertEquals("Message should match the one passed to addInfo", testMessage, capturedStatus.getMessage());
        assertSame("Throwable should be the same instance passed to addInfo", testThrowable, capturedStatus.getThrowable());
        assertEquals("Status level should be INFO", Status.INFO, capturedStatus.getLevel());
    }
}
