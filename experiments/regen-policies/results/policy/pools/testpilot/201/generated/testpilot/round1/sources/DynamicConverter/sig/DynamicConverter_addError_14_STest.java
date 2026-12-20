package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Test for {@link DynamicConverter#addError(String)}.
 */
public class DynamicConverter_addError_14_STest {

    // Minimal concrete implementation of the abstract DynamicConverter
    private static class TestConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return null; // not used in this test
        }
    }

    @Test
    public void testAddError() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the converter and inject the mocked context
        TestConverter converter = new TestConverter();
        converter.setContext(mockContext);

        // Act: invoke the method under test
        String errorMessage = "test error message";
        converter.addError(errorMessage);

        // Assert: verify that a Status with the correct message and level was added
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertEquals("The status message should match the supplied error message",
                errorMessage, capturedStatus.getMessage());
        assertEquals("The status level should be ERROR",
                Status.ERROR, capturedStatus.getLevel());
        // The status should be an instance of ErrorStatus (or a subclass thereof)
        assertTrue("The status should be an error status",
                capturedStatus.getClass().getSimpleName().toLowerCase().contains("error"));
    }
}
