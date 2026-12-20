package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventRecorder_addWarn_21_STest {

    @Test
    public void testAddWarn() {
        // Arrange: create a recorder with a real context (the constructor already sets the context)
        ContextBase context = new ContextBase();
        SaxEventRecorder recorder = new SaxEventRecorder(context); // use the proper constructor

        // Ensure the status list is empty before the test
        StatusManager sm = context.getStatusManager();

        // Act: add a warning message
        String warningMessage = "Test warning message";
        recorder.addWarn(warningMessage);

        // Assert: the status manager should contain exactly one WARN status with the given message
        List<Status> statusList = sm.getCopyOfStatusList();
        assertEquals("Exactly one status should have been recorded", 1, statusList.size());

        Status recordedStatus = statusList.get(0);
        assertEquals("The recorded status should be a WARN level", Status.WARN, recordedStatus.getLevel());
        assertTrue("The recorded message should contain the warning text",
                recordedStatus.getMessage().contains(warningMessage));
        assertSame("The origin of the status should be the recorder instance", recorder, recordedStatus.getOrigin());
    }
}
