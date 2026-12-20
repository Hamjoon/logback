package ch.qos.logback.core.net.server;

import org.junit.Test;
import java.net.InetAddress;
import java.net.UnknownHostException;
import static org.junit.Assert.*;

/**
 * Fixed test for {@link AbstractServerSocketAppender#getInetAddress()}.
 *
 * The original test failed because:
 * <ul>
 *   <li>{@code AbstractServerSocketAppender} declares an abstract method {@code getPST()}
 *       that must be implemented by any concrete subclass.</li>
 *   <li>The class does not provide a public {@code setRemoteHost(String)} method,
 *       therefore the test could not compile.</li>
 * </ul>
 * This version supplies a minimal concrete subclass that:
 * <ol>
 *   <li>Implements the required {@code getPST()} method (returning {@code null}
 *       because the test does not need a real server thread).</li>
 *   <li>Exposes a public {@code setRemoteHost(String)} delegating to the protected
 *       field defined in the superclass.</li>
 *   <li>Exposes the protected {@code getInetAddress()} method for verification.</li>
 * </ol>
 */
public class AbstractServerSocketAppender_getInetAddress_7_STest {

    /**
     * Concrete subclass that simply satisfies the abstract contract of
     * {@link AbstractServerSocketAppender} and makes the needed methods visible
     * for the test.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        /** No‑op implementation – the test does not need actual appending. */
        @Override
        protected void append(Object eventObject) {
            // intentionally empty
        }

        /**
         * The abstract method required by {@code AbstractServerSocketAppender}.
         * The real implementation would return a {@code ProtocolServerThread},
         * but for the purpose of this unit test a {@code null} value is sufficient.
         */
        @Override
        protected ProtocolServerThread getPST() {
            return null;
        }

        /** Expose the protected {@code getInetAddress()} for the test. */
        public InetAddress exposeGetInetAddress() throws UnknownHostException {
            return super.getInetAddress();
        }

        /** Public wrapper around the protected {@code remoteHost} field. */
        public void setRemoteHost(String remoteHost) {
            this.remoteHost = remoteHost;
        }
    }

    @Test
    public void testGetInetAddress() throws Exception {
        TestAppender appender = new TestAppender();

        // 1. When a remote host is configured, the method should return the matching InetAddress.
        appender.setRemoteHost("127.0.0.1");
        InetAddress address = appender.exposeGetInetAddress();
        assertNotNull("InetAddress should not be null when remoteHost is set", address);
        assertEquals(InetAddress.getByName("127.0.0.1"), address);

        // 2. When the remote host is cleared (null), the method should return null.
        appender.setRemoteHost(null);
        InetAddress nullAddress = appender.exposeGetInetAddress();
        assertNull("InetAddress should be null when remoteHost is null", nullAddress);
    }
}
