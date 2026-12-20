package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.SocketAddress;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setReconnectionDelay_11_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} so that we can
     * instantiate it and exercise {@code setReconnectionDelay}.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        public void start() {
            // no‑op for test
        }

        @Override
        public void stop() {
            // no‑op for test
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op for test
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
        public InetAddress getRemoteAddress() {
            return null;
        }

        @Override
        public int getRemotePort() {
            return 0;
        }

        @Override
        public SocketAddress getRemoteSocketAddress() {
            return null;
        }

        @Override
        public String getRemoteSocketAddressString() {
            return null;
        }

        /**
         * The abstract {@code getPST()} method required by {@link AbstractSocketAppender}.
         * For the purpose of this test its concrete value is irrelevant, so we simply
         * return {@code null}.
         */
        @Override
        protected String getPST() {
            return null;
        }
    }

    /**
     * Retrieves the value of the private {@code reconnectionDelay} field from the
     * given {@link AbstractSocketAppender} instance using reflection.
     */
    private static Object getReconnectionDelayField(AbstractSocketAppender<?> appender) throws Exception {
        Field f = AbstractSocketAppender.class.getDeclaredField("reconnectionDelay");
        f.setAccessible(true);
        return f.get(appender);
    }

    @Test
    public void testSetReconnectionDelay() throws Exception {
        TestSocketAppender appender = new TestSocketAppender();

        // 1. Set a positive reconnection delay (5 seconds) and verify the field is updated.
        Duration fiveSeconds = new Duration(5_000); // 5 000 ms = 5 s
        appender.setReconnectionDelay(fiveSeconds);
        Duration stored = (Duration) getReconnectionDelayField(appender);
        assertEquals("Reconnection delay should be set to 5 seconds", fiveSeconds, stored);

        // 2. Set the delay to zero (reconnection disabled) and verify the field reflects zero.
        Duration zero = new Duration(0);
        appender.setReconnectionDelay(zero);
        stored = (Duration) getReconnectionDelayField(appender);
        assertEquals("Reconnection delay should be set to zero", zero, stored);
    }
}
