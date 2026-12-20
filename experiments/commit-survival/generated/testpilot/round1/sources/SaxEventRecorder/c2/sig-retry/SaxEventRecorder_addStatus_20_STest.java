package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test class for {@link SaxEventRecorder#addStatus(Status)}.
 *
 * The original test failed because {@link SaxEventRecorder} does not have a
 * no‑arg constructor and does not expose a {@code getStatusList()} method.
 * Instead we construct the recorder with the required {@link Context}
 * argument and obtain the recorded statuses via the {@link StatusManager}
 * that {@code SaxEventRecorder} inherits from {@code ContextAwareBase}.
 */
public class SaxEventRecorder_addStatus_20_STest {

    @Test
    public void testAddStatus() {
        // Arrange: create a recorder with a mock Context (required by the constructor)
        Context mockContext = Mockito.mock(Context.class);
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext);

        // Verify the status list is initially empty
        assertTrue("Status list should be empty before adding",
                recorder.getStatusManager().getCopyOfStatusList().isEmpty());

        // Create a simple status instance
        Status status = new InfoStatus("test message", recorder);

        // Act: add the status to the recorder
        recorder.addStatus(status);

        // Assert: the status list now contains exactly the added status
        assertEquals("Status list should contain exactly one element after addStatus",
                1, recorder.getStatusManager().getCopyOfStatusList().size());

        assertSame("The status stored in the recorder should be the same instance that was added",
                status,
                recorder.getStatusManager().getCopyOfStatusList().get(0));
    }
}
