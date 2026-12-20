package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class DynamicConverter_addStatus_9_STest {

    @Test
    public void testAddStatus() {
        // Arrange: create mocks for Context, StatusManager and Status
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        Status mockStatus = mock(Status.class);

        // Stub the context to return the mocked StatusManager
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create a concrete instance of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // not needed for this test
            }
        };

        // Set the mocked context on the converter (inherited from ContextAwareBase)
        ((ContextAwareBase) converter).setContext(mockContext);

        // Act: invoke the method under test
        converter.addStatus(mockStatus);

        // Assert: verify that the status was forwarded to the StatusManager
        verify(mockStatusManager, times(1)).add(mockStatus);
        // Also ensure no other interactions occurred
        verifyNoMoreInteractions(mockStatusManager);
    }
}
