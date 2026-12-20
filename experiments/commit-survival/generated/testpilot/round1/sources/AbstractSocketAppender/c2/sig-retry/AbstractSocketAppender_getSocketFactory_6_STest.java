package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.Socket;
import javax.net.SocketFactory;
import javax.net.ssl.SSLSocketFactory;

/**
 * Tests for the protected {@code getSocketFactory()} method of
 * {@link AbstractSocketAppender}.  A concrete subclass of {@link SocketAppender}
 * (which already implements all abstract members of {@code AbstractSocketAppender})
 * is used so that we only need to expose the protected method for the test.
 */
public class AbstractSocketAppender_getSocketFactory_6_STest {

    /**
     * Concrete test appender that simply delegates to the real
     * {@link SocketAppender} implementation and makes {@code getSocketFactory()}
     * publicly accessible.
     */
    private static class TestAppender extends SocketAppender<Object> {

        /** expose the protected method for the test */
        public SocketFactory getFactory() {
            return super.getSocketFactory();
        }

        /** No real socket communication is needed for these tests. */
        @Override
        protected java.io.OutputStream getOutputStream(Socket socket) throws IOException {
            return null;
        }
    }

    @Test
    public void testGetSocketFactory() {
        // -------------------------------------------------
        // 1. Default non‑SSL: socketFactory is null and SSL is disabled.
        // -------------------------------------------------
        TestAppender nonSslAppender = new TestAppender();
        nonSslAppender.setSsl(false);               // ensure SSL flag is false
        // socketFactory is left null (default)
        SocketFactory nonSslFactory = nonSslAppender.getFactory();
        assertNotNull("Factory should never be null", nonSslFactory);
        // The default factory for non‑SSL is java.net.SocketFactory
        assertEquals("Expected default SocketFactory",
                SocketFactory.getDefault().getClass(),
                nonSslFactory.getClass());

        // -------------------------------------------------
        // 2. Default SSL: socketFactory is null and SSL is enabled.
        // -------------------------------------------------
        TestAppender sslAppender = new TestAppender();
        sslAppender.setSsl(true);                  // enable SSL
        SocketFactory sslFactory = sslAppender.getFactory();
        assertNotNull("Factory should never be null", sslFactory);
        // For SSL the implementation must be a SSLSocketFactory
        assertTrue("Expected an SSLSocketFactory when SSL is enabled",
                sslFactory instanceof SSLSocketFactory);

        // -------------------------------------------------
        // 3. Custom SocketFactory supplied by the user.
        // -------------------------------------------------
        TestAppender customAppender = new TestAppender();
        SocketFactory mockFactory = Mockito.mock(SocketFactory.class);
        customAppender.setSocketFactory(mockFactory); // inject custom factory
        SocketFactory returnedFactory = customAppender.getFactory();
        assertSame("Should return the user‑supplied SocketFactory",
                mockFactory, returnedFactory);
    }
}
