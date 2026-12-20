package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Fixed test for {@link AbstractSocketAppender#getQueueSize()}.
 *
 * <p>The original test failed because {@link AbstractSocketAppender} defines several
 * abstract methods that were not correctly overridden (wrong visibility and a missing
 * {@code getPST()} method). This version provides a minimal concrete implementation
 * that satisfies all abstract contracts, allowing the test to compile and run.</p>
 */
public class AbstractSocketAppender_getQueueSize_14_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for testing the {@code getQueueSize()} method.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        /** Required public method – returns a dummy host. */
        @Override
        public String getRemoteHost() {
            // Dummy host – not used in this test
            return "localhost";
        }

        /** Required public method – returns a dummy port. */
        @Override
        public int getRemotePort() {
            // Dummy port – not used in this test
            return 0;
        }

        /** Required abstract method from {@link AppenderBase}. */
        @Override
        protected void append(Object eventObject) {
            // No‑op: we are not testing actual logging behaviour
        }

        /**
         * Required abstract method introduced in newer Logback versions.
         * It returns a {@link PST} (a placeholder output stream). For the purpose
         * of this test the method can safely return {@code null} because the
         * queue‑size logic does not depend on it.
         */
        @Override
        protected PST getPST() {
            return null;
        }
    }

    @Test
    public void testGetQueueSize() {
        TestSocketAppender appender = new TestSocketAppender();

        // Set a known queue size and verify that the getter returns the same value.
        int expectedQueueSize = 42;
        appender.setQueueSize(expectedQueueSize);

        assertEquals(
                "The queue size returned by getQueueSize() should match the value set via setQueueSize().",
                expectedQueueSize,
                appender.getQueueSize()
        );
    }
}
