package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.net.InetAddress;
import java.net.UnknownHostException;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getInetAddress_7_STest {

    /**
     * Concrete subclass that simply exposes the protected {@code getInetAddress()}
     * method for testing purposes.
     */
    private static class TestableAppender extends AbstractServerSocketAppender<Object> {

        // AbstractServerSocketAppender does not require any additional abstract
        // methods to be implemented for this test, but we provide empty
        // implementations of start/stop to satisfy the AppenderBase contract.
        @Override
        public void start() {
            // no‑op for test
        }

        @Override
        public void stop() {
            // no‑op for test
        }

        /**
         * Public wrapper that delegates to the protected method under test.
         */
        public InetAddress publicGetInetAddress() throws UnknownHostException {
            return super.getInetAddress();
        }
    }

    @Test
    public void testGetInetAddress() throws Exception {
        // Arrange: create the testable appender and configure a known remote host.
        TestableAppender appender = new TestableAppender();
        // The AbstractServerSocketAppender provides a setter for the remote host.
        // If the setter name differs in the actual Logback version, adjust accordingly.
        appender.setRemoteHost("127.0.0.1");

        // Act: invoke the protected method via the public wrapper.
        InetAddress result = appender.publicGetInetAddress();

        // Assert: the returned address must match the address resolved from the
        // configured host name.
        InetAddress expected = InetAddress.getByName("127.0.0.1");
        assertEquals("InetAddress should correspond to the configured remote host",
                     expected, result);
    }
}
