package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_getActiveFileName_4_SDTest {

    @Test
    public void testGetActiveFileName() {
        // ----- case 1 : pattern with compression suffix -----
        FixedWindowRollingPolicy policyWithCompression = new FixedWindowRollingPolicy();
        policyWithCompression.setContext(new ContextBase());
        // pattern includes a compression suffix (.gz). The active file must be the un‑compressed name.
        policyWithCompression.setFileNamePattern("logs/app-%i.log.gz");
        policyWithCompression.start();

        String activeWithCompression = policyWithCompression.getActiveFileName();
        // Expected: the %i token is replaced by 0 and the compression suffix is stripped.
        assertEquals("logs/app-0.log", activeWithCompression);

        policyWithCompression.stop();

        // ----- case 2 : pattern without compression suffix -----
        FixedWindowRollingPolicy policyWithoutCompression = new FixedWindowRollingPolicy();
        policyWithoutCompression.setContext(new ContextBase());
        policyWithoutCompression.setFileNamePattern("logs/app-%i.log");
        policyWithoutCompression.start();

        String activeWithoutCompression = policyWithoutCompression.getActiveFileName();
        // Expected: %i token replaced by 0, no suffix to strip.
        assertEquals("logs/app-0.log", activeWithoutCompression);

        policyWithoutCompression.stop();
    }
}
