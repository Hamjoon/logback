package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

/**
 * Test for {@link DynamicConverter#addWarn(String)}.
 */
public class DynamicConverter_addWarn_12_STest {

    /**
     * Minimal concrete implementation of {@link DynamicConverter} required for testing.
     */
    private static class TestConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            // No conversion needed for this test.
            return null;
        }
    }

    @Test
    public void testAddWarn() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create a concrete instance of the abstract DynamicConverter
        TestConverter converter = new TestConverter();
        converter.setContext(mockContext);

        // Act: invoke the method under test
        String warningMessage = "test warning";
        converter.addWarn(warningMessage);

        // Assert: a WARN status with the correct message was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertEquals(Status.WARN, capturedStatus.getLevel());
        assertEquals(warningMessage, capturedStatus.getMessage());
    }
}
