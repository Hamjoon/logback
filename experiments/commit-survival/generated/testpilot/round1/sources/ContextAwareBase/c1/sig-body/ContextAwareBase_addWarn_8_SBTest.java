package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextAwareBase_addWarn_8_SBTest {

    /**
     * Verifies that {@link ContextAwareBase#addWarn(String)} creates a {@link WarnStatus}
     * with the supplied message and the correct origin, and forwards it to the
     * {@link StatusManager} obtained from the associated {@link Context}.
     */
    @Test
    public void testAddWarn() {
        // Arrange – create a concrete instance of ContextAwareBase
        ContextAwareBase aware = new ContextAwareBase() { };

        // Mock Context and StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        aware.setContext(mockContext);

        // Act – invoke the method under test
        String testMessage = "warning issued by test";
        aware.addWarn(testMessage);

        // Assert – capture the Status passed to the manager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status captured = statusCaptor.getValue();
        assertTrue("Captured status should be a WarnStatus", captured instanceof WarnStatus);
        WarnStatus warnStatus = (WarnStatus) captured;

        // Message must be exactly the one we supplied
        assertEquals("Message stored in WarnStatus is incorrect", testMessage, warnStatus.getMessage());

        // Origin must be the concrete class name of the ContextAwareBase instance
        String expectedOrigin = aware.getClass().getName();
        assertEquals("Origin stored in WarnStatus is incorrect", expectedOrigin, warnStatus.getOrigin());
    }
}
