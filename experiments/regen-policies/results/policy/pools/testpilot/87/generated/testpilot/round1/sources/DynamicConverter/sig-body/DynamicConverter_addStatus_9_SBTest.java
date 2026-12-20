package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

public class DynamicConverter_addStatus_9_SBTest {

    @Test
    public void testAddStatus() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create a concrete instance of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {};
        converter.setContext(mockContext);

        // Mock a Status instance
        Status mockStatus = Mockito.mock(Status.class);

        // Act: invoke the method under test
        converter.addStatus(mockStatus);

        // Assert: verify that the Status was delegated to the StatusManager
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(mockStatus);
    }
}
