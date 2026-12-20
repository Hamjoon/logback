package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.InetAddress;

import static org.junit.Assert.*;

public class AbstractSocketAppender_newConnector_5_SBTest {

    /**
     * Concrete subclass that exposes the protected {@code newConnector} method.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        @Override
        public String getRemoteHostStr() {
            // Not used in this test
            return "localhost";
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        /**
         * Public wrapper that delegates to the protected method in the superclass.
         */
        public AbstractSocketAppender.SocketConnector createConnector(InetAddress address,
                                                                     int port,
                                                                     long initialDelay,
                                                                     long retryDelay) {
            return super.newConnector(address, port, initialDelay, retryDelay);
        }
    }

    /**
     * Helper that reads a private field via reflection.
     */
    @SuppressWarnings("unchecked")
    private static <T> T getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return (T) f.get(target);
    }

    @Test
    public void testNewConnector() throws Exception {
        // Arrange – input parameters
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 12345;
        long initialDelay = 1_000L;
        long retryDelay = 2_000L;

        // Act – obtain a connector via the wrapper method
        TestAppender appender = new TestAppender();
        AbstractSocketAppender.SocketConnector connector =
                appender.createConnector(address, port, initialDelay, retryDelay);

        // Assert – the returned instance is the expected inner class
        assertNotNull("Connector should not be null", connector);
        assertTrue("Connector should be an instance of DefaultSocketConnector",
                connector instanceof AbstractSocketAppender.DefaultSocketConnector);

        // Verify that the internal state matches the supplied arguments
        AbstractSocketAppender.DefaultSocketConnector dsc =
                (AbstractSocketAppender.DefaultSocketConnector) connector;

        assertEquals("Address should be stored correctly", address,
                getPrivateField(dsc, "address"));
        assertEquals("Port should be stored correctly", port,
                getPrivateField(dsc, "port"));
        assertEquals("Initial delay should be stored correctly", initialDelay,
                getPrivateField(dsc, "initialDelay"));
        assertEquals("Retry delay should be stored correctly", retryDelay,
                getPrivateField(dsc, "retryDelay"));
    }
}
