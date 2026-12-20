package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import org.junit.Test;

import java.io.File;
import java.time.Instant;

import static org.junit.Assert.assertEquals;

/**
 * Fixed test for {@link TimeBasedFileNamingAndTriggeringPolicyBase#getCurrentPeriodsFileNameWithoutCompressionSuffix()}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_getCurrentPeriodsFileNameWithoutCompressionSuffix_6_SBTest {

    /**
     * Minimal concrete implementation of the abstract base class so that we can
     * instantiate it and set the protected fields used by the method under test.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        @Override
        public void start() {
            // no‑op for the test
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public String getCurrentPeriodsFileName() {
            // not needed for this test
            return null;
        }

        @Override
        public void setTimeBasedFileNamingAndTriggeringPolicy(
                TimeBasedFileNamingAndTriggeringPolicyBase<Object> tbrp) {
            // no‑op for the test
        }

        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            // not needed for this test
            return false;
        }
    }

    /**
     * Simple {@link DateTokenConverter} stub that returns a deterministic string
     * for a given {@link Instant}. This avoids dealing with the real pattern
     * parsing logic which is irrelevant for the unit‑test.
     */
    private static class DummyDateTokenConverter extends DateTokenConverter<Object> {
        private final String fixedResult;

        DummyDateTokenConverter(String fixedResult) {
            this.fixedResult = fixedResult;
        }

        @Override
        public String convert(Object event) {
            // The real implementation would format the Instant according to the pattern.
            // For the purpose of this test we simply return the pre‑computed string.
            return fixedResult;
        }
    }

    @Test
    public void testGetCurrentPeriodsFileNameWithoutCompressionSuffix() {
        // Arrange
        TestPolicy policy = new TestPolicy();

        // Expected file name for the epoch (1970‑01‑01) – we choose a simple constant.
        String expectedFileName = "log-1970-01-01";

        // Install the dummy converter that will always return the expected string.
        policy.fileNamePatternWithoutCompSuffix = new DummyDateTokenConverter(expectedFileName);

        // Use the epoch instant so the method under test will call the dummy converter
        // with a known value.
        policy.dateInCurrentPeriod = Instant.ofEpochMilli(0L);

        // Act
        String actual = policy.getCurrentPeriodsFileNameWithoutCompressionSuffix();

        // Assert
        assertEquals("The generated file name should match the pattern conversion",
                expectedFileName, actual);
    }
}
