package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.File;

/**
 * Test for {@link TimeBasedFileNamingAndTriggeringPolicyBase#getArchiveRemover()}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_getArchiveRemover_11_STest {

    /**
     * A minimal concrete implementation of the abstract base class.
     * Only the abstract methods are stubbed out – they are not used in this test.
     */
    private static class DummyPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return "dummy";
        }

        @Override
        public String getCurrentPeriodsFileName() {
            return "dummy.log";
        }

        @Override
        public boolean isTriggeringEvent(Object event) {
            // This overload is deprecated in newer Logback versions; we keep it for compatibility.
            return false;
        }

        // The current Logback API defines this method with a File argument.
        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            return false;
        }

        @Override
        public void rollover() {
            // no‑op
        }

        /** Expose the protected {@code setArchiveRemover} method for the test. */
        public void setArchiveRemoverPublic(ArchiveRemover remover) {
            super.setArchiveRemover(remover);
        }
    }

    @Test
    public void testGetArchiveRemover() {
        // Arrange: create a fresh policy instance
        DummyPolicy policy = new DummyPolicy();

        // Initially the archive remover should be null
        assertNull("ArchiveRemover should be null before it is set", policy.getArchiveRemover());

        // Act: set a mock ArchiveRemover
        ArchiveRemover mockRemover = Mockito.mock(ArchiveRemover.class);
        policy.setArchiveRemoverPublic(mockRemover);

        // Assert: the getter returns the same instance that was set
        assertSame(
                "getArchiveRemover should return the instance supplied via setArchiveRemover",
                mockRemover,
                policy.getArchiveRemover()
        );
    }
}
