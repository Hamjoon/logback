package ch.qos.logback.core.status;

import ch.qos.logback.core.status.NopStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test for {@link NopStatusListener#addStatusEvent(Status)}.
 * The NopStatusListener is a no‑op implementation, so the test verifies that
 * invoking the method does not interact with the supplied {@link Status}
 * instance and does not throw any exception.
 */
public class NopStatusListener_addStatusEvent_1_STest {

    @Test
    public void testAddStatusEvent() {
        // Arrange: create the listener and a mock Status
        NopStatusListener listener = new NopStatusListener();
        Status mockStatus = Mockito.mock(Status.class);

        // Act: invoke the method under test
        listener.addStatusEvent(mockStatus);

        // Assert: the mock Status should have no interactions
        Mockito.verifyNoInteractions(mockStatus);

        // Additional sanity check – the listener is still a NopStatusListener
        assertTrue(listener instanceof NopStatusListener);
    }
}
