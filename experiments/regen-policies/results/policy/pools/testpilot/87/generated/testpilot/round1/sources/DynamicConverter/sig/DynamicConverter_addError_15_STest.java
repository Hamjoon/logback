package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link DynamicConverter#addError(String, Throwable)}.
 */
public class DynamicConverter_addError_15_STest {

    /**
     * A minimal concrete implementation of {@link DynamicConverter} so that we can
     * instantiate it. The {@code convert} method is not used in this test.
     */
    private static class TestConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return null;
        }
    }

    @Test
    public void testAddError() {
        // Arrange – create a concrete converter and inject a mocked Context/StatusManager
        TestConverter converter = new TestConverter();

        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // ContextAwareBase (the superclass of DynamicConverter) provides setContext()
        converter.setContext(mockContext);

        String testMessage = "test error message";
        RuntimeException testException = new RuntimeException("root cause");

        // Act – invoke the method under test
        converter.addError(testMessage, testException);

        // Assert – verify that a single ErrorStatus was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertNotNull("A status should have been added", capturedStatus);
        assertTrue("The status should be an instance of ErrorStatus",
                capturedStatus instanceof ErrorStatus);
        assertEquals("Message should be propagated to the status",
                testMessage, capturedStatus.getMessage());
        assertSame("Throwable should be the same instance passed to addError",
                testException, capturedStatus.getThrowable());
        // The origin of the status should be the converter itself
        assertSame("Origin should be the converter instance", converter, capturedStatus.getOrigin());
    }
}
