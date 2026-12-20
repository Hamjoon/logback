package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ContextAwareBase_addWarn_9_STest {

    @Test
    public void testAddWarn() {
        // Arrange: create a ContextAwareBase and wire a mocked Context/StatusManager
        ContextAwareBase base = new ContextAwareBase();

        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        base.setContext(mockContext);

        RuntimeException exception = new RuntimeException("test exception");
        String warningMessage = "test warning";

        // Act: invoke the method under test
        base.addWarn(warningMessage, exception);

        // Assert: a WarnStatus with the correct data was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be a WarnStatus", capturedStatus instanceof WarnStatus);

        WarnStatus warnStatus = (WarnStatus) capturedStatus;
        assertEquals("Message should match", warningMessage, warnStatus.getMessage());
        assertSame("Throwable should be the same instance", exception, warnStatus.getThrowable());
        assertSame("Origin should be the ContextAwareBase instance", base, warnStatus.getOrigin());
    }
}
