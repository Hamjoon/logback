package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import java.net.Socket;
import java.util.concurrent.Executor;

/**
 * Tests the protected {@code configureClient(RemoteReceiverClient)} method of
 * {@link RemoteReceiverServerRunner}. The method is exercised via a thin
 * subclass that exposes it as {@code public}.
 */
public class RemoteReceiverServerRunner_configureClient_1_STest {

    /** Subclass that makes the protected method accessible for testing. */
    static class TestRunner extends RemoteReceiverServerRunner {
        TestRunner(ServerListener<RemoteReceiverClient> listener,
                   Executor executor,
                   int port) {
            super(listener, executor, port);
        }

        boolean configureClientPublic(RemoteReceiverClient client) {
            return super.configureClient(client);
        }
    }

    /** Concrete client that returns a supplied socket via the protected getter. */
    static class TestClient extends RemoteReceiverClient {
        private final Socket socket;

        TestClient(Socket socket) {
            this.socket = socket;
        }

        @Override
        protected Socket getSocket() {
            return socket;
        }
    }

    @Test
    public void testConfigureClient() throws Exception {
        // Arrange: mock the socket and stub setSoTimeout
        Socket socket = Mockito.mock(Socket.class);
        Mockito.doNothing().when(socket).setSoTimeout(Mockito.anyInt());

        // Create a client that will return the mocked socket
        RemoteReceiverClient client = new TestClient(socket);

        // Mock the dependencies required by RemoteReceiverServerRunner's constructor
        @SuppressWarnings("unchecked")
        ServerListener<RemoteReceiverClient> listener = Mockito.mock(ServerListener.class);
        Executor executor = Mockito.mock(Executor.class);
        int dummyPort = 0; // value is irrelevant for this test

        // Instantiate the runner with the mocked collaborators
        TestRunner runner = new TestRunner(listener, executor, dummyPort);

        // Act: invoke the method under test
        boolean result = runner.configureClientPublic(client);

        // Assert: the method should report success
        assertTrue("configureClient should return true on successful configuration", result);
        // Verify that the socket was indeed configured
        Mockito.verify(socket).setSoTimeout(Mockito.anyInt());
    }
}
