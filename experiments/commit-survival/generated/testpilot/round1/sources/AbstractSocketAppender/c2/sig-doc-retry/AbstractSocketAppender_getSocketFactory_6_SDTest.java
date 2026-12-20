package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import javax.net.SocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Fixed test for {@link AbstractSocketAppender#getSocketFactory()}.
 *
 * <p>The original test failed because:
 * <ul>
 *   <li>It imported {@code java.net.SocketFactory}, which does not exist. The correct
 *       class is {@code javax.net.SocketFactory}.</li>
 *   <li>The overridden {@code getRemoteHost()} and {@code getPort()} methods had
 *       weaker (protected) visibility than the abstract methods in {@code
 *       AbstractSocketAppender} (which are {@code public}).</li>
 *   <li>{@code AbstractSocketAppender} also declares an abstract {@code getPST()}
 *       method that was not implemented.</li>
 * </ul>
 * The test below addresses all of these issues.
 */
public class AbstractSocketAppender_getSocketFactory_6_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for instantiation in the test.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        /** Required by {@link AbstractSocketAppender}. */
        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        /** Required by {@link AbstractSocketAppender}. */
        @Override
        public int getPort() {
            return 0; // dummy – we never open a real socket
        }

        /**
         * Required abstract method that is not used by this test.
         * The real implementation returns a pattern string; returning {@code null}
         * is sufficient for compilation.
         */
        @Override
        public String getPST() {
            return null;
        }

        /** Expose the protected {@code getSocketFactory()} for the test. */
        SocketFactory exposeSocketFactory() {
            return getSocketFactory();
        }
    }

    @Test
    public void testGetSocketFactory() {
        TestSocketAppender appender = new TestSocketAppender();

        // Invoke the method under test
        SocketFactory socketFactory = appender.exposeSocketFactory();

        // Verify that a non‑null factory is returned
        assertNotNull("SocketFactory should not be null", socketFactory);

        // Verify that the returned factory is the platform default
        SocketFactory defaultFactory = SocketFactory.getDefault();
        assertSame("SocketFactory should be the platform default instance",
                defaultFactory, socketFactory);
    }
}
