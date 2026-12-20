package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;

/**
 * Tests for {@link SizeAndTimeBasedRollingPolicy#start()}.
 */
public class SizeAndTimeBasedRollingPolicy_start_1_STest {

    @Test
    public void testStart() throws Exception {
        // ---------- happy path: all required properties are set ----------
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();
        policy.setContext(new ContextBase());
        policy.setFileNamePattern("test-%d{yyyy-MM-dd}.%i.log");
        policy.setMaxFileSize(FileSize.valueOf("10MB"));

        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();
        fnatp.setContext(policy.getContext());
        // No explicit setParent – the rolling policy will wire it up.
        policy.setTimeBasedFileNamingAndTriggeringPolicy(fnatp);

        policy.start();

        // the policy and its FNATP should be started and the max file size should be retained
        assertTrue("Policy should be started when correctly configured", policy.isStarted());
        assertTrue("FNATP should be started when correctly configured", fnatp.isStarted());

        // Verify that the maxFileSize field was correctly stored (using reflection to avoid
        // visibility issues across Logback versions).
        Field maxFileSizeField = SizeAndTimeBasedRollingPolicy.class.getDeclaredField("maxFileSize");
        maxFileSizeField.setAccessible(true);
        FileSize actualMax = (FileSize) maxFileSizeField.get(policy);
        assertThat("Max file size should be the one that was set",
                actualMax, Matchers.equalTo(FileSize.valueOf("10MB")));

        // ---------- error path: missing maxFileSize ----------
        SizeAndTimeBasedRollingPolicy<Object> badPolicy = new SizeAndTimeBasedRollingPolicy<>();
        badPolicy.setContext(new ContextBase());
        badPolicy.setFileNamePattern("test-%d{yyyy-MM-dd}.%i.log");
        // intentionally do NOT set maxFileSize

        SizeAndTimeBasedFNATP<Object> badFnatp = new SizeAndTimeBasedFNATP<>();
        badFnatp.setContext(badPolicy.getContext());
        badPolicy.setTimeBasedFileNamingAndTriggeringPolicy(badFnatp);

        badPolicy.start();

        // without a maxFileSize the policy must not start
        assertFalse("Policy should NOT be started when maxFileSize is missing", badPolicy.isStarted());
        // the FNATP should also remain not started
        assertFalse("FNATP should NOT be started when parent policy fails to start", badFnatp.isStarted());
    }
}
