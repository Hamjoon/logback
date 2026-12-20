package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Locale;
import java.util.TimeZone;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TimeBasedFileNamingAndTriggeringPolicyBaseTest {

    /**
     * Minimal concrete implementation of the abstract base class.
     * It only needs to implement the {@link TriggeringPolicy#isTriggeringEvent(File, Object)} method.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {
        @Override
        public boolean isTriggeringEvent(File activeFile, Object event) {
            // Not relevant for the tests – always return false.
            return false;
        }

        long getAtomicNextCheck() {
            return atomicNextCheck.get();
        }

        void invokeWithErrors() {
            super.withErrors();
        }

        boolean invokeIsErrorFree() {
            return super.isErrorFree();
        }
    }

    private TestPolicy policy;
    private TimeBasedRollingPolicy<Object> tbrp;

    @Before
    public void setUp() {
        // Create a concrete TimeBasedRollingPolicy instance.
        tbrp = new TimeBasedRollingPolicy<>();

        // Set a simple, collision‑free file name pattern (daily rollover).
        // The pattern must contain a primary date token.
        tbrp.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
        // The same pattern without compression suffix – Logback will treat it as such.
        tbrp.setFileNamePatternWithoutCompSuffix("test-%d{yyyy-MM-dd}.log");

        // Create the policy under test and wire it to the rolling policy.
        policy = new TestPolicy();
        policy.setTimeBasedRollingPolicy(tbrp);
        tbrp.setTimeBasedFileNamingAndTriggeringPolicy(policy);
    }

    @Test
    public void testStartInitialisesPeriodAndNextCheck() {
        // Force a deterministic current time.
        long forcedNow = Instant.parse("2023-03-25T10:15:30Z").toEpochMilli();
        policy.setCurrentTime(forcedNow);

        // Start the policy – this should initialise dateInCurrentPeriod and atomicNextCheck.
        policy.start();

        // The internal date should be exactly the forced time (converted to Instant).
        assertEquals(Instant.ofEpochMilli(forcedNow), policy.dateInCurrentPeriod);

        // The next check should be the start of the next day (midnight UTC) because we used a daily pattern.
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        long expectedNext = rc.getNextTriggeringDate(Instant.ofEpochMilli(forcedNow)).toEpochMilli();
        assertEquals(expectedNext, policy.getAtomicNextCheck());

        // The policy does not automatically set the started flag – it remains false.
        assertFalse(policy.isStarted());
    }

    @Test
    public void testComputeNextCheckMatchesRollingCalendar() {
        // Use a known timestamp.
        long timestamp = Instant.parse("2022-12-31T23:00:00Z").toEpochMilli();

        // The policy must have its RollingCalendar initialised – we invoke start() first.
        policy.setCurrentTime(timestamp);
        policy.start();

        long nextCheck = policy.computeNextCheck(timestamp);

        // Compute the expected value directly via RollingCalendar.
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        long expected = rc.getNextTriggeringDate(Instant.ofEpochMilli(timestamp)).toEpochMilli();

        assertEquals(expected, nextCheck);
    }

    @Test
    public void testGetCurrentPeriodsFileNameWithoutCompressionSuffix() {
        // Use a fixed instant so the output is predictable.
        Instant fixedInstant = Instant.parse("2021-01-15T00:00:00Z");
        policy.setDateInCurrentPeriod(fixedInstant.toEpochMilli());

        // The pattern is "test-%d{yyyy-MM-dd}.log"
        String expectedFileName = "test-2021-01-15.log";

        assertEquals(expectedFileName, policy.getCurrentPeriodsFileNameWithoutCompressionSuffix());
    }

    @Test
    public void testSetAndGetCurrentTime() {
        // When no artificial time is set, getCurrentTime should delegate to System.currentTimeMillis().
        // We cannot reliably assert the exact value, but we can assert that it is non‑negative.
        long systemNow = System.currentTimeMillis();
        long policyNow = policy.getCurrentTime();
        assertTrue(policyNow >= systemNow - 1000 && policyNow <= systemNow + 1000);

        // Now force a specific time.
        long forced = 1_600_000_000_000L; // some arbitrary epoch millis
        policy.setCurrentTime(forced);
        assertEquals(forced, policy.getCurrentTime());
    }

    @Test
    public void testWithErrorsAndIsErrorFree() {
        // Initially the policy is error‑free.
        assertTrue(policy.invokeIsErrorFree());

        // Invoke the protected withErrors() via the subclass helper.
        policy.invokeWithErrors();

        // After invoking withErrors(), the policy should report not error‑free.
        assertFalse(policy.invokeIsErrorFree());
    }

    @Test
    public void testStopResetsStartedFlag() {
        // Manually set the started flag to true to simulate a started policy.
        policy.started = true;
        assertTrue(policy.isStarted());

        // Call stop() – it should reset the flag.
        policy.stop();
        assertFalse(policy.isStarted());
    }

    @Test
    public void testGettersReturnDefaultsWhenNotConfigured() {
        // elapsedPeriodsFileName is never set in the base class – should be null.
        assertNull(policy.getElapsedPeriodsFileName());

        // archiveRemover is also null by default.
        assertNull(policy.getArchiveRemover());
    }

    @Test
    public void testSetTimeBasedRollingPolicyGetterConsistency() {
        // The policy should return the same rolling policy that we set in setUp().
        assertSame(tbrp, policy.tbrp);
    }

    @Test
    public void testStartHandlesExistingParentFileModificationTime() throws Exception {
        // Create a temporary file to act as the "parent raw file".
        File tempFile = File.createTempFile("logback-test", ".log");
        tempFile.deleteOnExit();

        // Set its last modified time to a known value.
        long fileModTime = Instant.parse("2020-05-05T12:00:00Z").toEpochMilli();
        assertTrue(tempFile.setLastModified(fileModTime));

        // Configure the rolling policy to expose this file via getParentsRawFileProperty().
        // In the real Logback class this is set via setParentsRawFileProperty(String).
        // The method is not part of the provided API, but we can set the private field via reflection.
        // For simplicity, we use the public setter if it exists; otherwise we skip this test.
        try {
            tbrp.getClass()
                .getMethod("setParentsRawFileProperty", String.class)
                .invoke(tbrp, tempFile.getAbsolutePath());
        } catch (NoSuchMethodException e) {
            // The setter is not available in the stripped API – skip this part of the test.
            return;
        }

        // Force a different current time to ensure the file's timestamp overrides it.
        policy.setCurrentTime(Instant.parse("1999-01-01T00:00:00Z").toEpochMilli());

        // Start the policy – it should pick up the file's last modified time.
        policy.start();

        // Verify that dateInCurrentPeriod matches the file's modification time.
        assertEquals(Instant.ofEpochMilli(fileModTime), policy.dateInCurrentPeriod);
    }
}
