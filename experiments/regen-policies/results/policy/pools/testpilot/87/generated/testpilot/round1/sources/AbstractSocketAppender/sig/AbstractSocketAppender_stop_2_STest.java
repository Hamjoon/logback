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

import java.io.IOException;
import java.io.Writer;
import java.net.Socket;

/**
 * Tests the {@link AbstractSocketAppender#stop()} implementation.
 */
public class AbstractSocketAppender_stop_2_STest {

    /**
     * A minimal concrete implementation of {@link AbstractSocketAppender}
     * that allows us to inject a mock {@link Socket} and {@link Writer}
     * for verification.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        // expose setters for the protected fields used by stop()
        void setSocket(Socket socket) {
            this.socket = socket;
        }

        void setWriter(Writer writer) {
            this.writer = writer;
        }

        // -----------------------------------------------------------------
        // Abstract methods – they are not used in this test, so we return
        // harmless defaults.
        // -----------------------------------------------------------------
        @Override
        public String getRemoteHost() {
            return null;
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        public String getRemoteAddress() {
            return null;
        }

        @Override
        public int getRemotePort() {
            return 0;
        }

        @Override
        public String getRemoteHostName() {
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op for this test
        }

        @Override
        public void start() {
            // we deliberately do not call super.start() because the
            // start logic would try to open a real socket.
            this.started = true;
        }
    }

    @Test
    public void testStop() throws IOException {
        // Arrange – create the appender and inject mocked resources
        TestSocketAppender appender = new TestSocketAppender();

        Socket mockSocket = Mockito.mock(Socket.class);
        Writer mockWriter = Mockito.mock(Writer.class);

        appender.setSocket(mockSocket);
        appender.setWriter(mockWriter);
        appender.start(); // set started flag to true

        // Act – invoke the method under test
        appender.stop();

        // Assert – verify that resources are closed and the appender is stopped
        Mockito.verify(mockSocket, Mockito.times(1)).close();
        Mockito.verify(mockWriter, Mockito.times(1)).close();
        assertFalse("Appender should no longer be started after stop()", appender.isStarted());

        // Calling stop a second time must be safe (no additional close attempts)
        appender.stop();
        Mockito.verifyNoMoreInteractions(mockSocket, mockWriter);
    }
}
