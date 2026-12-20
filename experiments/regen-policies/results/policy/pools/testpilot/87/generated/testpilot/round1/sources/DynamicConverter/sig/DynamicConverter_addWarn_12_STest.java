package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

/**
 * Tests for {@link DynamicConverter#addWarn(String)}.
 */
public class DynamicConverter_addWarn_12_STest {

    @Test
    public void testAddWarn() {
        // Arrange: create mocks for Context and StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create a concrete instance of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // not used in this test
            }
        };
        converter.setContext(mockContext);

        // Act: invoke the method under test
        String warningMessage = "test warning message";
        converter.addWarn(warningMessage);

        // Assert: verify that a WARN Status was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertNotNull("Status should not be null", capturedStatus);
        assertEquals("Status level should be WARN", Status.WARN, capturedStatus.getLevel());
        assertEquals("Status message should match the warning message", warningMessage, capturedStatus.getMessage());
    }
}
