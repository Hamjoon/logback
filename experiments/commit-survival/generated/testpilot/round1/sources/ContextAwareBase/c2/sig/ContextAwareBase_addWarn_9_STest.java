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
        // Arrange: create a ContextAwareBase and a mocked Context/StatusManager
        ContextAwareBase base = new ContextAwareBase();
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        base.setContext(mockContext);

        String warningMessage = "test warning";
        RuntimeException cause = new RuntimeException("test cause");

        // Act: invoke the method under test
        base.addWarn(warningMessage, cause);

        // Assert: a WarnStatus with the correct data was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status captured = statusCaptor.getValue();
        assertTrue("Captured status should be a WarnStatus", captured instanceof WarnStatus);
        assertEquals("Message should match", warningMessage, captured.getMessage());
        assertSame("Origin should be the ContextAwareBase instance", base, captured.getOrigin());

        // The throwable is stored in WarnStatus (a subclass of Status)
        WarnStatus warnStatus = (WarnStatus) captured;
        assertSame("Throwable should be the one passed in", cause, warnStatus.getThrowable());
    }
}
