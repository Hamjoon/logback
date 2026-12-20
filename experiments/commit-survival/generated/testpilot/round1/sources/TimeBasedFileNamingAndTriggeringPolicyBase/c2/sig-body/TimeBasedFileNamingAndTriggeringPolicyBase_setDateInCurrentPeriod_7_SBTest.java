package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import org.junit.Test;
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
            return null;
        }

        @Override
        public String getCurrentPeriodsFileNamePatternWithoutCompressionSuffix() {
            return null;
        }

        @Override
        public ArchiveRemover getArchiveRemover() {
            return null;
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
