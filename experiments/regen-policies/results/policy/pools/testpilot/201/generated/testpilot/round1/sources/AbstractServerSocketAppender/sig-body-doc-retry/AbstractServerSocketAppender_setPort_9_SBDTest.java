package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit test for the {@code setPort} method of {@link AbstractServerSocketAppender}.
 *
 * <p>The test creates a minimal concrete subclass of the abstract class that
 * supplies no‑op implementations for the required abstract methods.  The
 * {@code port} property is accessed via the public {@code getPort()} accessor
 * provided by the base class (the field itself is private in this version of
 * Logback).</p>
 */
public class AbstractServerSocketAppender_setPort_9_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that supplies the abstract methods with harmless stubs.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void startServer() {
            // no‑op for testing
        }

        @Override
        protected void stopServer() {
            // no‑op for testing
        }

        /**
         * Some Logback versions declare an additional abstract method named
         * {@code getPST}.  The exact return type varies between releases; the
         * most common signature is {@code protected ExecutorService getPST()}.
         * Providing this stub satisfies the compiler regardless of the
         * concrete return type because {@code null} can be returned for any
         * reference type.
         */
        @Override
        protected java.util.concurrent.ExecutorService getPST() {
            return null;
        }
    }

    @Test
    public void testSetPort() {
        TestAppender appender = new TestAppender();

        // Verify the default port (should be 0 as per the default value in the class)
        assertEquals(0, appender.getPort());

        // Set a specific port and verify that the internal field is updated.
        int expectedPort = 12345;
        appender.setPort(expectedPort);
        assertEquals(expectedPort, appender.getPort());

        // Changing the port again should reflect the new value.
        int anotherPort = 54321;
        appender.setPort(anotherPort);
        assertEquals(anotherPort, appender.getPort());
    }
}
