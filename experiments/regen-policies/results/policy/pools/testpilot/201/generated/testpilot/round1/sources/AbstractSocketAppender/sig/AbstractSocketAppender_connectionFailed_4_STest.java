package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.CloseUtil;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link AbstractSocketAppender#connectionFailed(SocketConnector, Exception)}.
 */
public class AbstractSocketAppender_connectionFailed_4_STest {

    @Test
    public void testConnectionFailed() {
        // Arrange – a mocked connector that returns a known host/port
        SocketConnector connector = Mockito.mock(SocketConnector.class);
        Mockito.when(connector.getRemoteHost()).thenReturn("example.com");
        Mockito.when(connector.getPort()).thenReturn(9999);

        // The exception that will be passed to the method under test
        RuntimeException cause = new RuntimeException("boom");

        // Create a concrete appender instance and spy on it so we can verify addError()
        TestSocketAppender appender = new TestSocketAppender();
        TestSocketAppender spy = Mockito.spy(appender);

        // Act – invoke the method under test
        spy.connectionFailed(connector, cause);

        // Assert – verify that addError was called with the expected message and exception
        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);
        Mockito.verify(spy).addError(messageCaptor.capture(), Mockito.eq(cause));

        String expectedMessage = "Failed to connect to example.com:9999";
        assertEquals(expectedMessage, messageCaptor.getValue());
    }

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for instantiating the abstract class in the test.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for this test
        }

        @Override
        public String getRemoteHost() {
            // Not used in this test
            return "unused";
        }

        @Override
        public int getPort() {
            // Not used in this test
            return 0;
        }

        @Override
        protected Encoder<Object> buildEncoder() {
            // Encoder is irrelevant for the connectionFailed test
            return null;
        }
    }
}
