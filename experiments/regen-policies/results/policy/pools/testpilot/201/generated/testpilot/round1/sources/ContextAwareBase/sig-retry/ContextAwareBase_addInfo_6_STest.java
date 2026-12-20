package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.instanceOf;
import static org.mockito.Mockito.*;

public class ContextAwareBase_addInfo_6_STest {

    @Test
    public void testAddInfo() {
        // Arrange: create a ContextAwareBase instance and a mock StatusManager via a mock Context
        ContextAwareBase aware = new ContextAwareBase();
        StatusManager mockStatusManager = mock(StatusManager.class);
        Context mockContext = mock(Context.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        aware.setContext(mockContext);

        // Act: invoke addInfo with a test message
        String testMessage = "test info message";
        aware.addInfo(testMessage);

        // Assert: verify that a single status was added
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        // The status must be an InfoStatus
        assertThat(capturedStatus, instanceOf(InfoStatus.class));
        // The message must match the one we passed
        assertEquals(testMessage, capturedStatus.getMessage());
        // The origin (the object that generated the status) must be the ContextAwareBase instance
        assertSame(aware, capturedStatus.getOrigin());

        // Additionally, ensure that calling addInfo when no StatusManager is set does not throw
        aware.setContext(null); // no context → no status manager
        // This should simply return without NPE
        aware.addInfo("message without manager");
        // No further interaction can be verified because the manager is null
    }
}
