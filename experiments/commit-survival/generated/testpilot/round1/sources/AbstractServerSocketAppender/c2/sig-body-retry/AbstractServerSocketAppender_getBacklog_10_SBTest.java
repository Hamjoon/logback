package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Fixed test for {@link AbstractServerSocketAppender#getBacklog()}.
 *
 * The original test failed because {@link AbstractServerSocketAppender} has an
 * additional abstract method {@code getPST()} that was not overridden in the
 * test's concrete subclass.  By providing a trivial implementation of that
 * method (returning {@code null}) we satisfy the compiler and can focus on
 * exercising the {@code getBacklog()} accessor.
 */
public class AbstractServerSocketAppender_getBacklog_10_SBTest {

    /**
     * Concrete subclass of {@link AbstractServerSocketAppender} that provides
     * no‑op implementations of the abstract server‑related methods, including
     * the previously missing {@code getPST()} method.
     */
    private static class TestAppender extends AbstractServerSocketAppender<String> {

        @Override
        protected void startServer() {
            // no‑op for testing
        }

        @Override
        protected void stopServer() {
            // no‑op for testing
        }

        @Override
        protected void acceptConnections() {
            // no‑op for testing
        }

        /**
         * The original abstract class defines this method to obtain the
         * internal server thread.  For the purpose of this unit test we do not
         * need a real thread, so we simply return {@code null}.
         */
        @Override
        protected ServerThread getPST() {
            return null;
        }
    }

    @Test
    public void testGetBacklog() {
        // Arrange: create the concrete appender and set a known backlog value.
        TestAppender appender = new TestAppender();
        int expectedBacklog = 123;
        appender.setBacklog(expectedBacklog);

        // Act: retrieve the backlog via the method under test.
        int actualBacklog = appender.getBacklog();

        // Assert: the returned value must match the one we set.
        assertEquals(
                "The getBacklog() method should return the value set via setBacklog()",
                expectedBacklog,
                actualBacklog);
    }
}
