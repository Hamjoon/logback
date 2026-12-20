package ch.qos.logback.core.status;

import ch.qos.logback.core.status.NopStatusListener;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link NopStatusListener#addStatusEvent(Status)}.
 * The NopStatusListener is a no‑op implementation, so the method should
 * simply return without interacting with the supplied {@link Status}
 * instance or throwing any exception.
 */
public class NopStatusListener_addStatusEvent_1_STest {

    @Test
    public void testAddStatusEvent() {
        // Arrange: create the listener and a mock Status
        NopStatusListener listener = new NopStatusListener();
        Status mockStatus = Mockito.mock(Status.class);

        // Act: invoke the method under test
        listener.addStatusEvent(mockStatus);

        // Assert: no exception was thrown and the mock Status was not interacted with
        Mockito.verifyZeroInteractions(mockStatus);
        // Additionally, the listener should still be the same instance (trivial sanity check)
        assertNotNull(listener);
    }
}
