package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.SocketFactory;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractSSLSocketAppender#getSocketFactory()}.
 */
public class AbstractSSLSocketAppender_getSocketFactory_1_SBTest {

    /**
     * A minimal concrete implementation of {@link AbstractSSLSocketAppender}
     * that allows us to set the protected {@code socketFactory} field.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        /** Allows the test to inject a mock {@link SocketFactory}. */
        void setSocketFactory(SocketFactory sf) {
            this.socketFactory = sf;
        }
    }

    @Test
    public void testGetSocketFactory() {
        // Arrange: create the appender and a mock SocketFactory
        TestAppender appender = new TestAppender();
        SocketFactory mockFactory = Mockito.mock(SocketFactory.class);

        // Act: inject the mock and retrieve it via the protected getter
        appender.setSocketFactory(mockFactory);
        SocketFactory retrievedFactory = appender.getSocketFactory();

        // Assert: the retrieved instance is exactly the one we injected
        assertSame("The socket factory returned by getSocketFactory() should be the one set earlier",
                mockFactory, retrievedFactory);
    }
}
