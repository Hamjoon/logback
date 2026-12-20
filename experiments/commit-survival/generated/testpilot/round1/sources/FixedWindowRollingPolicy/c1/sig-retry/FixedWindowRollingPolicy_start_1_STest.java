package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_start_1_STest {

    @Test
    public void testStart() {
        // ---------- successful start ----------
        ContextBase ctx = new ContextBase();
        FixedWindowRollingPolicy goodPolicy = new FixedWindowRollingPolicy();
        goodPolicy.setContext(ctx);
        // a valid pattern containing an integer token (%i) and no compression suffix
        goodPolicy.setFileNamePattern("logs/app-%i.log");
        goodPolicy.setMinIndex(1);
        goodPolicy.setMaxIndex(5);
        goodPolicy.start();

        // the policy should be started and its internal state correctly initialised
        assertTrue("Policy should have started with a valid pattern", goodPolicy.isStarted());
        assertEquals("Compression mode should be NONE for a non‑compressed pattern",
                CompressionMode.NONE, goodPolicy.getCompressionMode());
        assertEquals("File name pattern string should be stored unchanged",
                "logs/app-%i.log", goodPolicy.getFileNamePattern().getPatternString());

        // ---------- failure start (missing file name pattern) ----------
        FixedWindowRollingPolicy badPolicy = new FixedWindowRollingPolicy();
        badPolicy.setContext(ctx);
        // deliberately do NOT set a file name pattern
        badPolicy.setMinIndex(1);
        badPolicy.setMaxIndex(5);
        badPolicy.start();

        // the policy must not be started because the pattern is missing
        assertFalse("Policy should NOT start when fileNamePattern is not set", badPolicy.isStarted());

        // ---------- failure start (invalid index range) ----------
        FixedWindowRollingPolicy badIndexPolicy = new FixedWindowRollingPolicy();
        badIndexPolicy.setContext(ctx);
        badIndexPolicy.setFileNamePattern("logs/app-%i.log");
        // set an illegal index range (max <= min)
        badIndexPolicy.setMinIndex(5);
        badIndexPolicy.setMaxIndex(3);
        badIndexPolicy.start();

        // the policy must not be started because the index range is invalid
        assertFalse("Policy should NOT start when maxIndex <= minIndex", badIndexPolicy.isStarted());
    }
}
