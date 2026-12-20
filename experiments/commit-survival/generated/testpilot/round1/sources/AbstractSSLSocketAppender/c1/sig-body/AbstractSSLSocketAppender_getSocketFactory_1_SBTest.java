package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.SocketFactory;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.sameInstance;

/**
 * Tests the protected {@code getSocketFactory()} method of {@link AbstractSSLSocketAppender}.
 */
public class AbstractSSLSocketAppender_getSocketFactory_1_SBTest {

    /**
     * A minimal concrete implementation of {@link AbstractSSLSocketAppender}
     * that exposes a setter for the {@code socketFactory} field.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {

        @Override
        protected String getRemoteHost() {
            return "localhost";
        }

        @Override
        protected int getPort() {
            return 0;
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }

        /** Allows the test to inject a mock {@link SocketFactory}. */
        public void setSocketFactory(SocketFactory factory) {
            this.socketFactory = factory;
        }
    }

    @Test
    public void testGetSocketFactory() {
        // Arrange: create a mock SocketFactory and a test appender
        SocketFactory mockFactory = Mockito.mock(SocketFactory.class);
        TestAppender appender = new TestAppender();

        // Pre‑condition: the socket factory should be null before we set it
        assertThat(appender.getSocketFactory(), sameInstance(null));

        // Act: inject the mock factory and retrieve it via the protected getter
        appender.setSocketFactory(mockFactory);
        SocketFactory retrieved = appender.getSocketFactory();

        // Assert: the retrieved instance is exactly the one we injected
        assertThat(retrieved, sameInstance(mockFactory));
    }
}
