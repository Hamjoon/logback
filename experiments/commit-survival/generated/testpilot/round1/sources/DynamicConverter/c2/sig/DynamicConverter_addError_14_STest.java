package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class DynamicConverter_addError_14_STest {

    // Minimal concrete implementation of the abstract DynamicConverter
    private static class TestDynamicConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return null; // not needed for this test
        }
    }

    @Test
    public void testAddError() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the converter and inject the mocked context
        TestDynamicConverter converter = new TestDynamicConverter();
        converter.setContext(mockContext);

        // Act: invoke the method under test
        String errorMessage = "something went wrong";
        converter.addError(errorMessage);

        // Assert: verify that a Status was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertNotNull("A status should have been added", capturedStatus);
        assertTrue("The status should be an ErrorStatus",
                capturedStatus instanceof ErrorStatus);
        assertEquals("The error message should be preserved",
                errorMessage, capturedStatus.getMessage());
        assertSame("The origin of the status should be the converter instance",
                converter, capturedStatus.getOrigin());
    }
}
