package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import org.junit.Test;

import java.io.File;
import java.time.Instant;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_setDateInCurrentPeriod_7_SBTest {

    /**
     * Minimal concrete subclass that exposes the protected {@code dateInCurrentPeriod}
     * field via a public getter so we can verify the effect of {@code setDateInCurrentPeriod}.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        @Override
        public String getCurrentPeriodsFileNamePattern() {
            // Not needed for this test – return a dummy value.
            return "dummyPattern";
        }

        @Override
        public String getCurrentPeriodsFileNamePatternWithoutCompressionSuffix() {
            // Not needed for this test – return a dummy value.
            return "dummyPattern";
        }

        @Override
        public ArchiveRemover getArchiveRemover() {
            // Not needed for this test – return null.
            return null;
        }

        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            // Not needed for this test – return a constant.
            return false;
        }

        // Expose the protected field for assertions
        public Instant getDateInCurrentPeriod() {
            return this.dateInCurrentPeriod;
        }
    }

    @Test
    public void testSetDateInCurrentPeriod() {
        // Arrange
        TestPolicy policy = new TestPolicy();
        long timestamp = 1622548800000L; // 2021-06-01T00:00:00Z

        // Act
        policy.setDateInCurrentPeriod(timestamp);

        // Assert
        Instant expected = Instant.ofEpochMilli(timestamp);
        Instant actual = policy.getDateInCurrentPeriod();
        assertNotNull("dateInCurrentPeriod should not be null after setting", actual);
        assertEquals("dateInCurrentPeriod should match the supplied timestamp", expected, actual);
    }
}
