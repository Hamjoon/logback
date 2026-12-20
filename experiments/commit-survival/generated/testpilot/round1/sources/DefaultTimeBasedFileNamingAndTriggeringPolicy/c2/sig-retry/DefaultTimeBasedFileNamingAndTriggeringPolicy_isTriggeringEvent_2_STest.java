package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests for {@link DefaultTimeBasedFileNamingAndTriggeringPolicy#isTriggeringEvent(File, Object)}.
 * The test manipulates the internal {@code nextCheck} field to simulate
 * both a past and a future rollover time.
 *
 * The original test failed because the {@code TimeBasedRollingPolicy} (tbrp)
 * required by {@code DefaultTimeBasedFileNamingAndTriggeringPolicy} was never
 * initialised, leading to a {@code NullPointerException}.  This fixed version
 * creates a minimal {@code TimeBasedRollingPolicy}, configures it with a
 * dummy file‑name pattern, wires it into the policy and starts both objects
 * before exercising {@code isTriggeringEvent}.
 */
public class DefaultTimeBasedFileNamingAndTriggeringPolicy_isTriggeringEvent_2_STest {

    @Test
    public void testIsTriggeringEvent() throws Exception {
        // --------------------------------------------------------------------
        // 1) Set‑up a temporary active log file.
        // --------------------------------------------------------------------
        File activeFile = File.createTempFile("logback-test", ".log");
        activeFile.deleteOnExit();

        // --------------------------------------------------------------------
        // 2) Create a minimal TimeBasedRollingPolicy (tbrp) – this is required
        //    because the policy under test expects a non‑null tbrp with a
        //    fileNamePattern.
        // --------------------------------------------------------------------
        ContextBase context = new ContextBase();

        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<Object> tbrp = new TimeBasedRollingPolicy<>();
        tbrp.setContext(context);
        // a simple pattern – the actual value is irrelevant for this test
        tbrp.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
        // the parent appender is not used by the logic we test, but the
        // rolling policy validates that it is non‑null when started.
        tbrp.setParent(new ch.qos.logback.core.FileAppender<>());
        tbrp.start();

        // --------------------------------------------------------------------
        // 3) Instantiate the policy under test and wire the tbrp into it.
        // --------------------------------------------------------------------
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy =
                new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        policy.setTimeBasedRollingPolicy(tbrp);
        policy.start();

        // --------------------------------------------------------------------
        // 4) Access the protected "nextCheck" field via reflection.
        // --------------------------------------------------------------------
        Field nextCheckField = DefaultTimeBasedFileNamingAndTriggeringPolicy.class
                .getSuperclass()
                .getDeclaredField("nextCheck");
        nextCheckField.setAccessible(true);

        // --------------------------------------------------------------------
        // 5) Simulate a past rollover time – isTriggeringEvent should return true.
        // --------------------------------------------------------------------
        long past = System.currentTimeMillis() - 10_000L; // 10 seconds ago
        nextCheckField.setLong(policy, past);

        boolean triggeredPast = policy.isTriggeringEvent(activeFile, null);
        assertTrue("Expected triggering when nextCheck is in the past", triggeredPast);

        // --------------------------------------------------------------------
        // 6) Simulate a future rollover time – isTriggeringEvent should return false.
        // --------------------------------------------------------------------
        long future = System.currentTimeMillis() + 10_000L; // 10 seconds ahead
        nextCheckField.setLong(policy, future);

        boolean triggeredFuture = policy.isTriggeringEvent(activeFile, null);
        assertFalse("Expected no triggering when nextCheck is in the future", triggeredFuture);
    }
}
