package ch.qos.logback.core.rolling;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.util.FileSize;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;

import java.time.Instant;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBaseTest {

    /**
     * Minimal concrete implementation of the abstract base class.
     * The {@code isTriggeringEvent} method is not relevant for the
     * behaviour we want to test, so it simply returns {@code false}.
     */
    static class SimplePolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {
        @Override
        public boolean isTriggeringEvent(java.io.File activeFile, Object event) {
            return false;
        }
    }

    /**
     * Helper method to create a {@link RollingCalendar} that uses a simple
     * daily pattern (\"yyyy-MM-dd\"). This pattern is collision‑free,
     * which allows us to test the normal flow of {@code computeNextCheck}.
     */
    private RollingCalendar createDailyRollingCalendar() {
        // The pattern \"yyyy-MM-dd\" is the default daily pattern used by Logback.
        // No explicit time‑zone is provided – the default constructor is sufficient.
        return new RollingCalendar("yyyy-MM-dd");
    }

    @Test
    public void testIsStartedAndStop() {
        SimplePolicy policy = new SimplePolicy();
        // By default the policy is not started.
        assertFalse(policy.isStarted());

        // Manually flip the flag to simulate a started state.
        // (The flag is protected, so we use reflection to modify it.)
        try {
            java.lang.reflect.Field f = TimeBasedFileNamingAndTriggeringPolicyBase.class
                    .getDeclaredField("started");
            f.setAccessible(true);
            f.set(policy, true);
        } catch (Exception e) {
            fail("Unable to set started flag via reflection: " + e);
        }

        assertTrue(policy.isStarted());

        // Calling stop() must reset the flag.
        policy.stop();
        assertFalse(policy.isStarted());
    }

    @Test
    public void testSetAndGetCurrentTime_Artificial() {
        SimplePolicy policy = new SimplePolicy();

        // Without setting an artificial time the method should return the system time.
        long systemNow = System.currentTimeMillis();
        long policyNow = policy.getCurrentTime();
        assertTrue(Math.abs(policyNow - systemNow) < 2000); // allow 2 seconds drift

        // Set an artificial time and verify that getCurrentTime returns it.
        long artificial = 1_600_000_000_000L; // a fixed epoch milli value
        policy.setCurrentTime(artificial);
        assertEquals(artificial, policy.getCurrentTime());

        // Reset to default (negative) and verify that we fall back to system time again.
        policy.setCurrentTime(-1);
        long afterReset = policy.getCurrentTime();
        assertTrue(Math.abs(afterReset - System.currentTimeMillis()) < 2000);
    }

    @Test
    public void testSetDateInCurrentPeriod() {
        SimplePolicy policy = new SimplePolicy();
        long timestamp = 1_500_000_000_000L; // fixed epoch milli
        policy.setDateInCurrentPeriod(timestamp);

        // Use reflection to read the private field.
        try {
            java.lang.reflect.Field f = TimeBasedFileNamingAndTriggeringPolicyBase.class
                    .getDeclaredField("dateInCurrentPeriod");
            f.setAccessible(true);
            Instant stored = (Instant) f.get(policy);
            assertEquals(Instant.ofEpochMilli(timestamp), stored);
        } catch (Exception e) {
            fail("Reflection error while checking dateInCurrentPeriod: " + e);
        }
    }

    @Test
    public void testComputeNextCheck() {
        SimplePolicy policy = new SimplePolicy();

        // Inject a daily RollingCalendar via reflection.
        RollingCalendar rc = createDailyRollingCalendar();
        try {
            java.lang.reflect.Field f = TimeBasedFileNamingAndTriggeringPolicyBase.class
                    .getDeclaredField("rc");
            f.setAccessible(true);
            f.set(policy, rc);
        } catch (Exception e) {
            fail("Unable to inject RollingCalendar: " + e);
        }

        // Choose a known timestamp (mid‑day of 2021‑01‑01 UTC).
        long ts = Instant.parse("2021-01-01T12:00:00Z").toEpochMilli();

        long nextCheck = policy.computeNextCheck(ts);
        assertTrue("Next check must be after the supplied timestamp", nextCheck > ts);

        // With a daily pattern the next check should be at the start of the next day (midnight UTC).
        Instant expected = Instant.parse("2021-01-02T00:00:00Z");
        assertEquals(expected.toEpochMilli(), nextCheck);
    }

    @Test
    public void testGetAndSetTimeBasedRollingPolicy() {
        SimplePolicy policy = new SimplePolicy();

        // Create a minimal stub of TimeBasedRollingPolicy using an anonymous subclass.
        TimeBasedRollingPolicy<Object> stubPolicy = new TimeBasedRollingPolicy<Object>() {
            @Override
            public void start() {
                // no‑op
            }

            @Override
            public boolean isUnboundedTotalSizeCap() {
                return false;
            }

            @Override
            public void setTimeBasedFileNamingAndTriggeringPolicy(TimeBasedFileNamingAndTriggeringPolicy<Object> tp) {
                // no‑op
            }

            @Override
            public TimeBasedFileNamingAndTriggeringPolicy<Object> getTimeBasedFileNamingAndTriggeringPolicy() {
                return null;
            }

            @Override
            public void rollover() throws RolloverFailure {
                // no‑op
            }

            @Override
            public String getActiveFileName() {
                return null;
            }

            @Override
            public boolean isTriggeringEvent(java.io.File activeFile, Object event) {
                return false;
            }

            @Override
            public int getMaxHistory() {
                return 0;
            }

            @Override
            public void setMaxHistory(int maxHistory) {
                // no‑op
            }

            @Override
            public boolean isCleanHistoryOnStart() {
                return false;
            }

            @Override
            public void setCleanHistoryOnStart(boolean cleanHistoryOnStart) {
                // no‑op
            }

            @Override
            public void setTotalSizeCap(FileSize totalSizeCap) {
                // no‑op
            }
        };

        // Associate the stub with our policy
        policy.setTimeBasedRollingPolicy(stubPolicy);
        assertSame(stubPolicy, policy.tbrp);
    }

    @Test
    public void testArchiveRemoverGetterAndErrorFlag() {
        SimplePolicy policy = new SimplePolicy();

        // By default archiveRemover is null.
        assertNull(policy.getArchiveRemover());

        // Simulate an error condition.
        assertTrue(policy.isErrorFree());
        policy.withErrors();
        assertFalse(policy.isErrorFree());
    }

    @Test
    public void testGetElapsedPeriodsFileName_DefaultsToNull() {
        SimplePolicy policy = new SimplePolicy();
        assertNull(policy.getElapsedPeriodsFileName());
    }

    @Test(expected = IllegalStateException.class)
    public void testStartThrowsWhenFileNamePatternHasNoDateToken() {
        SimplePolicy policy = new SimplePolicy();

        // Create a stub TimeBasedRollingPolicy whose fileNamePattern returns null for the primary token.
        TimeBasedRollingPolicy<Object> brokenPolicy = new TimeBasedRollingPolicy<Object>() {
            @Override
            public void start() {
                // no‑op
            }

            @Override
            public boolean isUnboundedTotalSizeCap() {
                return false;
            }

            @Override
            public void setTimeBasedFileNamingAndTriggeringPolicy(TimeBasedFileNamingAndTriggeringPolicy<Object> tp) {
                // no‑op
            }

            @Override
            public TimeBasedFileNamingAndTriggeringPolicy<Object> getTimeBasedFileNamingAndTriggeringPolicy() {
                return null;
            }

            @Override
            public void rollover() throws RolloverFailure {
                // no‑op
            }

            @Override
            public String getActiveFileName() {
                return null;
            }

            @Override
            public boolean isTriggeringEvent(java.io.File activeFile, Object event) {
                return false;
            }

            @Override
            public int getMaxHistory() {
                return 0;
            }

            @Override
            public void setMaxHistory(int maxHistory) {
                // no‑op
            }

            @Override
            public boolean isCleanHistoryOnStart() {
                return false;
            }

            @Override
            public void setCleanHistoryOnStart(boolean cleanHistoryOnStart) {
                // no‑op
            }

            @Override
            public void setTotalSizeCap(FileSize totalSizeCap) {
                // no‑op
            }

            // The field fileNamePattern is protected in the superclass.
            // We use reflection to set it to a dummy object that returns null for the primary token.
            {
                try {
                    java.lang.reflect.Field f = TimeBasedRollingPolicy.class
                            .getDeclaredField("fileNamePattern");
                    f.setAccessible(true);
                    // Create a minimal stub with the required methods.
                    Object dummyPattern = new Object() {
                        public DateTokenConverter<Object> getPrimaryDateTokenConverter() {
                            return null; // simulate missing date token
                        }

                        public String getPattern() {
                            return "dummy-pattern";
                        }
                    };
                    f.set(this, dummyPattern);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        };

        policy.setTimeBasedRollingPolicy(brokenPolicy);
        // The start() method should examine the dummy pattern, find no date token,
        // and throw IllegalStateException.
        policy.start();
    }
}
