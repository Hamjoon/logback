package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.nio.file.Files;

/**
 * Tests for {@link DefaultTimeBasedFileNamingAndTriggeringPolicy#isTriggeringEvent(File, Object)}.
 */
public class DefaultTimeBasedFileNamingAndTriggeringPolicy_isTriggeringEvent_2_STest {

    @Test
    public void testIsTriggeringEvent() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare the policy
        // -----------------------------------------------------------------
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy =
                new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        policy.setContext(new ContextBase());
        // a simple daily pattern – the exact pattern is not important for the test
        policy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
        policy.start();

        // -----------------------------------------------------------------
        // 2. Create a temporary file that will act as the active log file
        // -----------------------------------------------------------------
        File activeFile = Files.createTempFile("logback-test", ".log").toFile();
        activeFile.deleteOnExit();

        // -----------------------------------------------------------------
        // 3. Scenario 1 – the file is extremely old (epoch). The policy must
        //    decide that a rollover is required.
        // -----------------------------------------------------------------
        activeFile.setLastModified(0L); // Jan 1, 1970 UTC
        boolean firstTrigger = policy.isTriggeringEvent(activeFile, new Object());
        assertTrue("Policy should trigger when the active file is older than the current period",
                firstTrigger);

        // -----------------------------------------------------------------
        // 4. Scenario 2 – after the first trigger the policy updates its internal
        //    nextCheck timestamp. If we now make the file look fresh, it must
        //    *not* trigger again.
        // -----------------------------------------------------------------
        activeFile.setLastModified(System.currentTimeMillis());
        boolean secondTrigger = policy.isTriggeringEvent(activeFile, new Object());
        assertFalse("Policy should not trigger for a file whose lastModified is within the current period",
                secondTrigger);
    }
}
