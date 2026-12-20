package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.io.File;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_getCurrentPeriodsFileNameWithoutCompressionSuffix_6_STest {

    /**
     * Minimal concrete subclass that satisfies the abstract contract of
     * {@link TimeBasedFileNamingAndTriggeringPolicyBase}.  Only the methods that are
     * required for the test are implemented.
     */
    private static class DummyPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        DummyPolicy() {
            // Provide a dummy context so that the base class can log if needed.
            setContext(new ContextBase());
        }

        /**
         * Expose the {@code setFileNamePattern(String)} method that is defined in the
         * {@link RollingPolicy} interface.  The base class already implements it, but
         * declaring it here makes the method visible to the test code without relying
         * on the exact visibility in the library version used.
         */
        @Override
        public void setFileNamePattern(String fileNamePattern) {
            super.setFileNamePattern(fileNamePattern);
        }

        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            // Not relevant for this test.
            return false;
        }

        @Override
        public String getCurrentPeriodsFileName() {
            // Not relevant for this test.
            return null;
        }

        @Override
        public void start() {
            // Let the superclass initialise its internal state (e.g. compile the pattern).
            super.start();
        }

        @Override
        public void stop() {
            // No resources to release for the dummy implementation.
        }
    }

    @Test
    public void testGetCurrentPeriodsFileNameWithoutCompressionSuffix() {
        // ------------------------------------------------------------
        // Scenario 1: pattern contains a compression suffix (".gz")
        // ------------------------------------------------------------
        DummyPolicy policyWithCompression = new DummyPolicy();
        policyWithCompression.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log.gz");
        policyWithCompression.start();

        String resultWithCompression = policyWithCompression.getCurrentPeriodsFileNameWithoutCompressionSuffix();
        // Expected: the same pattern but without the ".gz" suffix.
        assertEquals("logs/app-%d{yyyy-MM-dd}.log", resultWithCompression);

        // ------------------------------------------------------------
        // Scenario 2: pattern does NOT contain a compression suffix
        // ------------------------------------------------------------
        DummyPolicy policyWithoutCompression = new DummyPolicy();
        policyWithoutCompression.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log");
        policyWithoutCompression.start();

        String resultWithoutCompression = policyWithoutCompression.getCurrentPeriodsFileNameWithoutCompressionSuffix();
        // Expected: the original pattern unchanged.
        assertEquals("logs/app-%d{yyyy-MM-dd}.log", resultWithoutCompression);
    }
}
