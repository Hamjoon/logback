package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.net.InetAddress;
import java.net.UnknownHostException;

import static org.junit.Assert.assertEquals;

/**
 * Test for {@link AbstractServerSocketAppender#getInetAddress()}.
 */
public class AbstractServerSocketAppender_getInetAddress_7_STest {

    /**
     * Concrete subclass that simply exposes the protected {@code getInetAddress()}
     * method for testing purposes and provides the minimal implementations required
     * by {@link AbstractServerSocketAppender}.
     */
    private static class TestableAppender extends AbstractServerSocketAppender<Object> {

        /** No‑op implementation of the {@code start} lifecycle method. */
        @Override
        public void start() {
            // nothing to start for this test
        }

        /** No‑op implementation of the {@code stop} lifecycle method. */
        @Override
        public void stop() {
            // nothing to stop for this test
        }

        /**
         * {@link AbstractServerSocketAppender} declares an abstract
         * {@code getPST()} method that returns its internal
         * {@code ProtocolServerThread}.  For the purpose of this test the
         * method can safely return {@code null}.
         */
        @Override
        protected ProtocolServerThread getPST() {
            return null;
        }

        /**
         * Public wrapper that delegates to the protected {@code getInetAddress()}
         * method under test.
         *
         * @return the {@link InetAddress} resolved from the configured remote host
         * @throws UnknownHostException if the host cannot be resolved
         */
        public InetAddress publicGetInetAddress() throws UnknownHostException {
            return super.getInetAddress();
        }

        /**
         * Expose a way to set the remote host for the test.  The original
         * {@code AbstractServerSocketAppender} provides a public setter, but
         * some versions do not; setting the protected field directly works
         * for all versions.
         *
         * @param host the host name or IP address to use
         */
        public void setRemoteHost(String host) {
            this.remoteHost = host;
        }
    }

    @Test
    public void testGetInetAddress() throws UnknownHostException {
        // Arrange
        TestableAppender appender = new TestableAppender();
        appender.setRemoteHost("127.0.0.1");

        // Act
        InetAddress result = appender.publicGetInetAddress();

        // Assert
        InetAddress expected = InetAddress.getByName("127.0.0.1");
        assertEquals("InetAddress should correspond to the configured remote host",
                     expected, result);
    }
}
