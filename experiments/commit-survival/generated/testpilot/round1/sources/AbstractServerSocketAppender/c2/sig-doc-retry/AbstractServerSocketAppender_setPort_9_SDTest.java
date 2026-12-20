package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.AbstractServerSocketAppender;
import org.junit.Test;
import static org.junit.Assert.*;

import java.net.ServerSocket;

/**
 * Fixed test for {@link AbstractServerSocketAppender#setPort(int)}.
 * <p>
 * The original test failed because {@code AbstractServerSocketAppender}
 * declares an additional abstract method {@code getPST()} that was not
 * implemented in the concrete test subclass.  The test subclass now
 * provides a minimal implementation of that method (returning {@code null}),
 * which is sufficient for the purpose of exercising the {@code setPort}
 * logic.
 * </p>
 */
public class AbstractServerSocketAppender_setPort_9_SDTest {

    @Test
    public void testSetPort() throws Exception {
        // Create a concrete instance of the abstract class
        TestServerSocketAppender appender = new TestServerSocketAppender();

        // Verify the default port (should be 0 as per Logback's implementation)
        assertEquals(0, appender.getPortViaReflection());

        // Set a positive port and verify
        appender.setPort(12345);
        assertEquals(12345, appender.getPortViaReflection());

        // Set port to 0 (meaning any available port) and verify
        appender.setPort(0);
        assertEquals(0, appender.getPortViaReflection());

        // Set a negative port value – the setter does not validate the range,
        // it simply assigns the value. Verify that the assignment occurs.
        appender.setPort(-1);
        assertEquals(-1, appender.getPortViaReflection());
    }

    /**
     * Minimal concrete subclass of {@link AbstractServerSocketAppender}
     * used for testing.
     */
    private static class TestServerSocketAppender extends AbstractServerSocketAppender<Object> {

        @Override
        public void start() {
            // No‑op for test
        }

        @Override
        public void stop() {
            // No‑op for test
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for test
        }

        /**
         * The abstract {@code getPST()} method (introduced in newer Logback
         * versions) must be implemented.  For the purposes of this test the
         * method can simply return {@code null} because the test never uses
         * the server socket.
         *
         * @return {@code null} – a dummy {@link ServerSocket}
         */
        @Override
        protected ServerSocket getPST() {
            return null;
        }

        /**
         * Retrieves the value of the private {@code port} field via reflection.
         *
         * @return the current port value stored in the appender
         * @throws Exception if reflection fails
         */
        int getPortViaReflection() throws Exception {
            java.lang.reflect.Field portField = AbstractServerSocketAppender.class.getDeclaredField("port");
            portField.setAccessible(true);
            return (int) portField.get(this);
        }
    }
}
