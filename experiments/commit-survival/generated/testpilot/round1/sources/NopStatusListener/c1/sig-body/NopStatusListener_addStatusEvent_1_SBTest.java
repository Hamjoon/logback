// Use this package and copy the imports your test needs.
package ch.qos.logback.core.status;

// ch.qos.logback.core.status.NopStatusListener
// public void addStatusEvent(Status status)
// public void addStatusEvent(Status status) {
//         // nothing to do
//     }
import ch.qos.logback.core.status.NopStatusListener;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class NopStatusListener_addStatusEvent_1_SBTest {

    @Test
    public void testAddStatusEvent() {
        // Arrange: create the listener and a mock Status
        NopStatusListener listener = new NopStatusListener();
        Status mockStatus = Mockito.mock(Status.class);

        // Act: invoke the method under test
        listener.addStatusEvent(mockStatus);

        // Assert: the listener must not interact with the Status instance
        Mockito.verifyNoInteractions(mockStatus);
    }
}
