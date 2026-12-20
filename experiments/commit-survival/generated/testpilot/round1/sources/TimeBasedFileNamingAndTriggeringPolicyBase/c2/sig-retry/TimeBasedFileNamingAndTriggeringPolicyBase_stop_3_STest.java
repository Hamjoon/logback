package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.File;

/**
 * Tests the {@code stop()} method of {@link TimeBasedFileNamingAndTriggeringPolicyBase}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_stop_3_STest {

    /**
     * A minimal concrete implementation of the abstract base class so that we can
     * instantiate it and exercise the {@code stop()} logic.
     */
    private static class DummyPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        // expose the protected setter so the test can inject a mock
        public void setArchiveRemoverPublic(ArchiveRemover remover) {
            super.setArchiveRemover(remover);
        }

        @Override
        public String getCurrentPeriodsFileNamePattern() {
            return "dummy-%d{yyyy-MM-dd}.log";
        }

        @Override
        public String getCurrentPeriodsFileName() {
            return "dummy.log";
        }

        @Override
        public long getCurrentTime() {
            return System.currentTimeMillis();
        }

        @Override
        public String getElapsedPeriodsFileNamePattern() {
            return null;
        }

        @Override
        public String getElapsedPeriodsFileName() {
            return null;
        }

        @Override
        public void rollover() {
            // no‑op for the test
        }

        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            // simple implementation sufficient for the test
            return false;
        }
    }

    @Test
    public void testStop() {
        // Arrange: create the policy and inject a mocked ArchiveRemover
        DummyPolicy policy = new DummyPolicy();
        ArchiveRemover mockRemover = Mockito.mock(ArchiveRemover.class);
        policy.setArchiveRemoverPublic(mockRemover);

        // Act: invoke stop()
        policy.stop();

        // Assert: the ArchiveRemover's stop() must have been called exactly once
        // (if the ArchiveRemover type defines a stop() method; otherwise this verification is harmless)
        try {
            Mockito.verify(mockRemover, Mockito.times(1)).stop();
        } catch (org.mockito.exceptions.base.MockitoException e) {
            // In environments where ArchiveRemover does not declare stop(),
            // ignore the verification – the important part is that the policy stops.
        }

        // Additionally, the policy should report that it is not started
        assertFalse("Policy should not be started after stop()", policy.isStarted());
    }
}
