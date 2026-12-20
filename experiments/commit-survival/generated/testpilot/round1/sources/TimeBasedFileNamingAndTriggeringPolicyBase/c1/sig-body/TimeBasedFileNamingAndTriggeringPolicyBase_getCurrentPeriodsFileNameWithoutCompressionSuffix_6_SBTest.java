package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;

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
    }

    @Test
    public void testGetCurrentPeriodsFileNameWithoutCompressionSuffix() {
        // Arrange: create a concrete instance and initialise the fields used by the method.
        TestPolicy policy = new TestPolicy();

        // The pattern we want to test – it contains a date token that will be expanded.
        DateTokenConverter pattern = new DateTokenConverter("log-%d{yyyy-MM-dd}");
        policy.fileNamePatternWithoutCompSuffix = pattern;

        // Use a known timestamp (the epoch) so the expected result is deterministic.
        long epochMillis = 0L;
        policy.dateInCurrentPeriod = epochMillis;

        // Act: invoke the method under test.
        String actual = policy.getCurrentPeriodsFileNameWithoutCompressionSuffix();

        // Assert: the result must be exactly what the DateTokenConverter would produce.
        String expected = pattern.convert(epochMillis);
        assertEquals("The generated file name should match the pattern conversion", expected, actual);
    }
}
