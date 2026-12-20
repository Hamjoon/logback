package ch.qos.logback.core.status;

import ch.qos.logback.core.status.NopStatusListener;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link NopStatusListener#addStatusEvent(Status)}.
 * The NopStatusListener is a no‑op implementation, therefore invoking
 * {@code addStatusEvent} must not alter any observable state and must not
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

        // Assert: there is no observable state change.
        // NopStatusListener does not expose any internal collection, so the only
        // thing we can verify is that the listener instance is still usable and
        // unchanged.
        assertNotNull("Listener should still be non‑null after addStatusEvent", listener);

        // Verify that the listener did not call any method on the mock Status
        Mockito.verifyNoInteractions(mockStatus);
    }
}
