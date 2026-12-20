package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import java.util.Date;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusUtil_isErrorFree_10_SBTest {

    @Test
    public void testIsErrorFree() {
        // Arrange: create a context and a StatusUtil instance
        Context context = new ContextBase();
        StatusUtil statusUtil = new StatusUtil(context);

        // Create timestamps
        long now = System.currentTimeMillis();
        long earlier = now - 1000L;   // 1 second before 'now'
        long later   = now + 1L;      // just after 'now'

        // Add an INFO status that occurred earlier
        InfoStatus infoStatus = new InfoStatus("info message", context);
        infoStatus.setDate(new Date(earlier));
        context.getStatusManager().add(infoStatus);

        // Add an ERROR status that occurred at 'now'
        ErrorStatus errorStatus = new ErrorStatus("error message", context);
        errorStatus.setDate(new Date(now));
        context.getStatusManager().add(errorStatus);

        // Act & Assert:
        // Threshold before the error -> should NOT be error‑free
        assertFalse("Expected error presence when threshold is before the error status",
                statusUtil.isErrorFree(earlier));

        // Threshold after the error -> should be error‑free (no statuses after threshold)
        assertTrue("Expected no error when threshold is after the error status",
                statusUtil.isErrorFree(later));
    }
}
