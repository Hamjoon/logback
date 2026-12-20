package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link AbstractSocketAppender#setReconnectionDelay(Duration)}.
 */
public class AbstractSocketAppender_setReconnectionDelay_11_SBTest {

    @Test
    public void testSetReconnectionDelay() throws Exception {
        // Arrange
        TestSocketAppender appender = new TestSocketAppender();
        Duration fiveSeconds = Duration.buildDuration("5 seconds");

        // Act – set a non‑null delay
        appender.setReconnectionDelay(fiveSeconds);

        // Assert – the internal field should reference the same instance
        Duration stored = (Duration) getPrivateField(appender, "reconnectionDelay");
        assertSame("The reconnectionDelay field should hold the exact Duration instance set",
                fiveSeconds, stored);

        // Act – set a null delay
        appender.setReconnectionDelay(null);

        // Assert – the internal field should now be null
        Duration storedNull = (Duration) getPrivateField(appender, "reconnectionDelay");
        assertNull("The reconnectionDelay field should be null after setting null", storedNull);
    }

    /**
     * Helper that uses reflection to read a private field from the given object.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = AbstractSocketAppender.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} required for testing.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for this test
        }

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        public java.net.InetAddress getRemoteAddress() {
            return null;
        }

        @Override
        public int getRemotePort() {
            return 0;
        }

        @Override
        public java.net.SocketAddress getRemoteSocketAddress() {
            return null;
        }

        @Override
        public String getRemoteSocketAddressString() {
            return null;
        }

        @Override
        public String getRemoteHostString() {
            return null;
        }

        @Override
        public String getRemotePortString() {
            return null;
        }

        @Override
        public String getRemoteAddressString() {
            return null;
        }
    }
}
