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
        // 1) A StatusUtil that contains an ERROR status.
        // ------------------------------------------------------------
        ContextBase ctxWithError = new ContextBase();
        StatusUtil utilWithError = new StatusUtil(ctxWithError);
        utilWithError.add(new ErrorStatus("error occurred", this));

        // The highest level for any reasonable threshold (e.g. Long.MAX_VALUE)
        // must be ERROR, therefore isErrorFree should return false.
        assertFalse("StatusUtil should report not error‑free when an ERROR is present",
                utilWithError.isErrorFree(Long.MAX_VALUE));

        // If we use a threshold that is earlier than any status timestamp
        // (e.g. 0), the error is ignored and the method should report true.
        assertTrue("StatusUtil should be error‑free for a threshold before any status",
                utilWithError.isErrorFree(0L));

        // ------------------------------------------------------------
        // 2) A StatusUtil that contains only WARN/INFO statuses.
        // ------------------------------------------------------------
        ContextBase ctxNoError = new ContextBase();
        StatusUtil utilNoError = new StatusUtil(ctxNoError);
        utilNoError.add(new WarnStatus("a warning", this));
        utilNoError.add(new InfoStatus("some info", this));

        // No ERROR present, so even with the largest threshold it must be true.
        assertTrue("StatusUtil without ERROR should be error‑free",
                utilNoError.isErrorFree(Long.MAX_VALUE));

        // Also true for a zero threshold (no statuses are earlier than 0).
        assertTrue("StatusUtil without ERROR should be error‑free for threshold 0",
                utilNoError.isErrorFree(0L));
    }
}
