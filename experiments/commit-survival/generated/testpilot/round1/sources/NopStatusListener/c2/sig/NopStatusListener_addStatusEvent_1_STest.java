package ch.qos.logback.core.status;

import ch.qos.logback.core.status.NopStatusListener;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class NopStatusListener_addStatusEvent_1_STest {

    @Test
    public void testAddStatusEvent() {
        // Arrange: create the listener and a mock Status
        NopStatusListener listener = new NopStatusListener();
        Status mockStatus = mock(Status.class);

        // Act: invoke the method under test
        listener.addStatusEvent(mockStatus);

        // Assert: the listener should not interact with the Status instance
        // (i.e., it is a no‑op implementation)
        verifyNoInteractions(mockStatus);

        // Additionally, calling the method repeatedly must not throw
        // and must continue to be a no‑op.
        listener.addStatusEvent(mockStatus);
        listener.addStatusEvent(mockStatus);
        verifyNoMoreInteractions(mockStatus);
    }
}
