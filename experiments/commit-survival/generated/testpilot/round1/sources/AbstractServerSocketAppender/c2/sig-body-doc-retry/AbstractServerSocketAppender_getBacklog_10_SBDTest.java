package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test for {@link AbstractServerSocketAppender#getBacklog()}.
 *
 * The original test failed because {@link AbstractServerSocketAppender}
 * defines additional abstract members (e.g. {@code getPST()}) that were not
 * implemented, and it also provides concrete implementations for
 * {@code getRemoteHost()} and {@code getRemotePort()}, so overriding them
 * with {@code @Override} caused compilation errors.
 *
 * This fixed version supplies the minimal concrete subclass required for the
 * test by implementing only the truly abstract methods and removing the
 * unnecessary {@code @Override} annotations.
 */
public class AbstractServerSocketAppender_getBacklog_10_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required for testing the {@code getBacklog()} method.
     */
    private static class TestServerSocketAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void startServer() {
            // No‑op for test
        }

        @Override
        protected void stopServer() {
            // No‑op for test
        }

        /**
         * The original abstract class also declares {@code getPST()} as abstract.
         * The exact purpose of this method is not relevant for the backlog test,
         * so we provide a simple stub implementation.
         */
        @Override
        protected int getPST() {
            return 0;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for test
        }
    }

    @Test
    public void testGetBacklog() {
        // Verify the default backlog value (as defined by the implementation)
        TestServerSocketAppender defaultAppender = new TestServerSocketAppender();
        int defaultBacklog = defaultAppender.getBacklog();
        // The default in Logback is 0; adjust the assertion if the implementation changes.
        assertEquals(0, defaultBacklog);

        // Set a specific backlog and verify that the getter returns the same value.
        TestServerSocketAppender appender = new TestServerSocketAppender();
        int expectedBacklog = 123;
        appender.setBacklog(expectedBacklog);
        assertEquals(expectedBacklog, appender.getBacklog());
    }
}
