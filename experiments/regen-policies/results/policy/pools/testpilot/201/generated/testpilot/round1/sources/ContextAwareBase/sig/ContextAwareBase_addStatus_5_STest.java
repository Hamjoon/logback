package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextAwareBase#addStatus(Status)}.
 */
public class ContextAwareBase_addStatus_5_STest {

    // Simple concrete subclass so we can instantiate ContextAwareBase
    private static class TestableContextAware extends ContextAwareBase {
        // No extra behaviour needed
    }

    @Test
    public void testAddStatus() {
        // Arrange: mock Context and StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the object under test and inject the mock context
        TestableContextAware ca = new TestableContextAware();
        ca.setContext(mockContext);

        // Create a sample status
        Status status = new InfoStatus("test message", ca);

        // Act: add the status
        ca.addStatus(status);

        // Assert: the status manager received the status exactly once
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(status);
        // No other interactions should have occurred
        Mockito.verifyNoMoreInteractions(mockStatusManager);
    }
}
