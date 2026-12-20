package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.net.SocketFactory;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getSocketFactory_6_SBTest {

    /**
     * Concrete subclass that exposes the protected {@code getSocketFactory()} method
     * for testing purposes.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: this appender is only used to test the socket‑factory accessor.
        }

        /**
         * Public wrapper around the protected method under test.
         */
        public SocketFactory getSocketFactoryPublic() {
            return super.getSocketFactory();
        }
    }

    @Test
    public void testGetSocketFactory() {
        TestAppender appender = new TestAppender();

        // Invoke the method under test.
        SocketFactory socketFactory = appender.getSocketFactoryPublic();

        // Verify that a non‑null factory is returned.
        assertNotNull("SocketFactory should not be null", socketFactory);

        // Verify that the returned factory is the default one.
        assertSame("SocketFactory should be the default instance",
                SocketFactory.getDefault(),
                socketFactory);
    }
}
