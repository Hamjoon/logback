package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.net.SocketFactory;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getSocketFactory_6_SDTest {

    /**
     * Concrete subclass of {@link AbstractSocketAppender} that exposes the protected
     * {@code getSocketFactory()} method for testing.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only interested in the socket factory logic.
        }

        /**
         * Exposes the protected {@code getSocketFactory()} method.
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
