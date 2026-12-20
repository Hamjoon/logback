package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import java.net.InetAddress;
import java.net.UnknownHostException;
import javax.net.ServerSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getInetAddress_7_SBDTest {

    /**
     * Concrete subclass that exposes the protected {@code getInetAddress()} method
     * for testing purposes.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        // -----------------------------------------------------------------
        // AbstractServerSocketAppender requires an implementation of the
        // abstract {@code append} method. For this test we do not need any
        // real behaviour.
        // -----------------------------------------------------------------
        @Override
        protected void append(Object eventObject) {
            // no‑op
        }

        // -----------------------------------------------------------------
        // The start/stop lifecycle methods are also abstract in the hierarchy.
        // -----------------------------------------------------------------
        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        // -----------------------------------------------------------------
        // AbstractServerSocketAppender defines an additional abstract method
        // {@code getPST()} (the ServerSocketFactory).  For the purpose of this
        // test a simple stub returning {@code null} is sufficient.
        // -----------------------------------------------------------------
        @Override
        protected ServerSocketFactory getPST() {
            return null; // stub implementation
        }

        /**
         * Public wrapper that simply forwards to the protected method under test.
         */
        public InetAddress callGetInetAddress() throws UnknownHostException {
            return super.getInetAddress();
        }
    }

    @Test
    public void testGetInetAddress() throws Exception {
        TestAppender appender = new TestAppender();

        // Scenario 1: address not set → should return null
        assertNull("InetAddress should be null when no address is configured",
                appender.callGetInetAddress());

        // Scenario 2: address set to a valid host name / IP
        appender.setAddress("127.0.0.1");
        InetAddress result = appender.callGetInetAddress();

        assertNotNull("InetAddress should not be null when a valid address is configured", result);
        assertEquals("InetAddress should match the configured address",
                InetAddress.getByName("127.0.0.1"), result);
    }
}
