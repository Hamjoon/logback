package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.io.File;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_stop_3_SBTest {

    /**
     * A minimal concrete implementation of {@link TimeBasedFileNamingAndTriggeringPolicyBase}
     * that provides the abstract methods with dummy values. This allows us to instantiate
     * the class and exercise the {@code stop()} method.
     */
    private static class DummyPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase {

        @Override
        public String getCurrentPeriodsFileNamePattern() {
            // Dummy pattern – not used in this test
            return "dummy-%d{yyyy-MM-dd}.log";
        }

        @Override
        public String getCurrentPeriodsFileNamePatternWithoutCompressionSuffix() {
            // Dummy pattern – not used in this test
            return "dummy-%d{yyyy-MM-dd}.log";
        }

        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            // Dummy implementation – this test does not depend on triggering logic
            return false;
        }

        // The {@code start()} implementation in the superclass already sets the
        // {@code started} flag, so we simply delegate to it.
        @Override
        public void start() {
            super.start();
        }
    }

    @Test
    public void testStop() {
        // Arrange: create a concrete instance and start it so that the internal
        // 'started' flag is true.
        DummyPolicy policy = new DummyPolicy();
        policy.start();
        assertTrue("Policy should be started after start()", policy.isStarted());

        // Act: invoke the method under test.
        policy.stop();

        // Assert: the 'started' flag must be cleared.
        assertFalse("Policy should not be started after stop()", policy.isStarted());
    }
}
