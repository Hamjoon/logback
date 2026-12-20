package ch.qos.logback.core.status;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;

import static org.junit.Assert.*;

public class StatusUtil_isErrorFree_10_STest {

    @Test
    public void testIsErrorFree() {
        // ------------------------------------------------------------
        // 1. Context with only INFO status → should be error‑free
        // ------------------------------------------------------------
        ContextBase ctxInfoOnly = new ContextBase();
        ctxInfoOnly.getStatusManager().add(new InfoStatus("just info", this));

        StatusUtil utilInfoOnly = new StatusUtil(ctxInfoOnly);
        // No error (ERROR level = 2) present → true
        assertTrue("Context with only INFO should be error‑free",
                utilInfoOnly.isErrorFree(ch.qos.logback.core.status.Status.ERROR));

        // ------------------------------------------------------------
        // 2. Context with WARN and INFO → still error‑free
        // ------------------------------------------------------------
        ContextBase ctxWarnInfo = new ContextBase();
        ctxWarnInfo.getStatusManager().add(new InfoStatus("info", this));
        ctxWarnInfo.getStatusManager().add(new WarnStatus("warn", this));

        StatusUtil utilWarnInfo = new StatusUtil(ctxWarnInfo);
        assertTrue("Context with WARN but no ERROR should be error‑free",
                utilWarnInfo.isErrorFree(ch.qos.logback.core.status.Status.ERROR));

        // ------------------------------------------------------------
        // 3. Context with an ERROR status → not error‑free
        // ------------------------------------------------------------
        ContextBase ctxError = new ContextBase();
        ctxError.getStatusManager().add(new InfoStatus("info", this));
        ctxError.getStatusManager().add(new ErrorStatus("error", this));

        StatusUtil utilError = new StatusUtil(ctxError);
        assertFalse("Context containing an ERROR should not be error‑free",
                utilError.isErrorFree(ch.qos.logback.core.status.Status.ERROR));

        // ------------------------------------------------------------
        // 4. Verify that a higher threshold (e.g., WARN) still reports
        //    error‑free when only INFO is present.
        // ------------------------------------------------------------
        assertTrue("INFO‑only context should be error‑free for WARN threshold",
                utilInfoOnly.isErrorFree(ch.qos.logback.core.status.Status.WARN));
    }
}
