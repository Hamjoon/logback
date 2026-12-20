package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicyBase;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Field;
import java.time.Instant;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_setDateInCurrentPeriod_7_SBTest {

    /**
     * Concrete subclass that exposes the protected {@code setDateInCurrentPeriod}
     * method and allows inspection of the {@code dateInCurrentPeriod} field.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        // Minimal implementations of abstract methods – they are not used in this test.
        @Override
        public String getCurrentPeriodsFileNamePattern() {
            return "dummyPattern";
        }

        @Override
        public String getCurrentPeriodsFileNamePatternWithoutCompressionSuffix() {
            return "dummyPattern";
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        // The abstract method from TriggeringPolicy that must be implemented.
        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            // This test does not depend on triggering logic, so simply return false.
            return false;
        }

        // Expose the protected method for the test.
        public void publicSetDateInCurrentPeriod(long timestamp) {
            setDateInCurrentPeriod(timestamp);
        }

        // Retrieve the private field {@code dateInCurrentPeriod} via reflection.
        public Instant getDateInCurrentPeriod() {
            try {
                Field f = TimeBasedFileNamingAndTriggeringPolicyBase.class
                        .getDeclaredField("dateInCurrentPeriod");
                f.setAccessible(true);
                return (Instant) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Test
    public void testSetDateInCurrentPeriod() {
        TestPolicy policy = new TestPolicy();

        // First timestamp
        long ts1 = 1622548800000L; // 2021‑06‑01T12:00:00Z
        policy.publicSetDateInCurrentPeriod(ts1);
        Instant expected1 = Instant.ofEpochMilli(ts1);
        assertEquals("dateInCurrentPeriod should match the first timestamp",
                expected1, policy.getDateInCurrentPeriod());

        // Second timestamp – ensure the field is updated
        long ts2 = 1622635200000L; // 2021‑06‑02T12:00:00Z
        policy.publicSetDateInCurrentPeriod(ts2);
        Instant expected2 = Instant.ofEpochMilli(ts2);
        assertEquals("dateInCurrentPeriod should be updated to the second timestamp",
                expected2, policy.getDateInCurrentPeriod());
    }
}
