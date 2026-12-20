package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PostProcessor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.InetAddress;

import static org.junit.Assert.*;

public class AbstractSocketAppender_newConnector_5_SBTest {

    /**
     * Concrete subclass that exposes the protected {@code newConnector} method.
     * All abstract members of {@link AbstractSocketAppender} are implemented
     * with minimal (no‑op) behaviour so that the class can be instantiated.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        @Override
        public String getRemoteHostStr() {
            // Not used in this test – any value is fine.
            return "localhost";
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – we are only interested in the connector creation.
        }

        @Override
        public PostProcessor<Object> getPST() {
            // The post‑processor is irrelevant for this test.
            return null;
        }

        /**
         * Public wrapper that delegates to the protected {@code newConnector}
         * method in the superclass.
         */
        public Object createConnector(InetAddress address,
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
        Object connector = appender.createConnector(address, port, initialDelay, retryDelay);

        // Assert – the returned instance is not null
        assertNotNull("Connector should not be null", connector);

        // The concrete class is package‑private; we only check its simple name.
        String connectorClassName = connector.getClass().getSimpleName();
        assertTrue("Connector should be an instance of DefaultSocketConnector",
                connectorClassName.contains("DefaultSocketConnector"));

        // Verify that the internal state matches the supplied arguments
        assertEquals("Address should be stored correctly", address,
                getPrivateField(connector, "address"));
        assertEquals("Port should be stored correctly", port,
                getPrivateField(connector, "port"));
        assertEquals("Initial delay should be stored correctly", initialDelay,
                getPrivateField(connector, "initialDelay"));
        assertEquals("Retry delay should be stored correctly", retryDelay,
                getPrivateField(connector, "retryDelay"));
    }
}
