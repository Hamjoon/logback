package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code start()} method of {@link SizeAndTimeBasedRollingPolicy}.
 * The test configures the mandatory properties (maxFileSize, totalSizeCap and
 * fileNamePattern) and verifies that the policy starts successfully,
 * that the internal triggering policy is a {@link SizeAndTimeBasedFNATP}
 * instance and that the policy reports itself as started.
 *
 * The original failure was caused by a {@code NullPointerException}
 * because the rolling policy expects a parent {@link FileAppender}
 * (it accesses {@code parent.rawFileProperty()} during start).  The test
 * now creates a minimal {@code FileAppender}, wires it to the policy,
 * and provides a dummy file name so that the policy can initialise
 * correctly.
 */
public class SizeAndTimeBasedRollingPolicy_start_1_SBTest {

    @Test
    public void testStart() {
        // ----- 1. Create a minimal FileAppender (the required parent) -----
        FileAppender<Object> dummyAppender = new FileAppender<>();
        dummyAppender.setContext(new ContextBase());
        // a dummy file name is required for the rolling policy to resolve the
        // active log file location; the file does not need to exist on disk.
        dummyAppender.setFile("dummy.log");
        dummyAppender.start(); // start the appender so that its internal state is ready

        // ----- 2. Create the rolling policy and wire the parent appender -----
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();
        policy.setContext(dummyAppender.getContext());
        policy.setParent(dummyAppender); // <-- crucial for avoiding NPE

        // ----- 3. Mandatory configuration: file name pattern, max file size and total size cap -----
        policy.setFileNamePattern("test-%d{yyyy-MM-dd}.%i.log");
        policy.setMaxFileSize(FileSize.valueOf("10MB"));
        policy.setTotalSizeCap(FileSize.valueOf("100MB"));

        // ----- 4. Invoke the method under test -----
        policy.start();

        // ----- 5. Assertions -------------------------------------------------
        // The policy should be started (i.e. super.start() was executed).
        assertTrue("Policy should be started", policy.isStarted());

        // The triggering policy must be an instance of SizeAndTimeBasedFNATP.
        assertThat(policy.getTimeBasedFileNamingAndTriggeringPolicy(),
                Matchers.instanceOf(SizeAndTimeBasedFNATP.class));

        // The info message about the max file size should have been logged.
        // We inspect the status manager attached to the context.
        boolean infoFound = policy.getContext().getStatusManager()
                .getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s.getMessage().contains("Archive files will be limited to [10MB] each."));
        assertTrue("Expected info message about maxFileSize not found", infoFound);
    }
}
