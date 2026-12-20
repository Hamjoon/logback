package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import javax.net.SocketFactory;

import static org.junit.Assert.*;

public class AbstractSocketAppender_getSocketFactory_6_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} that
     * simply exposes the protected {@code getSocketFactory()} method.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op – we only need a concrete class to instantiate.
        }

        /**
         * Public wrapper that delegates to the protected method in the superclass.
         */
        public SocketFactory exposeGetSocketFactory() {
            return super.getSocketFactory();
        }
    }

    @Test
    public void testGetSocketFactory() {
        TestSocketAppender appender = new TestSocketAppender();

        // Invoke the method under test.
        SocketFactory socketFactory = appender.exposeGetSocketFactory();

        // The returned factory must not be null.
        assertNotNull("SocketFactory should not be null", socketFactory);

        // It must be the default SocketFactory instance.
        assertSame("SocketFactory should be the default instance",
                SocketFactory.getDefault(),
                socketFactory);
    }
}
