package ch.qos.logback.core.net;

import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Test that verifies the {@code setAcceptConnectionTimeout} setter of
 * {@link AbstractSocketAppender} works as expected.
 *
 * <p>The original test used a hand‑rolled subclass that did not implement all
 * abstract methods of {@code AbstractSocketAppender}, causing compilation
 * failures (e.g. missing {@code getPST()} implementation).  To avoid having to
 * re‑implement every abstract method, this test now extends the concrete
 * {@code SocketAppender} provided by Logback.  {@code SocketAppender} already
 * supplies concrete implementations for all required abstract members, so the
 * test can focus solely on the timeout field.</p>
 */
public class AbstractSocketAppender_setAcceptConnectionTimeout_17_SDTest {

    /**
     * Minimal concrete subclass of {@link SocketAppender}.  The {@code start()}
     * method is overridden to a no‑op to prevent any networking activity during
     * the test – we only need the setter/getter behaviour.
     */
    private static class TestSocketAppender extends SocketAppender {
        @Override
        public void start() {
            // No‑op: we never open a socket in this test.
        }
    }

    @Test
    public void testSetAcceptConnectionTimeout() throws Exception {
        TestSocketAppender appender = new TestSocketAppender();

        // Verify the default value (should be 0 as per Logback source)
        Field timeoutField = AbstractSocketAppender.class.getDeclaredField("acceptConnectionTimeout");
        timeoutField.setAccessible(true);
        int defaultTimeout = (int) timeoutField.get(appender);
        assertEquals("Default acceptConnectionTimeout should be 0", 0, defaultTimeout);

        // Set a new timeout and verify the field is updated
        int newTimeout = 2500;
        appender.setAcceptConnectionTimeout(newTimeout);
        int updatedTimeout = (int) timeoutField.get(appender);
        assertEquals("acceptConnectionTimeout should be updated by setter", newTimeout, updatedTimeout);
    }
}
