package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_addInfo_19_SBTest {

    @Test
    public void testAddInfo() {
        // Arrange: create a mock Context and a mock StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // SaxEventRecorder does not have a no‑arg constructor; use the constructor that takes a Context
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext);

        String testMessage = "info message for testing";
        RuntimeException testException = new RuntimeException("test cause");

        // Act: invoke the method under test
        recorder.addInfo(testMessage, testException);

        // Assert: verify that the recorder added exactly one INFO status with the expected data
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        List<Status> captured = statusCaptor.getAllValues();
        assertEquals("Exactly one status should have been recorded", 1, captured.size());

        Status recordedStatus = captured.get(0);
        assertEquals("The recorded status should be INFO level", Status.INFO, recordedStatus.getLevel());
        assertEquals("The recorded message should match the supplied one", testMessage, recordedStatus.getMessage());
        assertSame("The recorded throwable should be the same instance supplied",
                testException, recordedStatus.getThrowable());
    }
}
