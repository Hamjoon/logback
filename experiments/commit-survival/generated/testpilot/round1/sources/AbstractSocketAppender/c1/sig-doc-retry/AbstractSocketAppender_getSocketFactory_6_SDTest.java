package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.CloseUtil;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import javax.net.SocketFactory;

/**
 * Tests for {@link AbstractSocketAppender#getSocketFactory()}.
 */
public class AbstractSocketAppender_getSocketFactory_6_SDTest {

    // Minimal concrete implementation of the abstract class for testing purposes.
    private static class TestAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op for test
        }

        /**
         * Provide a trivial {@link PreSerializationTransformer} implementation
         * required by {@link AbstractSocketAppender}.
         */
        @Override
        public PreSerializationTransformer<Object> getPST() {
            return new PreSerializationTransformer<Object>() {
                @Override
                public Object transform(Object event) {
                    // In this test we simply return the event unchanged.
                    return event;
                }
            };
        }

        /**
         * Expose the protected {@code setSocketFactory} method so the test can
         * inject a custom {@link SocketFactory}.
         */
        @Override
        public void setSocketFactory(SocketFactory socketFactory) {
            super.setSocketFactory(socketFactory);
        }
    }

    @Test
    public void testGetSocketFactory() {
        TestAppender appender = new TestAppender();

        // 1. When no custom factory is set, the default factory should be returned.
        SocketFactory defaultFactory = appender.getSocketFactory();
        assertNotNull("Default SocketFactory should not be null", defaultFactory);
        assertSame("Should return the platform default SocketFactory",
                SocketFactory.getDefault(), defaultFactory);

        // 2. After setting a custom factory, getSocketFactory should return that instance.
        SocketFactory customFactory = Mockito.mock(SocketFactory.class);
        appender.setSocketFactory(customFactory);
        SocketFactory returnedFactory = appender.getSocketFactory();
        assertSame("Should return the custom SocketFactory that was set", customFactory, returnedFactory);
    }
}
