package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test class for {@link SaxEventRecorder#addStatus(Status)}.
 */
public class SaxEventRecorder_addStatus_20_STest {

    @Test
    public void testAddStatus() {
        // Arrange: create a recorder and attach a mock context (required for ContextAwareImpl)
        SaxEventRecorder recorder = new SaxEventRecorder();
        Context mockContext = Mockito.mock(Context.class);
        recorder.setContext(mockContext);

        // Verify the status list is initially empty
        assertTrue("Status list should be empty before adding", recorder.getStatusList().isEmpty());

        // Create a simple status instance
        Status status = new InfoStatus("test message", recorder);

        // Act: add the status to the recorder
        recorder.addStatus(status);

        // Assert: the status list now contains exactly the added status
        assertEquals("Status list should contain exactly one element after addStatus", 1, recorder.getStatusList().size());
        assertSame("The status stored in the recorder should be the same instance that was added", status,
                recorder.getStatusList().get(0));
    }
}
