package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.File;

/**
 * Tests the {@code stop()} method of {@link TimeBasedFileNamingAndTriggeringPolicyBase}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_stop_3_STest {

    /**
     * A minimal concrete implementation of the abstract base class that allows us to
     * inject a mock {@link ArchiveRemover} and observe the behaviour of {@code stop()}.
     */
    private static class DummyPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase {
        @Override
        public String getCurrentPeriodsFileName() {
            return "dummy.log";
        }

        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return "dummy.log";
        }

        @Override
        public void start() {
            // delegate to the super implementation so that the internal started flag is set
            super.start();
        }

        /** Allows the test to inject a mock {@link ArchiveRemover}. */
        void setArchiveRemover(ArchiveRemover remover) {
            this.archiveRemover = remover;
        }

        // Required abstract method from TriggeringPolicy
        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            // For the purpose of this test the triggering logic is irrelevant.
            return false;
        }
    }

    @Test
    public void testStop() {
        // Arrange: create the policy and inject a mock ArchiveRemover
        DummyPolicy policy = new DummyPolicy();
        ArchiveRemover mockRemover = Mockito.mock(ArchiveRemover.class);
        policy.setArchiveRemover(mockRemover);

        // Act: start the policy (so that it is in the started state) and then stop it
        policy.start();
        assertTrue("Policy should be started after start()", policy.isStarted());

        policy.stop();

        // Assert: the policy itself must report that it is no longer started
        assertFalse("Policy should not be started after stop()", policy.isStarted());

        // No interaction with ArchiveRemover is required for this test; the
        // important behaviour is that stop() on the policy does not throw
        // and correctly updates its own lifecycle state.
    }
}
