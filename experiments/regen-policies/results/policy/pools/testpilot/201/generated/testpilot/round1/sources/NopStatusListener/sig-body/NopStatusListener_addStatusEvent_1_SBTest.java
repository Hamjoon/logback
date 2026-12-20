package ch.qos.logback.core.status;

import ch.qos.logback.core.status.NopStatusListener;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NopStatusListener#addStatusEvent(Status)}.
 * The method is a no‑op, so the test verifies that it does not
 * interact with the supplied {@link Status} instance and does not
 * throw any exception.
 */
public class NopStatusListener_addStatusEvent_1_SBTest {

    @Test
    public void testAddStatusEvent() {
        // Arrange: create the listener and a mock Status
        NopStatusListener listener = new NopStatusListener();
        Status mockStatus = Mockito.mock(Status.class);

        // Act: invoke the method under test
        listener.addStatusEvent(mockStatus);

        // Assert: the method should not have interacted with the mock
        Mockito.verifyNoInteractions(mockStatus);

        // Additionally, ensure the listener instance is still usable
        assertNotNull(listener);
    }
}
