package ch.qos.logback.core.status;

import ch.qos.logback.core.status.NopStatusListener;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link NopStatusListener#addStatusEvent(Status)}.
 * The NopStatusListener is a no‑op implementation, therefore invoking
 * {@code addStatusEvent} must not alter its internal state and must not
 * interact with the supplied {@link Status} instance.
 */
public class NopStatusListener_addStatusEvent_1_STest {

    @Test
    public void testAddStatusEvent() {
        // Arrange: create the listener and a mock Status
        NopStatusListener listener = new NopStatusListener();
        Status mockStatus = Mockito.mock(Status.class);

        // Act: invoke the method under test
        listener.addStatusEvent(mockStatus);

        // Assert: the listener must not have recorded any status
        assertTrue("NopStatusListener should not store any status events",
                listener.getCopyOfStatusList().isEmpty());

        // Verify that the listener did not call any method on the mock Status
        Mockito.verifyZeroInteractions(mockStatus);
    }
}
