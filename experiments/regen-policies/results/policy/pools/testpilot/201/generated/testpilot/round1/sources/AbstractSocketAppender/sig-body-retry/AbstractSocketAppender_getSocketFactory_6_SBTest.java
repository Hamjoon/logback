package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import javax.net.SocketFactory;
import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;

public class AbstractSocketAppender_getSocketFactory_6_SBTest {

    /**
     * Concrete subclass that exposes the protected {@code getSocketFactory()} method
     * for testing purposes and implements the abstract members of {@link AbstractSocketAppender}.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: this appender is only used to test the socket‑factory accessor.
        }

        /**
         * {@link AbstractSocketAppender} declares an abstract {@code getPST()} method.
         * For the purpose of this test we can return {@code null} because the
         * method is never invoked.
         */
        @Override
        protected OutputStream getPST() throws IOException {
            return null;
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
