package ch.qos.logback.core.status;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;

import static org.junit.Assert.*;

public class StatusUtil_isErrorFree_10_SBTest {

    @Test
    public void testIsErrorFree() {
        // ------------------------------------------------------------
        // 1) A Context that contains an ERROR status.
        // ------------------------------------------------------------
        ContextBase ctxWithError = new ContextBase();
        // add the error status to the context's StatusManager
        ctxWithError.getStatusManager().add(new ErrorStatus("error occurred", this));

        // The highest level for any reasonable threshold (e.g. Long.MAX_VALUE)
        // must be ERROR, therefore isErrorFree should return false.
        assertFalse("StatusUtil should report not error‑free when an ERROR is present",
                StatusUtil.isErrorFree(ctxWithError, Long.MAX_VALUE));

        // If we use a threshold that is earlier than any status timestamp
        // (e.g. 0), the error is ignored and the method should report true.
        assertTrue("StatusUtil should be error‑free for a threshold before any status",
                StatusUtil.isErrorFree(ctxWithError, 0L));

        // ------------------------------------------------------------
        // 2) A Context that contains only WARN/INFO statuses.
        // ------------------------------------------------------------
        ContextBase ctxNoError = new ContextBase();
        // add warning and info statuses to the context's StatusManager
        ctxNoError.getStatusManager().add(new WarnStatus("a warning", this));
        ctxNoError.getStatusManager().add(new InfoStatus("some info", this));

        // No ERROR present, so even with the largest threshold it must be true.
        assertTrue("StatusUtil without ERROR should be error‑free",
                StatusUtil.isErrorFree(ctxNoError, Long.MAX_VALUE));

        // Also true for a zero threshold (no statuses are earlier than 0).
        assertTrue("StatusUtil without ERROR should be error‑free for threshold 0",
                StatusUtil.isErrorFree(ctxNoError, 0L));
    }
}
