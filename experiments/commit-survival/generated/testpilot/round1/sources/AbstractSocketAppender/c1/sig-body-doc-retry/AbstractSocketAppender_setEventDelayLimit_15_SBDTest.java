package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.BlockingQueue;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link AbstractSocketAppender#setEventDelayLimit(Duration)}.
 */
public class AbstractSocketAppender_setEventDelayLimit_15_SBDTest {

    /**
     * Verifies that {@code setEventDelayLimit} stores the supplied {@link Duration}
     * in the private {@code eventDelayLimit} field.
     */
    @Test
    public void testSetEventDelayLimit() throws Exception {
        // Arrange – create a concrete instance of the abstract class
        TestAppender appender = new TestAppender();

        // Act – set a known duration
        Duration expected = Duration.buildByMilliseconds(250);
        appender.setEventDelayLimit(expected);

        // Assert – the private field must contain the same instance
        Field field = AbstractSocketAppender.class.getDeclaredField("eventDelayLimit");
        field.setAccessible(true);
        Duration actual = (Duration) field.get(appender);
        assertEquals("The eventDelayLimit field should contain the value passed to setEventDelayLimit",
                expected, actual);
    }

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for testing the protected/private behaviour.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        @Override
        protected BlockingQueue<Object> getQueue() {
            // Not needed for this test – return null.
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – not used in this test.
        }

        /**
         * The abstract {@code getPST()} method (Port Selector) must be
         * implemented even though it is not used in this test.
         */
        @Override
        protected PortSelector getPST() {
            // Return {@code null} because the selector is irrelevant for this test.
            return null;
        }
    }
}
