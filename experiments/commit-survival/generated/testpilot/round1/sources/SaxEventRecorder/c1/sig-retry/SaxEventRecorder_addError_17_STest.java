package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_addError_17_STest {

    @Test
    public void testAddError() {
        // Arrange: create a recorder with a context (the only constructor that exists)
        Context context = new ContextBase();
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        // The recorder already holds the context, but we set it again to be explicit
        recorder.setContext(context);

        // Act: invoke the method under test
        String expectedMessage = "Test error message";
        IllegalArgumentException expectedCause = new IllegalArgumentException("cause");
        recorder.addError(expectedMessage, expectedCause);

        // Assert: the context's StatusManager must contain an error status with the same
        // message and throwable that we supplied.
        StatusManager statusManager = context.getStatusManager();
        assertNotNull("StatusManager should not be null", statusManager);

        List<Status> statusList = statusManager.getCopyOfStatusList();
        assertFalse("Status list should contain at least one entry", statusList.isEmpty());

        Status matchingStatus = null;
        for (Status s : statusList) {
            if (expectedMessage.equals(s.getMessage())
                    && s.getThrowable() == expectedCause
                    && s.getLevel() == Status.ERROR) {
                matchingStatus = s;
                break;
            }
        }

        assertNotNull("An error status with the expected message and throwable must be recorded", matchingStatus);
        assertEquals("Status level must be ERROR", Status.ERROR, matchingStatus.getLevel());
        assertEquals("Message must match the one supplied", expectedMessage, matchingStatus.getMessage());
        assertSame("Throwable must be the same instance supplied", expectedCause, matchingStatus.getThrowable());
    }
}
