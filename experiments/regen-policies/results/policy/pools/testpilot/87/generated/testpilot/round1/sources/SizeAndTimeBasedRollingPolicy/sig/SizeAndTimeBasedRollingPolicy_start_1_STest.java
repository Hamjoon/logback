package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy;
import ch.qos.logback.core.rolling.SizeAndTimeBasedFNATP;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SizeAndTimeBasedRollingPolicy#start()}.
 */
public class SizeAndTimeBasedRollingPolicy_start_1_STest {

    @Test
    public void testStart() {
        // ---------- happy path: all required properties are set ----------
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();
        policy.setContext(new ContextBase());
        policy.setFileNamePattern("test-%d{yyyy-MM-dd}.%i.log");
        policy.setMaxFileSize(FileSize.valueOf("10MB"));

        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();
        fnatp.setContext(policy.getContext());
        fnatp.setParent(policy);
        policy.setTimeBasedFileNamingAndTriggeringPolicy(fnatp);

        policy.start();

        // the policy and its FNATP should be started and the max file size should be retained
        assertTrue("Policy should be started when correctly configured", policy.isStarted());
        assertTrue("FNATP should be started when correctly configured", fnatp.isStarted());
        assertThat("Max file size should be the one that was set",
                policy.getMaxFileSize(), Matchers.equalTo(FileSize.valueOf("10MB")));

        // ---------- error path: missing maxFileSize ----------
        SizeAndTimeBasedRollingPolicy<Object> badPolicy = new SizeAndTimeBasedRollingPolicy<>();
        badPolicy.setContext(new ContextBase());
        badPolicy.setFileNamePattern("test-%d{yyyy-MM-dd}.%i.log");
        // intentionally do NOT set maxFileSize

        SizeAndTimeBasedFNATP<Object> badFnatp = new SizeAndTimeBasedFNATP<>();
        badFnatp.setContext(badPolicy.getContext());
        badFnatp.setParent(badPolicy);
        badPolicy.setTimeBasedFileNamingAndTriggeringPolicy(badFnatp);

        badPolicy.start();

        // without a maxFileSize the policy must not start
        assertFalse("Policy should NOT be started when maxFileSize is missing", badPolicy.isStarted());
        // the FNATP should also remain not started
        assertFalse("FNATP should NOT be started when parent policy fails to start", badFnatp.isStarted());
    }
}
