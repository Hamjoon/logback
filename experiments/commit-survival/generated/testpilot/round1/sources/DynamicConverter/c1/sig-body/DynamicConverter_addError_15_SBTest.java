package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class DynamicConverter_addError_15_SBTest {

    // Minimal concrete implementation of the abstract DynamicConverter
    private static class TestConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return "";
        }
    }

    @Test
    public void testAddError() {
        // Arrange: create converter and mock infrastructure
        TestConverter converter = new TestConverter();

        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // The converter must be aware of the context so that its internal
        // ContextAwareBase (cab) forwards the status to the mock status manager.
        converter.setContext(mockContext);

        String errorMessage = "test error message";
        RuntimeException cause = new RuntimeException("root cause");

        // Act: invoke the method under test
        converter.addError(errorMessage, cause);

        // Assert: verify that a status was added to the status manager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertNotNull("A status should have been captured", capturedStatus);
        assertTrue("Captured status should be an ErrorStatus",
                capturedStatus instanceof ErrorStatus);
        assertEquals("Message should be forwarded unchanged",
                errorMessage, capturedStatus.getMessage());
        assertSame("Throwable should be the same instance passed to addError",
                cause, capturedStatus.getThrowable());
    }
}
