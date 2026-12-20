package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_start_1_STest {

    @Test
    public void testStart() {
        // ---------- successful start ----------
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
        policy.setContext(new ContextBase());
        // a valid pattern containing the %i token
        policy.setFileNamePattern("target/test.%i.log");
        policy.setMaxIndex(7);

        boolean started = policy.start();

        // the policy should have started successfully
        assertTrue("Policy should start when a valid fileNamePattern is supplied", started);
        // the internal FileNamePattern must be created
        FileNamePattern fnp = policy.getFileNamePattern();
        assertNotNull("FileNamePattern should be non‑null after start()", fnp);
        // the maxIndex we set must be retained
        assertEquals("Max index should be the value supplied via setMaxIndex()", 7, policy.getMaxIndex());
        // compression mode should be NONE because the pattern does not contain a compression suffix
        assertEquals("Compression mode should be NONE for a plain pattern",
                CompressionMode.NONE, policy.getCompressionMode());

        // ---------- failure start (missing pattern) ----------
        FixedWindowRollingPolicy badPolicy = new FixedWindowRollingPolicy();
        badPolicy.setContext(new ContextBase());
        // deliberately do NOT set a fileNamePattern
        badPolicy.setMaxIndex(3);

        boolean badStarted = badPolicy.start();

        // the policy must refuse to start without a pattern
        assertFalse("Policy should not start when fileNamePattern is not set", badStarted);
        // after a failed start the internal pattern should stay null
        assertNull("FileNamePattern must remain null after a failed start", badPolicy.getFileNamePattern());
    }
}
