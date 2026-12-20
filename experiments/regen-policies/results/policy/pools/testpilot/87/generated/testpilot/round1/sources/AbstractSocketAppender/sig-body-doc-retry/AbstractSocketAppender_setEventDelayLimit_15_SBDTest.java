package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.SocketAddress;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setEventDelayLimit_15_SBDTest {

    @Test
    public void testSetEventDelayLimit() throws Exception {
        // Arrange – a minimal concrete implementation of the abstract class
        MinimalAppender appender = new MinimalAppender();

        // Act – set a positive delay limit
        Duration positiveDelay = Duration.buildByMilliseconds(250);
        appender.setEventDelayLimit(positiveDelay);

        // Assert – the private field must contain the same Duration instance
        Field f = AbstractSocketAppender.class.getDeclaredField("eventDelayLimit");
        f.setAccessible(true);
        Duration stored = (Duration) f.get(appender);
        assertEquals("The stored eventDelayLimit should match the value set via the setter",
                positiveDelay, stored);

        // Act & Assert – setting a negative duration must be rejected
        try {
            appender.setEventDelayLimit(Duration.buildByMilliseconds(-5));
            fail("Expected IllegalArgumentException when a negative Duration is supplied");
        } catch (IllegalArgumentException ignored) {
            // expected behaviour
        }
    }

    /**
     * Minimal concrete subclass that satisfies the abstract contract of
     * {@link AbstractSocketAppender}. All networking‑related methods return dummy
     * values because the test only exercises the {@code setEventDelayLimit}
     * method.
     */
    private static class MinimalAppender extends AbstractSocketAppender<Object> {

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        public String getRemoteAddress() {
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

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for this test
        }
    }
}
