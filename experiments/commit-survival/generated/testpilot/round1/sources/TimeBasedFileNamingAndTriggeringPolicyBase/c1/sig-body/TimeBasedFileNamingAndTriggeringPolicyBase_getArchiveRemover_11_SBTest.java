package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicyBase;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.sameInstance;
import org.mockito.Mockito;

/**
 * Tests for {@link TimeBasedFileNamingAndTriggeringPolicyBase#getArchiveRemover()}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_getArchiveRemover_11_SBTest {

    /**
     * A minimal concrete implementation of the abstract base class so that we can
     * instantiate it in the test. All abstract methods are stubbed out because the
     * behaviour under test (the archiveRemover getter/setter) does not depend on them.
     */
    private static class DummyPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {
        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public boolean isTriggeringEvent(Object event) {
            return false;
        }

        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return null;
        }

        @Override
        public String getCurrentPeriodsFileName() {
            return null;
        }

        @Override
        public String getElapsedPeriodsFileName() {
            return null;
        }
    }

    @Test
    public void testGetArchiveRemover() {
        // Arrange: create the policy and a mock ArchiveRemover
        DummyPolicy policy = new DummyPolicy();
        ArchiveRemover mockRemover = Mockito.mock(ArchiveRemover.class);

        // Pre‑condition: the getter should initially return null
        assertNull("ArchiveRemover should be null before it is set", policy.getArchiveRemover());

        // Act: set the mock remover via the public setter
        policy.setArchiveRemover(mockRemover);

        // Assert: the getter returns exactly the instance we set
        assertThat("getArchiveRemover should return the instance set via setArchiveRemover",
                policy.getArchiveRemover(), sameInstance(mockRemover));
    }
}
