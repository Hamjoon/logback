package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class DynamicConverter_addError_15_STest {

    @Test
    public void testAddError() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create a concrete instance of DynamicConverter (anonymous subclass)
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // not used in this test
            }
        };
        // Set the mocked context so that addError can delegate to it
        converter.setContext(mockContext);

        String testMessage = "Test error message";
        Throwable testThrowable = new RuntimeException("Root cause");

        // Act: invoke the method under test
        converter.addError(testMessage, testThrowable);

        // Assert: verify that a Status was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertNotNull("A status should have been added", capturedStatus);
        // The implementation creates an ErrorStatus, but we only need to check the contract
        assertTrue("Status should be an ErrorStatus", capturedStatus instanceof ErrorStatus);
        assertEquals("Message should be propagated", testMessage, capturedStatus.getMessage());
        assertEquals("Throwable should be propagated", testThrowable, capturedStatus.getThrowable());
    }
}
