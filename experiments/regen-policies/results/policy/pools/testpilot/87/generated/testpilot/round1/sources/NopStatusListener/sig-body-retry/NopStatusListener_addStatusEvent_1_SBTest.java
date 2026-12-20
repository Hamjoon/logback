package ch.qos.logback.core.status;

import ch.qos.logback.core.status.NopStatusListener;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class NopStatusListener_addStatusEvent_1_SBTest {

    @Test
    public void testAddStatusEvent() {
        // Arrange: create the listener and a mock Status
        NopStatusListener listener = new NopStatusListener();
        Status mockStatus = mock(Status.class);

        // Act: invoke the method under test (it should be a no‑op)
        listener.addStatusEvent(mockStatus);

        // Assert: ensure that the mock Status was not interacted with
        // In newer Mockito versions, verifyZeroInteractions is replaced by verifyNoInteractions
        verifyNoInteractions(mockStatus);
    }
}
