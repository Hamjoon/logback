package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SaxEventRecorder_addStatus_20_SBTest {

    @Test
    public void testAddStatus() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the recorder and inject the mocked context
        SaxEventRecorder recorder = new SaxEventRecorder();
        recorder.setContext(mockContext);

        // Mock a Status instance
        Status mockStatus = Mockito.mock(Status.class);

        // Act: add the status
        recorder.addStatus(mockStatus);

        // Assert: verify that the status was forwarded to the StatusManager
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(mockStatus);
    }
}
