package ch.qos.logback.core.rolling;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.RollingFileAppender;
import org.junit.Test;

import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_getActiveFileName_4_SDTest {

    /**
     * Helper that creates a minimal {@link RollingFileAppender} and wires it to the supplied
     * {@link FixedWindowRollingPolicy}. This satisfies the policy's requirement for a non‑null
     * parent (the appender) and prevents the NPE that occurs when {@code start()} tries to
     * call {@code parent.isPrudent()}.
     */
    private static RollingFileAppender<ILoggingEvent> createAppender(FixedWindowRollingPolicy policy,
                                                                    String fileNamePattern) {
        RollingFileAppender<ILoggingEvent> appender = new RollingFileAppender<>();
        appender.setContext(new ContextBase());
        // a dummy file name – it is not used by the test but required by the appender
        appender.setFile("logs/dummy.log");
        appender.setRollingPolicy(policy);
        // the policy must know its parent
        policy.setParent(appender);
        // configure the pattern that the policy will use
        policy.setFileNamePattern(fileNamePattern);
        // start both components in the correct order
        policy.start();
        appender.start();
        return appender;
    }

    @Test
    public void testGetActiveFileName() {
        // ----- case 1 : pattern with compression suffix -----
        FixedWindowRollingPolicy policyWithCompression = new FixedWindowRollingPolicy();
        policyWithCompression.setContext(new ContextBase());

        // pattern includes a compression suffix (.gz). The active file must be the un‑compressed name.
        createAppender(policyWithCompression, "logs/app-%i.log.gz");

        String activeWithCompression = policyWithCompression.getActiveFileName();
        // Expected: the %i token is replaced by 0 and the compression suffix is stripped.
        assertEquals("logs/app-0.log", activeWithCompression);

        policyWithCompression.stop();

        // ----- case 2 : pattern without compression suffix -----
        FixedWindowRollingPolicy policyWithoutCompression = new FixedWindowRollingPolicy();
        policyWithoutCompression.setContext(new ContextBase());

        // pattern without a compression suffix.
        createAppender(policyWithoutCompression, "logs/app-%i.log");

        String activeWithoutCompression = policyWithoutCompression.getActiveFileName();
        // Expected: %i token replaced by 0, no suffix to strip.
        assertEquals("logs/app-0.log", activeWithoutCompression);

        policyWithoutCompression.stop();
    }
}
