package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.TrivialStatusListener;   // <-- added import
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link TrivialStatusListener#addStatusEvent(Status)}.
 */
public class TrivialStatusListener_addStatusEvent_1_STest {

    @Test
    public void testAddStatusEvent() {
        // Arrange: create the listener and verify it starts empty
        TrivialStatusListener listener = new TrivialStatusListener();
        assertTrue("Listener should start with an empty status list", listener.getStatusList().isEmpty());

        // Act: add a mocked Status instance
        Status mockStatus = Mockito.mock(Status.class);
        listener.addStatusEvent(mockStatus);

        // Assert: the status list now contains exactly the added status
        List<Status> statusList = listener.getStatusList();
        assertThat("Listener should contain the status that was added", statusList, contains(mockStatus));
    }
}
