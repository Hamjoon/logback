package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.SimpleStatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_addInfo_19_SBTest {

    @Test
    public void testAddInfo() {
        // Arrange: create a mock Context that returns a real SimpleStatusManager
        Context mockContext = Mockito.mock(Context.class);
        SimpleStatusManager statusManager = new SimpleStatusManager();
        Mockito.when(mockContext.getStatusManager()).thenReturn(statusManager);

        // Create the recorder and inject the mock context
        SaxEventRecorder recorder = new SaxEventRecorder();
        recorder.setContext(mockContext);

        String testMessage = "info message for testing";
        RuntimeException testException = new RuntimeException("test cause");

        // Act: invoke the method under test
        recorder.addInfo(testMessage, testException);

        // Assert: the status manager should contain exactly one INFO status with the given message and throwable
        List<Status> statusList = statusManager.getCopyOfStatusList();
        assertEquals("Exactly one status should have been recorded", 1, statusList.size());

        Status recordedStatus = statusList.get(0);
        assertEquals("The recorded status should be INFO level", Status.INFO, recordedStatus.getLevel());
        assertEquals("The recorded message should match the supplied one", testMessage, recordedStatus.getMessage());
        assertSame("The recorded throwable should be the same instance supplied", testException, recordedStatus.getThrowable());
    }
}
