package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DynamicConverter_addStatus_9_STest {

    @Test
    public void testAddStatus() {
        // Arrange: mock the Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Mock a Status instance
        Status mockStatus = Mockito.mock(Status.class);

        // Create a concrete instance of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return "";
            }
        };

        // Inject the mocked Context
        ((ContextAware) converter).setContext(mockContext);

        // Act: invoke the method under test
        converter.addStatus(mockStatus);

        // Assert: verify that the status was delegated to the StatusManager
        Mockito.verify(mockStatusManager).add(mockStatus);
    }
}
