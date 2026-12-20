package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class DynamicConverter_addStatus_9_STest {

    // Minimal concrete implementation of the abstract DynamicConverter
    private static class TestDynamicConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return null; // not needed for this test
        }
    }

    @Test
    public void testAddStatus() {
        // Arrange: create mocks for Context, StatusManager and Status
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        Status mockStatus = mock(Status.class);

        // When the context is asked for its StatusManager, return the mock
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the converter and inject the mocked context
        TestDynamicConverter converter = new TestDynamicConverter();
        converter.setContext(mockContext);

        // Act: add a status via the method under test
        converter.addStatus(mockStatus);

        // Assert: verify that the status was delegated to the StatusManager
        verify(mockStatusManager, times(1)).add(mockStatus);
        // Also ensure the converter still holds the same context
        assertSame(mockContext, converter.getContext());
    }
}
