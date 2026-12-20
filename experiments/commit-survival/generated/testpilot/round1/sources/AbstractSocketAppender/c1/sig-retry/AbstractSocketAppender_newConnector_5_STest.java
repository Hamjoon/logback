package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.InetAddress;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

/**
 * Tests the {@code newConnector} method of {@link AbstractSocketAppender}.
 * The original test failed because {@code SocketConnector} is a private inner class
 * and {@code AbstractSocketAppender} declares an abstract {@code getPST()} method.
 * This version:
 * <ul>
 *   <li>provides a concrete implementation of {@code getPST()}</li>
 *   <li>exposes the connector via a {@code Thread} reference (the actual type
 *       extends {@code Thread})</li>
 *   <li>uses reflection to inspect the private fields of the connector.</li>
 * </ul>
 */
public class AbstractSocketAppender_newConnector_5_STest {

    /** Concrete subclass that simply exposes the protected {@code newConnector} method. */
    private static class TestSocketAppender extends AbstractSocketAppender<String> {

        @Override
        protected void append(String eventObject) {
            // no‑op for testing
        }

        /** The abstract {@code getPST()} method required by {@link AbstractSocketAppender}. */
        @Override
        protected PatternLayoutBase<String> getPST() {
            // The test does not need a real layout, so we return {@code null}.
            return null;
        }

        /**
         * Public wrapper that delegates to the protected {@code newConnector} method.
         * The concrete return type of {@code newConnector} is a private inner class that
         * extends {@link Thread}, therefore we expose it as {@link Thread}.
         */
        public Thread createConnector(InetAddress address,
                                      int port,
                                      long initialDelay,
                                      long retryDelay) {
            return super.newConnector(address, port, initialDelay, retryDelay);
        }
    }

    @Test
    public void testNewConnector() throws Exception {
        // Arrange – test data
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 12345;
        long initialDelay = 1_000L;   // 1 second
        long retryDelay = 2_000L;     // 2 seconds

        TestSocketAppender appender = new TestSocketAppender();

        // Act – invoke the protected method via the public wrapper
        Thread connector = appender.createConnector(address, port, initialDelay, retryDelay);

        // Assert – basic sanity checks
        assertNotNull("Connector should not be null", connector);
        assertThat(connector, instanceOf(Thread.class));

        // Use reflection to verify that the constructor correctly stored the arguments
        Class<?> clazz = connector.getClass();

        Field addressField = clazz.getDeclaredField("address");
        addressField.setAccessible(true);
        assertEquals("Address field should match", address, addressField.get(connector));

        Field portField = clazz.getDeclaredField("port");
        portField.setAccessible(true);
        assertEquals("Port field should match", port, portField.getInt(connector));

        Field initDelayField = clazz.getDeclaredField("initialDelay");
        initDelayField.setAccessible(true);
        assertEquals("Initial delay field should match", initialDelay, initDelayField.getLong(connector));

        Field retryDelayField = clazz.getDeclaredField("retryDelay");
        retryDelayField.setAccessible(true);
        assertEquals("Retry delay field should match", retryDelay, retryDelayField.getLong(connector));

        // The thread name is set in the constructor – verify it contains address and port
        String threadName = connector.getName();
        assertTrue("Thread name should contain the address",
                threadName.contains(address.getHostAddress()));
        assertTrue("Thread name should contain the port",
                threadName.contains(String.valueOf(port)));
    }
}
