package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.net.InetAddress;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getInetAddress_7_SDTest {

    /**
     * Concrete subclass exposing the protected {@code getInetAddress()} method.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {
        @Override
        public void onMessageReceived(Object event) {
            // No‑op for testing
        }

        /**
         * Public wrapper that simply delegates to the protected method in the superclass.
         */
        public InetAddress getInetAddressPublic() throws Exception {
            return super.getInetAddress();
        }
    }

    @Test
    public void testGetInetAddress() throws Exception {
        // Arrange: create the concrete appender and inject a known address value.
        TestAppender appender = new TestAppender();

        // The field name used by AbstractServerSocketAppender to store the bind address is "address".
        // Use reflection to set it to a deterministic value.
        Field addressField = AbstractServerSocketAppender.class.getDeclaredField("address");
        addressField.setAccessible(true);
        addressField.set(appender, "127.0.0.1");

        // Act: invoke the protected method via the public wrapper.
        InetAddress inet = appender.getInetAddressPublic();

        // Assert: the returned InetAddress must correspond to the injected address.
        assertNotNull("InetAddress should not be null", inet);
        assertEquals("127.0.0.1", inet.getHostAddress());
    }
}
