package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import org.hamcrest.Matchers;

import java.net.InetAddress;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the protected {@code newConnector} method of {@link AbstractSocketAppender}.
 */
public class AbstractSocketAppender_newConnector_5_SDTest {

    /**
     * Minimal concrete subclass that exposes the protected {@code newConnector} method.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }

        @Override
        public void start() {
            // no‑op for testing
        }

        @Override
        public void stop() {
            // no‑op for testing
        }

        /**
         * The abstract {@code getPST()} method required by {@link AbstractSocketAppender}.
         * For the purpose of this test a {@code null} implementation is sufficient.
         */
        @Override
        protected PatternLayout getPST() {
            return null;
        }

        /**
         * Public wrapper that delegates to the protected method in the superclass.
         */
        public SocketConnector callNewConnector(InetAddress address,
                                                int port,
                                                long initialDelay,
                                                long retryDelay) {
            return super.newConnector(address, port, initialDelay, retryDelay);
        }
    }

    @Test
    public void testNewConnector() throws Exception {
        // Arrange – sample parameters
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 12345;
        long initialDelay = 1_000L; // 1 second
        long retryDelay = 2_000L;   // 2 seconds

        // Act – obtain a connector via the protected method
        TestSocketAppender appender = new TestSocketAppender();
        SocketConnector connector = appender.callNewConnector(address, port, initialDelay, retryDelay);

        // Assert – a non‑null connector of the expected concrete type is returned
        assertNotNull("Connector should not be null", connector);
        assertThat("Connector should be a DefaultSocketConnector",
                connector.getClass().getSimpleName(),
                Matchers.is("DefaultSocketConnector"));

        // Verify that the internal fields have been set correctly using reflection
        Class<?> cls = connector.getClass();

        Field addressField = cls.getDeclaredField("address");
        addressField.setAccessible(true);
        assertEquals("Address field should match the supplied value",
                address, addressField.get(connector));

        Field portField = cls.getDeclaredField("port");
        portField.setAccessible(true);
        assertEquals("Port field should match the supplied value",
                port, portField.getInt(connector));

        Field initDelayField = cls.getDeclaredField("initialDelay");
        initDelayField.setAccessible(true);
        assertEquals("InitialDelay field should match the supplied value",
                initialDelay, initDelayField.getLong(connector));

        Field retryDelayField = cls.getDeclaredField("retryDelay");
        retryDelayField.setAccessible(true);
        assertEquals("RetryDelay field should match the supplied value",
                retryDelay, retryDelayField.getLong(connector));
    }
}
