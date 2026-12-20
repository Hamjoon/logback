package ch.qos.logback.core.spi;

import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

/**
 * Tests for {@link ContextAwareBase#addWarn(String, Throwable)}.
 */
public class ContextAwareBase_addWarn_9_SBTest {

    /**
     * Verifies that {@code addWarn(String, Throwable)} creates a {@link WarnStatus}
     * with the supplied message, throwable and the declared origin, and forwards it
     * to the {@link StatusManager}.
     */
    @Test
    public void testAddWarn() {
        // Arrange ------------------------------------------------------------
        // Create a concrete instance of ContextAwareBase (anonymous subclass)
        ContextAwareBase aware = new ContextAwareBase() { };
        // Mock the StatusManager that will receive the status
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        // Directly set the protected fields (test class is in the same package)
        aware.statusManager = mockStatusManager;
        // Define a distinct origin object to be returned by getDeclaredOrigin()
        Object origin = new Object();
        aware.declaredOrigin = origin;
        // Prepare test data
        String testMessage = "warning message";
        Throwable testThrowable = new IllegalArgumentException("illegal argument");

        // Act ----------------------------------------------------------------
        aware.addWarn(testMessage, testThrowable);

        // Assert -------------------------------------------------------------
        // Capture the status that was added to the manager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status captured = statusCaptor.getValue();
        // It must be a WarnStatus
        assertTrue("Captured status should be a WarnStatus", captured instanceof WarnStatus);
        WarnStatus warnStatus = (WarnStatus) captured;

        // Verify message, throwable and origin
        assertEquals("Message should match", testMessage, warnStatus.getMessage());
        assertSame("Throwable should be the same instance", testThrowable, warnStatus.getThrowable());
        assertSame("Origin should be the declared origin", origin, warnStatus.getOrigin());
    }
}
