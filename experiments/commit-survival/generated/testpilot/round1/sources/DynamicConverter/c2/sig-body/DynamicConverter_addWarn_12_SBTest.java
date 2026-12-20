package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class DynamicConverter_addWarn_12_SBTest {

    /**
     * A concrete subclass of {@link DynamicConverter} that exposes the protected {@code cab}
     * field so that we can verify its interactions.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return null; // not needed for this test
        }

        ContextAwareBase getCab() {
            return cab;
        }
    }

    @Test
    public void testAddWarn() {
        // Arrange: mock the Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the converter and inject the mocked context
        TestDynamicConverter converter = new TestDynamicConverter();
        converter.setContext(mockContext);

        // Act: call addWarn on the converter
        String warningMessage = "test warning";
        converter.addWarn(warningMessage);

        // Assert: verify that the StatusManager received a WARN status with the correct message
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertNotNull("A Status should have been added", capturedStatus);
        assertEquals("The status level should be WARN", Status.WARN, capturedStatus.getLevel());
        assertEquals("The status message should match the warning message",
                warningMessage, capturedStatus.getMessage());
    }
}
