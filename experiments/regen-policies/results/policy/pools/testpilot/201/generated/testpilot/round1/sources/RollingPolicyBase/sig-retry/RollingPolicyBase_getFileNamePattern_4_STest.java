package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.RolloverFailure;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingPolicyBase_getFileNamePattern_4_STest {

    /**
     * A minimal concrete implementation of {@link RollingPolicyBase} so that we can
     * instantiate it and exercise {@code getFileNamePattern()}.
     */
    private static class DummyRollingPolicy extends RollingPolicyBase {
        @Override
        public void rollover() throws RolloverFailure {
            // no‑op for testing
        }

        @Override
        public String getActiveFileName() {
            return null;
        }

        @Override
        public void setParent(FileAppender<?> parent) {
            // no‑op for testing
        }

        @Override
        public FileAppender<?> getParent() {
            return null;
        }
    }

    @Test
    public void testGetFileNamePattern() {
        // Arrange: create a dummy rolling policy and give it a context
        DummyRollingPolicy policy = new DummyRollingPolicy();
        policy.setContext(new ContextBase());

        // Initially no pattern has been set – the getter should return null
        assertNull("FileNamePattern should be null before it is set", policy.getFileNamePattern());

        // Act: set a concrete pattern
        String expectedPattern = "logs/app-%d{yyyy-MM-dd}.log.gz";
        policy.setFileNamePattern(expectedPattern);

        // Assert: the getter must return exactly the pattern we supplied
        assertEquals("FileNamePattern getter should return the pattern that was set",
                expectedPattern, policy.getFileNamePattern());
    }
}
