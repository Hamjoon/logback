package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class DynamicConverter_addError_14_STest {

    @Test
    public void testAddError() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create a concrete instance of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String getName() {
                return "test-converter";
            }

            @Override
            public String convert(Object event) {
                return null; // not used in this test
            }
        };
        converter.setContext(mockContext);

        // Act: invoke the method under test
        String errorMessage = "something went wrong";
        converter.addError(errorMessage);

        // Assert: verify that a Status with the correct message was added
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).addStatus(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertNotNull("Status should not be null", capturedStatus);
        assertTrue("Status should be an ErrorStatus", capturedStatus instanceof ErrorStatus);
        assertEquals("Error message should match", errorMessage, capturedStatus.getMessage());
    }
}
