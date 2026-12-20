package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import javax.net.SocketFactory;
import java.io.OutputStream;

/**
 * Fixed test for {@link AbstractSocketAppender#getSocketFactory()}.
 *
 * <p>The original test failed because:
 * <ul>
 *   <li>It imported {@code java.net.SocketFactory}, which does not exist. The correct class is {@code javax.net.SocketFactory}.</li>
 *   <li>{@link AbstractSocketAppender} has an abstract method {@code getPST()} that must be implemented in a concrete subclass.</li>
 * </ul>
 * This version addresses both issues.
 */
public class AbstractSocketAppender_getSocketFactory_6_SDTest {

    /**
     * Concrete subclass of {@link AbstractSocketAppender} that:
     * <ul>
     *   <li>exposes the protected {@code getSocketFactory()} method for testing, and</li>
     *   <li>provides a minimal implementation of the required abstract {@code getPST()} method.</li>
     * </ul>
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only interested in the socket‑factory logic.
        }

        /**
         * Minimal implementation of the abstract {@code getPST()} method.
         * The socket appender does not need a real {@link OutputStream} for this test,
         * so we simply return {@code null}.
         */
        @Override
        protected OutputStream getPST() {
            return null;
        }

        /**
         * Exposes the protected {@code getSocketFactory()} method.
         *
         * @return the {@link SocketFactory} used by the appender
         */
        public SocketFactory exposeGetSocketFactory() {
            return super.getSocketFactory();
        }
    }

    @Test
    public void testGetSocketFactory() {
        TestAppender appender = new TestAppender();
        SocketFactory socketFactory = appender.exposeGetSocketFactory();

        assertNotNull("The socket factory must not be null", socketFactory);
        assertSame("The socket factory should be the platform default",
                SocketFactory.getDefault(), socketFactory);
    }
}
