package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.AbstractServerSocketAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.lang.reflect.Method;

/**
 * Tests for {@link AbstractServerSocketAppender#getInetAddress()}.
 */
public class AbstractServerSocketAppender_getInetAddress_7_STest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that allows us to instantiate the abstract class.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {
        // The abstract method that must be provided; it is not used in this test.
        @Override
        protected javax.net.ServerSocketFactory getServerSocketFactory() {
            return null;
        }
    }

    @Test
    public void testGetInetAddress() throws Exception {
        // Arrange: create the concrete appender and configure the remote host.
        TestAppender appender = new TestAppender();
        // The protected field "remoteHost" is set via the public setter defined in the superclass.
        appender.setRemoteHost("127.0.0.1");

        // Act: invoke the protected getInetAddress() method via reflection.
        Method getInetAddressMethod = AbstractServerSocketAppender.class
                .getDeclaredMethod("getInetAddress");
        getInetAddressMethod.setAccessible(true);
        InetAddress result = (InetAddress) getInetAddressMethod.invoke(appender);

        // Assert: the returned address matches the expected loop‑back address.
        assertNotNull("InetAddress should not be null", result);
        InetAddress expected = InetAddress.getByName("127.0.0.1");
        assertEquals("InetAddress should correspond to the configured remote host",
                expected, result);
    }
}
