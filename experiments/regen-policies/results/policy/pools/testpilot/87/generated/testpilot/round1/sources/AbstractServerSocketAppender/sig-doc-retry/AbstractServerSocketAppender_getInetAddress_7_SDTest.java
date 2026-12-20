package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.ServerSocket;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link AbstractServerSocketAppender#getInetAddress()}.
 */
public class AbstractServerSocketAppender_getInetAddress_7_SDTest {

    /**
     * A minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required for instantiating the abstract class.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        // a dummy ServerSocket required for the abstract getPST() method
        private ServerSocket dummySocket = null;

        @Override
        protected void startServer() {
            // no‑op for testing
        }

        @Override
        protected void stopServer() {
            // no‑op for testing
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }

        @Override
        protected ServerSocket getPST() {
            // return the dummy socket (null is acceptable for this test)
            return dummySocket;
        }
    }

    @Test
    public void testGetInetAddress() throws Exception {
        // Arrange: create the appender and inject a known InetAddress via reflection
        TestAppender appender = new TestAppender();
        InetAddress expected = InetAddress.getByName("127.0.0.1");

        Field addressField = AbstractServerSocketAppender.class.getDeclaredField("address");
        addressField.setAccessible(true);
        addressField.set(appender, expected);

        // Act: retrieve the address using the protected method
        InetAddress actual = appender.getInetAddress();

        // Assert: the returned address matches the one we injected
        assertEquals("The InetAddress returned by getInetAddress() should match the injected value",
                expected, actual);
    }
}
