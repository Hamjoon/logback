package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import javax.net.SocketFactory;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import ch.qos.logback.core.spi.PostProcessor;

/**
 * Tests for {@link AbstractSSLSocketAppender#getSocketFactory()}.
 */
public class AbstractSSLSocketAppender_getSocketFactory_1_SBTest {

    /**
     * A minimal concrete implementation of {@link AbstractSSLSocketAppender}
     * that satisfies all abstract contracts.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        /**
         * {@inheritDoc}
         * The concrete implementation does not need a post‑processor for this test,
         * so we simply return {@code null}.
         */
        @Override
        protected PostProcessor<Object> getPST() {
            return null;
        }
    }

    @Test
    public void testGetSocketFactory() throws Exception {
        // Arrange: create the appender and a mock SocketFactory
        TestAppender appender = new TestAppender();
        SocketFactory mockFactory = Mockito.mock(SocketFactory.class);

        // Use reflection to inject the mock into the private field of the superclass
        Field sfField = AbstractSSLSocketAppender.class.getDeclaredField("socketFactory");
        sfField.setAccessible(true);
        sfField.set(appender, mockFactory);

        // Act: retrieve the factory via the protected getter
        SocketFactory retrievedFactory = appender.getSocketFactory();

        // Assert: the retrieved instance is exactly the one we injected
        assertSame(
                "The socket factory returned by getSocketFactory() should be the one set earlier",
                mockFactory,
                retrievedFactory
        );
    }
}
