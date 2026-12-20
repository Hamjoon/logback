package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.FileAppender;
import org.junit.Test;

import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_getActiveFileName_4_SDTest {

    /**
     * Helper that creates a minimal {@link FileAppender} to be used as the
     * parent of the {@link FixedWindowRollingPolicy}. The appender is started
     * and attached to the policy before the policy itself is started. This
     * prevents the NPE that occurs when the policy tries to query the parent
     * (e.g., {@code parent.isPrudent()}).
     */
    private static FileAppender<Object> createParentAppender(String fileName) {
        FileAppender<Object> parent = new FileAppender<>();
        parent.setContext(new ContextBase());
        parent.setFile(fileName);
        parent.start();
        return parent;
    }

    @Test
    public void testGetActiveFileName() {
        // ----- scenario 1 : pattern without compression suffix -----
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
        policy.setContext(new ContextBase());

        // attach a dummy parent appender to avoid NPE inside the policy
        policy.setParent(createParentAppender("mylog.log"));
        policy.setFileNamePattern("mylog.%i.log");   // %i is the rolling index token
        policy.start();

        // The active file should be the pattern with the %i token removed
        // and without any compression suffix.
        assertEquals("mylog.log", policy.getActiveFileName());

        // ----- scenario 2 : pattern with a compression suffix (e.g., .gz) -----
        FixedWindowRollingPolicy policyWithCompression = new FixedWindowRollingPolicy();
        policyWithCompression.setContext(new ContextBase());

        // attach another dummy parent appender
        policyWithCompression.setParent(createParentAppender("mylog.log"));
        policyWithCompression.setFileNamePattern("mylog.%i.log.gz");
        policyWithCompression.start();

        // The compression suffix must be stripped as well.
        assertEquals("mylog.log", policyWithCompression.getActiveFileName());
    }
}
