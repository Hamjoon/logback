package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_getActiveFileName_4_SDTest {

    @Test
    public void testGetActiveFileName() {
        // ----- scenario 1 : pattern without compression suffix -----
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
        policy.setContext(new ContextBase());
        policy.setFileNamePattern("mylog.%i.log");   // %i is the rolling index token
        policy.start();

        // The active file should be the pattern with the %i token removed
        // and without any compression suffix.
        assertEquals("mylog.log", policy.getActiveFileName());

        // ----- scenario 2 : pattern with a compression suffix (e.g., .gz) -----
        FixedWindowRollingPolicy policyWithCompression = new FixedWindowRollingPolicy();
        policyWithCompression.setContext(new ContextBase());
        policyWithCompression.setFileNamePattern("mylog.%i.log.gz");
        policyWithCompression.start();

        // The compression suffix must be stripped as well.
        assertEquals("mylog.log", policyWithCompression.getActiveFileName());
    }
}
