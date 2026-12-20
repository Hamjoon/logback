package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getReconnectionDelay_12_SBTest {

    /**
     * Simple concrete subclass of {@link AbstractSocketAppender} used only for testing
     * the {@code getReconnectionDelay()} method.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op for test
        }

        /**
         * {@link AbstractSocketAppender} declares this method as abstract.
         * For the purpose of this test we can safely return {@code null}
         * because the method is never invoked.
         */
        @Override
        protected PatternLayoutEncoder getPST() {
            return null;
        }
    }

    @Test
    public void testGetReconnectionDelay() {
        // Arrange: create a concrete instance and set a known reconnection delay
        TestSocketAppender appender = new TestSocketAppender();
        Duration expectedDelay = new Duration(5_000L); // 5 seconds
        appender.setReconnectionDelay(expectedDelay);

        // Act: retrieve the reconnection delay via the getter
        Duration actualDelay = appender.getReconnectionDelay();

        // Assert: the getter should return the exact same Duration instance that was set
        assertSame(
                "The reconnection delay returned by getReconnectionDelay() should be the same instance set via setReconnectionDelay()",
                expectedDelay,
                actualDelay);
    }
}
