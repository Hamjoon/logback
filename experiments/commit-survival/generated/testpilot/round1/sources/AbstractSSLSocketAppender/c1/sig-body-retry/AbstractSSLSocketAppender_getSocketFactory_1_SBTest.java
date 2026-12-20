package ch.qos.logback.core.net;

import org.junit.Test;
import org.mockito.Mockito;

import javax.net.SocketFactory;
import java.lang.reflect.Field;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.sameInstance;

/**
 * Tests the protected {@code getSocketFactory()} method of {@link AbstractSSLSocketAppender}.
 */
public class AbstractSSLSocketAppender_getSocketFactory_1_SBTest {

    /**
     * A minimal concrete implementation of {@link AbstractSSLSocketAppender}
     * that satisfies all abstract contracts.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        public PostProcessor<Object> getPST() {
            // No post‑processing needed for this test
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }
    }

    @Test
    public void testGetSocketFactory() throws Exception {
        // Arrange: create a mock SocketFactory and a test appender
        SocketFactory mockFactory = Mockito.mock(SocketFactory.class);
        TestAppender appender = new TestAppender();

        // Pre‑condition: the socket factory should be null before we set it
        assertThat(appender.getSocketFactory(), sameInstance(null));

        // Use reflection to inject the mock factory into the private field
        Field sfField = AbstractSSLSocketAppender.class.getDeclaredField("socketFactory");
        sfField.setAccessible(true);
        sfField.set(appender, mockFactory);

        // Act: retrieve the factory via the protected getter
        SocketFactory retrieved = appender.getSocketFactory();

        // Assert: the retrieved instance is exactly the one we injected
        assertThat(retrieved, sameInstance(mockFactory));
    }
}
