package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.List;

/**
 * Test for {@link SaxEventRecorder#addWarn(String, Throwable)}.
 */
public class SaxEventRecorder_addWarn_22_SBTest {

    @Test
    public void testAddWarn() {
        // Arrange: create a context and a recorder that uses it
        Context context = new ContextBase();
        // SaxEventRecorder has a constructor that takes a Context (and optionally an ElementPath)
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        String warningMessage = "test warning";
        Throwable cause = new RuntimeException("test exception");

        // Act: invoke the method under test
        recorder.addWarn(warningMessage, cause);

        // Assert: a single WARN status should have been recorded with the correct message and throwable
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        assertEquals("Exactly one status should be recorded", 1, statusList.size());

        Status status = statusList.get(0);
        assertEquals("The status level must be WARN", Status.WARN, status.getLevel());
        assertThat("The status message must contain the warning text", status.getMessage(),
                Matchers.containsString(warningMessage));
        assertSame("The throwable attached to the status must be the one supplied", cause,
                status.getThrowable());
    }
}
