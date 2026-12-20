package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder; // <-- added import
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setEventDelayLimit_15_STest {

    /**
     * Verifies that {@link AbstractSocketAppender#setEventDelayLimit(Duration)} stores the supplied
     * {@link Duration} instance in the private {@code eventDelayLimit} field.
     */
    @Test
    public void testSetEventDelayLimit() throws Exception {
        // Arrange – create a concrete instance of the abstract class
        TestSocketAppender appender = new TestSocketAppender();

        // Use a non‑zero duration to make the test meaningful
        Duration expected = new Duration(1234L); // 1.234 seconds

        // Act – set the event delay limit
        appender.setEventDelayLimit(expected);

        // Assert – the private field must contain the same instance
        Field field = AbstractSocketAppender.class.getDeclaredField("eventDelayLimit");
        field.setAccessible(true);
        Object actual = field.get(appender);
        assertSame("The eventDelayLimit field should reference the exact Duration instance passed to the setter",
                expected, actual);
    }

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} required for testing.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        public void start() {
            // No‑op for test
        }

        @Override
        public void stop() {
            // No‑op for test
        }

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        // The following methods are not abstract in the current version of AbstractSocketAppender,
        // therefore we omit the @Override annotation to avoid compilation issues.
        public java.net.InetAddress getRemoteAddress() {
            return null;
        }

        public java.net.InetSocketAddress getRemoteSocketAddress() {
            return null;
        }

        // AbstractSocketAppender defines an abstract method getPST(); we provide a trivial implementation.
        @Override
        public PatternLayoutEncoder getPST() {
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for test
        }
    }
}
