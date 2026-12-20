package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.CloseUtil;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractSocketAppender#start()}.
 */
public class AbstractSocketAppender_start_1_SDTest {

    @Test
    public void testStart() {
        // Mock the SocketConnector that AbstractSocketAppender creates.
        SocketConnector mockConnector = Mockito.mock(SocketConnector.class);

        // Concrete appender that returns the mocked connector.
        TestAppender appender = new TestAppender(mockConnector);
        appender.setContext(new ContextBase());   // required for addError / start()
        appender.setRemoteHost("localhost");
        appender.setPort(12345);

        // Invoke the method under test.
        appender.start();

        // The appender should be marked as started.
        assertTrue("Appender should be started", appender.isStarted());

        // Verify that the connector was configured and started.
        Mockito.verify(mockConnector).setContext(Mockito.any(Context.class));
        Mockito.verify(mockConnector).setRemoteHost("localhost");
        Mockito.verify(mockConnector).setPort(12345);
        Mockito.verify(mockConnector).start();
    }

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * that supplies a mocked {@link SocketConnector}.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {
        private final SocketConnector connector;

        TestAppender(SocketConnector connector) {
            this.connector = connector;
        }

        @Override
        protected SocketConnector createConnector() {
            return connector;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for this test.
        }
    }
}
