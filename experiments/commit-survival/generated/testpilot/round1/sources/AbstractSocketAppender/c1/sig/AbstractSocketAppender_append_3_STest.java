package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.net.Socket;

import static org.junit.Assert.*;

public class AbstractSocketAppender_append_3_STest {

    // Concrete subclass exposing the protected append method
    private static class TestAppender extends AbstractSocketAppender<String> {
        TestAppender(PreSerializationTransformer<String> layout) {
            this.layout = layout;
        }

        @Override
        protected void startInternal() {
            // suppress real connection logic
        }

        // expose protected append for testing
        void publicAppend(String event) {
            super.append(event);
        }
    }

    @Test
    public void testAppend() throws Exception {
        // --- arrange ---------------------------------------------------------
        byte[] expectedBytes = "test-message".getBytes("UTF-8");

        @SuppressWarnings("unchecked")
        PreSerializationTransformer<String> mockTransformer = (PreSerializationTransformer<String>) Mockito.mock(PreSerializationTransformer.class);
        Mockito.when(mockTransformer.transform(Mockito.anyString())).thenReturn(expectedBytes);

        OutputStream mockOut = Mockito.mock(OutputStream.class);
        Socket mockSocket = Mockito.mock(Socket.class);
        Mockito.when(mockSocket.getOutputStream()).thenReturn(mockOut);

        TestAppender appender = new TestAppender(mockTransformer);
        // inject the mocked socket (field is protected in AbstractSocketAppender)
        appender.socket = mockSocket;

        // start the appender (calls startInternal which we overrode to do nothing)
        appender.start();

        // --- act -------------------------------------------------------------
        appender.publicAppend("any-event");

        // --- assert ----------------------------------------------------------
        // verify that the transformed bytes were written and flushed
        Mockito.verify(mockOut).write(expectedBytes);
        Mockito.verify(mockOut).flush();
    }
}
