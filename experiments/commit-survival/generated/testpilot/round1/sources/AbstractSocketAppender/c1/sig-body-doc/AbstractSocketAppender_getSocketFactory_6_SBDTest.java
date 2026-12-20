package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import javax.net.SocketFactory;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;

import static org.junit.Assert.*;

public class AbstractSocketAppender_getSocketFactory_6_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} that
     * simply returns a dummy {@link OutputStream}. It also exposes the protected
     * {@code getSocketFactory()} method as public so the test can invoke it.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        private final OutputStream dummyStream = new ByteArrayOutputStream();

        @Override
        protected OutputStream getOutputStream() {
            return dummyStream;
        }

        /**
         * Expose the protected method for testing.
         */
        public SocketFactory getSocketFactoryPublic() {
            return super.getSocketFactory();
        }
    }

    @Test
    public void testGetSocketFactory() {
        TestSocketAppender appender = new TestSocketAppender();

        // Invoke the method under test
        SocketFactory socketFactory = appender.getSocketFactoryPublic();

        // The returned factory must not be null
        assertNotNull("SocketFactory should not be null", socketFactory);

        // It should be the platform default factory
        SocketFactory defaultFactory = SocketFactory.getDefault();

        // The class of the returned factory must match the default's class
        assertEquals("Returned SocketFactory should be of the same type as the default",
                defaultFactory.getClass(), socketFactory.getClass());

        // In the standard JDK implementation the default factory is a singleton,
        // so the instances should be identical.
        assertSame("Returned SocketFactory should be the same instance as the default",
                defaultFactory, socketFactory);
    }
}
