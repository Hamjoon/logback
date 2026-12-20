package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class DynamicConverter_addStatus_9_STest {

    @Test
    public void testAddStatus() {
        // Arrange: mock the Context and its StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create a concrete instance of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                // For this test the conversion result is irrelevant
                return null;
            }
        };
        converter.setContext(mockContext);

        // Mock a Status instance
        Status mockStatus = mock(Status.class);

        // Act: invoke the method under test
        converter.addStatus(mockStatus);

        // Assert: verify that the status was delegated to the StatusManager
        verify(mockStatusManager, times(1)).add(mockStatus);
        // Also ensure the converter still holds the same context
        assertSame(mockContext, converter.getContext());
    }
}
