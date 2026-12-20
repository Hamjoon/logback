package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class TrivialStatusListener_addStatusEvent_1_STest {

    @Test
    public void testAddStatusEvent() {
        // Arrange: create the listener and a mock Status
        TrivialStatusListener listener = new TrivialStatusListener();
        assertTrue("Listener should start with an empty status list", listener.getStatusList().isEmpty());

        Status mockStatus = Mockito.mock(Status.class);

        // Act: add the mock status
        listener.addStatusEvent(mockStatus);

        // Assert: the status list now contains exactly the added status
        List<Status> statusList = listener.getStatusList();
        assertEquals("Status list should contain exactly one element after addStatusEvent", 1, statusList.size());
        assertSame("The stored status should be the same instance that was added", mockStatus, statusList.get(0));
    }
}
