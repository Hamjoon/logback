package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Unit test for {@link AbstractSocketAppender#setAcceptConnectionTimeout(int)}.
 */
public class AbstractSocketAppender_setAcceptConnectionTimeout_17_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} so that we can
     * instantiate it and exercise the {@code setAcceptConnectionTimeout} method.
     */
    private static class DummySocketAppender<E> extends AbstractSocketAppender<E> {

        // Required abstract methods – they are not used in this test.
        @Override
        protected String getRemoteHost() {
            return "localhost";
        }

        @Override
        protected int getPort() {
            return 0;
        }

        @Override
        protected java.net.InetAddress getRemoteAddress() {
            return null;
        }

        @Override
        protected void append(E eventObject) {
            // no‑op
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }
    }

    @Test
    public void testSetAcceptConnectionTimeout() throws Exception {
        DummySocketAppender<Object> appender = new DummySocketAppender<>();

        // set a specific timeout value
        int expectedTimeout = 1234;
        appender.setAcceptConnectionTimeout(expectedTimeout);

        // Use reflection to read the private field that stores the timeout.
        Field timeoutField = AbstractSocketAppender.class.getDeclaredField("acceptConnectionTimeout");
        timeoutField.setAccessible(true);
        int actualTimeout = (int) timeoutField.get(appender);

        assertEquals("The acceptConnectionTimeout field should be updated by the setter",
                expectedTimeout, actualTimeout);
    }
}
