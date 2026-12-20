package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.Socket;
import java.net.SocketFactory;
import javax.net.ssl.SSLSocketFactory;

import static org.junit.Assert.*;

public class AbstractSocketAppender_getSocketFactory_6_STest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for testing the protected {@code getSocketFactory()} method.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {
        @Override
        protected java.io.OutputStream getOutputStream(Socket socket) throws IOException {
            // No real socket communication is needed for this test.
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
        SocketFactory nonSslFactory = nonSslAppender.getSocketFactory();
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
        SocketFactory sslFactory = sslAppender.getSocketFactory();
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
        SocketFactory returnedFactory = customAppender.getSocketFactory();
        assertSame("Should return the user‑supplied SocketFactory",
                mockFactory, returnedFactory);
    }
}
