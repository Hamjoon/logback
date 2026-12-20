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

/**
 * Test for {@link AbstractSocketAppender#setRemoteHost(String)}.
 */
public class AbstractSocketAppender_setRemoteHost_7_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for instantiating the abstract class.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        @Override
        public void start() {
            // No‑op for testing
        }

        @Override
        public void stop() {
            // No‑op for testing
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        // The following methods are optional overrides to keep the compiler happy
        @Override
        protected void startAppender() {
            // No‑op for testing
        }

        @Override
        protected void stopAppender() {
            // No‑op for testing
        }

        @Override
        protected void closeOutputStream() {
            // No‑op for testing
        }

        @Override
        protected void postProcessConnection() {
            // No‑op for testing
        }

        @Override
        protected void preProcessConnection() {
            // No‑op for testing
        }

        @Override
        protected void buildEncoder() {
            // No‑op for testing
        }

        @Override
        protected void buildLayout() {
            // No‑op for testing
        }

        @Override
        protected void buildEventEvaluator() {
            // No‑op for testing
        }

        @Override
        protected void buildRemoteHostResolver() {
            // No‑op for testing
        }

        @Override
        protected void buildPreSerializationTransformer() {
            // No‑op for testing
        }

        @Override
        protected void buildConnectionSource() {
            // No‑op for testing
        }

        @Override
        protected void buildSocketConnector() {
            // No‑op for testing
        }

        @Override
        protected void buildReconnectionDelay() {
            // No‑op for testing
        }

        @Override
        protected void buildQueueFactory() {
            // No‑op for testing
        }

        @Override
        protected void buildQueue() {
            // No‑op for testing
        }

        @Override
        protected void buildAppender() {
            // No‑op for testing
        }

        @Override
        protected void buildEncoderIfNecessary() {
            // No‑op for testing
        }

        @Override
        protected void buildLayoutIfNecessary() {
            // No‑op for testing
        }

        @Override
        protected void buildEventEvaluatorIfNecessary() {
            // No‑op for testing
        }

        @Override
        protected void buildRemoteHostResolverIfNecessary() {
            // No‑op for testing
        }

        @Override
        protected void buildPreSerializationTransformerIfNecessary() {
            // No‑op for testing
        }

        @Override
        protected void buildConnectionSourceIfNecessary() {
            // No‑op for testing
        }

        @Override
        protected void buildSocketConnectorIfNecessary() {
            // No‑op for testing
        }

        @Override
        protected void buildReconnectionDelayIfNecessary() {
            // No‑op for testing
        }

        @Override
        protected void buildQueueFactoryIfNecessary() {
            // No‑op for testing
        }

        @Override
        protected void buildQueueIfNecessary() {
            // No‑op for testing
        }
    }

    @Test
    public void testSetRemoteHost() {
        TestAppender appender = new TestAppender();

        String expectedHost = "example.com";
        appender.setRemoteHost(expectedHost);

        // AbstractSocketAppender provides a public getter for the host.
        assertEquals("Remote host should be set correctly via setRemoteHost",
                expectedHost, appender.getRemoteHost());
    }
}
