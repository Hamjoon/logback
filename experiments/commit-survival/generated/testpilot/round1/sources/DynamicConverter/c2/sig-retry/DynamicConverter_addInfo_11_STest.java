package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class DynamicConverter_addInfo_11_STest {

    @Test
    public void testAddInfo() {
        // Create a concrete instance of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                // For the purpose of this test the conversion result is irrelevant
                return null;
            }
        };

        // Mock the Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Wire the mock context into the converter
        converter.setContext(mockContext);

        // Test data
        String testMessage = "sample info message";
        Throwable testThrowable = new RuntimeException("sample exception");

        // Invoke the method under test
        converter.addInfo(testMessage, testThrowable);

        // Capture the Status that was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();

        // Verify the captured Status contains the expected information
        assertEquals("Message should match the one passed to addInfo", testMessage, capturedStatus.getMessage());
        assertEquals("Throwable should be the one passed to addInfo", testThrowable, capturedStatus.getThrowable());
        assertEquals("Status level should be INFO", Status.INFO, capturedStatus.getLevel());
    }
}
