package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.PostProcessor;
import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.net.Socket;

import static org.junit.Assert.*;

public class AbstractSocketAppender_stop_2_SDTest {

    /**
     * Concrete implementation of {@link AbstractSocketAppender} used only for testing.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        private final String remoteHost;
        private final int remotePort;

        TestSocketAppender(String remoteHost, int remotePort) {
            this.remoteHost = remoteHost;
            this.remotePort = remotePort;
        }

        @Override
        public String getRemoteHost() {
            return remoteHost;
        }

        @Override
        public int getPort() {
            return remotePort;
        }

        // AbstractSocketAppender also declares an abstract method getPST().
        // For the purpose of this test we can safely return null – the
        // default behaviour of AbstractSocketAppender tolerates a null post‑processor.
        @Override
        public PostProcessor<Object> getPST() {
            return null;
        }

        // No other abstract methods need to be implemented.
    }

    @Test
    public void testStop() throws Exception {
        // Set up a dummy server that will accept the connection from the appender.
        try (ServerSocket serverSocket = new ServerSocket(0)) { // 0 => any free port
            int port = serverSocket.getLocalPort();

            // Create and start the appender – it should open a socket to the server.
            TestSocketAppender appender = new TestSocketAppender("localhost", port);
            appender.setContext(new ContextBase());
            appender.start();

            // Ensure the server side accepts the connection so the client socket is fully established.
            try (Socket serverSide = serverSocket.accept()) {
                // Verify that the appender is started and holds a non‑null socket.
                assertTrue("Appender should be started", appender.isStarted());

                // Use reflection to obtain the protected 'socket' field from AbstractSocketAppender.
                Field socketField = AbstractSocketAppender.class.getDeclaredField("socket");
                socketField.setAccessible(true);
                Socket clientSocket = (Socket) socketField.get(appender);
                assertNotNull("Appender's socket should not be null after start()", clientSocket);
                assertFalse("Client socket should be open before stop()", clientSocket.isClosed());

                // Invoke stop() – this should close the socket and mark the appender as stopped.
                appender.stop();

                // After stop, the appender must report not started.
                assertFalse("Appender should be stopped", appender.isStarted());

                // The socket must be closed. CloseUtil is used internally, but we can check the socket state directly.
                assertTrue("Client socket should be closed after stop()", clientSocket.isClosed());

                // The server side socket should also be closed as a consequence of the client closing.
                // (It may be closed by the OS; we just ensure no exception is thrown when checking.)
                assertTrue("Server side socket should be closed after client close",
                        serverSide.isClosed() || serverSide.isInputShutdown());
            }
        }
    }
}
