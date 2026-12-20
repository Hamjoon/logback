package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.io.File;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_getCurrentPeriodsFileNameWithoutCompressionSuffix_6_STest {

    /**
     * Concrete subclass that supplies the minimal abstract contract required for the test.
     */
    private static class DummyPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase {

        DummyPolicy() {
            // Provide a dummy context so that the base class can log if needed.
            setContext(new ContextBase());
        }

        @Override
        public boolean isTriggeringEvent(File file, String event) {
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
            // Delegate to the super implementation which prepares the pattern handling.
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
