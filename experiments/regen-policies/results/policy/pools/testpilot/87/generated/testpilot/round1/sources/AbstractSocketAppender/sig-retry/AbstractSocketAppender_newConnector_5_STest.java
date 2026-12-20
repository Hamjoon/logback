package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.InetAddress;

import static org.junit.Assert.*;

public class AbstractSocketAppender_newConnector_5_STest {

    /**
     * Concrete subclass that simply exposes the protected {@code newConnector} method.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        // -----------------------------------------------------------------
        // Minimal implementations of the abstract methods required by
        // AbstractSocketAppender.  The concrete return values are irrelevant
        // for the purpose of this test – they just need to compile.
        // -----------------------------------------------------------------
        @Override
        public String getRemoteHost() {
            return null;
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        public InetAddress getRemoteHostAddress() {
            return null;
        }

        // The version of Logback used in the kata also declares an abstract
        // {@code getPST()} method.  Its contract is not relevant for this test,
        // so we simply return {@code null}.
        @Override
        public String getPST() {
            return null;
        }

        /**
         * Public wrapper that forwards to the protected method in the superclass.
         * The concrete return type of {@code newConnector} is a private inner
         * class that extends {@link Thread}.  Because the class is not
         * visible we expose it as {@link Thread}.
         */
        public Thread exposeNewConnector(InetAddress address,
                                         int port,
                                         long initialDelay,
                                         long retryDelay) {
            return super.newConnector(address, port, initialDelay, retryDelay);
        }
    }

    @Test
    public void testNewConnector() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create test data
        // -----------------------------------------------------------------
        InetAddress expectedAddress = InetAddress.getByName("127.0.0.1");
        int expectedPort = 12345;
        long expectedInitialDelay = 1_000L; // 1 second
        long expectedRetryDelay = 2_000L;   // 2 seconds

        TestAppender appender = new TestAppender();

        // -----------------------------------------------------------------
        // Act – obtain a new connector via the exposed method
        // -----------------------------------------------------------------
        Thread connector = appender.exposeNewConnector(
                expectedAddress,
                expectedPort,
                expectedInitialDelay,
                expectedRetryDelay);

        // -----------------------------------------------------------------
        // Assert – basic sanity checks
        // -----------------------------------------------------------------
        assertNotNull("Connector should not be null", connector);

        // The connector must be the private inner class defined inside
        // AbstractSocketAppender.  We verify this by checking the enclosing
        // class.
        assertEquals("Connector should be an inner class of AbstractSocketAppender",
                AbstractSocketAppender.class,
                connector.getClass().getEnclosingClass());

        // -----------------------------------------------------------------
        // Use reflection to verify that the internal fields have been set
        // correctly.
        // -----------------------------------------------------------------
        // address
        Field addressField = connector.getClass().getDeclaredField("address");
        addressField.setAccessible(true);
        Object actualAddress = addressField.get(connector);
        assertEquals("Address field should match the supplied InetAddress",
                expectedAddress, actualAddress);

        // port
        Field portField = connector.getClass().getDeclaredField("port");
        portField.setAccessible(true);
        int actualPort = (int) portField.get(connector);
        assertEquals("Port field should match the supplied port", expectedPort, actualPort);

        // initialDelay
        Field initialDelayField = connector.getClass().getDeclaredField("initialDelay");
        initialDelayField.setAccessible(true);
        long actualInitialDelay = (long) initialDelayField.get(connector);
        assertEquals("InitialDelay field should match the supplied value",
                expectedInitialDelay, actualInitialDelay);

        // retryDelay
        Field retryDelayField = connector.getClass().getDeclaredField("retryDelay");
        retryDelayField.setAccessible(true);
        long actualRetryDelay = (long) retryDelayField.get(connector);
        assertEquals("RetryDelay field should match the supplied value",
                expectedRetryDelay, actualRetryDelay);

        // -----------------------------------------------------------------
        // The connector is a Thread (or subclass thereof) that has not been
        // started yet.
        // -----------------------------------------------------------------
        assertTrue("Connector should be a Thread", connector instanceof Thread);
        assertFalse("Connector thread should not be alive before start()", connector.isAlive());
    }
}
