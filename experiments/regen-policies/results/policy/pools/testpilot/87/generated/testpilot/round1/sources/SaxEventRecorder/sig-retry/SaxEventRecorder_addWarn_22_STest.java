package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link SaxEventRecorder#addWarn(String, Throwable)}.
 */
public class SaxEventRecorder_addWarn_22_STest {

    @Test
    public void testAddWarn() {
        // Arrange: create a mock Context and a SaxEventRecorder instance
        Context mockContext = Mockito.mock(Context.class);
        // The mock Context must return a real StatusManager so that statuses are stored.
        // Use a simple implementation provided by Logback.
        StatusManager realStatusManager = new ch.qos.logback.core.status.SimpleStatusManager();
        Mockito.when(mockContext.getStatusManager()).thenReturn(realStatusManager);

        SaxEventRecorder recorder = new SaxEventRecorder(mockContext);

        String warningMessage = "test warning";
        RuntimeException cause = new RuntimeException("boom");

        // Act: invoke the method under test
        recorder.addWarn(warningMessage, cause);

        // Assert: a single WarnStatus should have been added to the recorder's status list
        List<Status> statusList = recorder.getContext()
                                          .getStatusManager()
                                          .getCopyOfStatusList();

        assertEquals("Exactly one status should be recorded", 1, statusList.size());

        Status status = statusList.get(0);
        assertTrue("Recorded status should be a WarnStatus", status instanceof WarnStatus);
        assertEquals("Status level should be WARN", Status.WARN, status.getLevel());
        assertEquals("Message should match the one supplied", warningMessage, status.getMessage());
        assertSame("Throwable should be the same instance supplied", cause, status.getThrowable());
        assertSame("Origin of the status should be the recorder itself", recorder, status.getOrigin());
    }
}
