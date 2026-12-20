package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusUtil_getHighestLevel_9_STest {

    @Test
    public void testGetHighestLevel() {
        // Arrange: create a context and populate its StatusManager with statuses of
        // different levels (INFO, WARN, ERROR). The timestamps are set automatically
        // at construction time, so using a threshold of 0 will include all of them.
        Context context = new ContextBase();
        context.getStatusManager().add(new InfoStatus("info message", this));
        context.getStatusManager().add(new WarnStatus("warn message", this));
        context.getStatusManager().add(new ErrorStatus("error message", this));

        // Act: ask the StatusUtil for the highest level that occurred after the
        // threshold (0L means “any time”).
        StatusUtil statusUtil = new StatusUtil(context);
        int highestLevel = statusUtil.getHighestLevel(0L);

        // Assert: the highest level among INFO, WARN and ERROR is ERROR.
        assertEquals(Status.ERROR, highestLevel);
    }
}
