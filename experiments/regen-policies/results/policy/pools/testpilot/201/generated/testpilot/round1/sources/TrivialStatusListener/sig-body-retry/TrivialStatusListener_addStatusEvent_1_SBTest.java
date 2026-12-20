package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Tests for {@link TrivialStatusListener#addStatusEvent(Status)}.
 */
public class TrivialStatusListener_addStatusEvent_1_SBTest {

    /**
     * Utility method that uses reflection to obtain the internal {@code statusList}
     * from a {@link TrivialStatusListener} instance.
     *
     * @param listener the listener whose list we want to inspect
     * @return the internal {@code List<Status>}
     * @throws Exception if the reflective access fails
     */
    @SuppressWarnings("unchecked")
    private List<Status> getInternalStatusList(TrivialStatusListener listener) throws Exception {
        Field field = TrivialStatusListener.class.getDeclaredField("statusList");
        field.setAccessible(true);
        return (List<Status>) field.get(listener);
    }

    @Test
    public void testAddStatusEvent() throws Exception {
        // Arrange
        TrivialStatusListener listener = new TrivialStatusListener();
        Status mockStatus = Mockito.mock(Status.class);

        // Act & Assert – listener not started, status must NOT be recorded
        listener.addStatusEvent(mockStatus);
        List<Status> statusListBeforeStart = getInternalStatusList(listener);
        assertTrue("Status list should be empty when listener is not started",
                statusListBeforeStart.isEmpty());

        // Start the listener
        listener.start();
        assertTrue("Listener should report as started after start()", listener.isStarted());

        // Act – add a status now that the listener is started
        listener.addStatusEvent(mockStatus);

        // Assert – the status should be recorded
        List<Status> statusListAfterStart = getInternalStatusList(listener);
        assertEquals("Status list should contain exactly one element after adding", 1,
                statusListAfterStart.size());
        assertSame("The recorded status should be the same instance that was added",
                mockStatus, statusListAfterStart.get(0));
    }
}
