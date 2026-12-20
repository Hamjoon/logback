package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test for {@link AbstractServerSocketAppender#setPort(int)}.
 */
public class AbstractServerSocketAppender_setPort_9_SBDTest {

    @Test
    public void testSetPort() {
        // Create a minimal concrete subclass of the abstract class.
        AbstractServerSocketAppender<Object> appender = new AbstractServerSocketAppender<Object>() {
            @Override
            protected void startServer() {
                // no‑op for test
            }

            @Override
            protected void stopServer() {
                // no‑op for test
            }

            @Override
            protected void postProcessEvent(Object event) {
                // no‑op for test
            }

            // The abstract method introduced in newer Logback versions.
            @Override
            protected ProtocolServer getPST() {
                // Return null because the test does not need a real server.
                return null;
            }
        };

        // Verify the default port (should be 0 before any explicit setting).
        assertEquals(0, getPort(appender));

        // Set a new port and verify that the internal field is updated.
        int newPort = 12345;
        appender.setPort(newPort);
        assertEquals(newPort, getPort(appender));
    }

    /**
     * Helper that uses reflection to read the protected {@code port} field
     * from {@link AbstractServerSocketAppender}.
     */
    private static int getPort(AbstractServerSocketAppender<?> appender) {
        try {
            Field portField = AbstractServerSocketAppender.class.getDeclaredField("port");
            portField.setAccessible(true);
            return portField.getInt(appender);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access port field", e);
        }
    }
}
