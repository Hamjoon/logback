package ch.qos.logback.core.net.server;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Tests the {@code accept(ClientVisitor<T>)} method of {@link ConcurrentServerRunner}.
 */
public class ConcurrentServerRunner_accept_4_SDTest {

    /**
     * Minimal {@link Client} implementation used only for the test.
     */
    static class DummyClient implements Client {
        private final Socket socket;

        DummyClient(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            // no‑op – the test does not need any real behaviour
        }
    }

    /**
     * Concrete {@link ConcurrentServerRunner} that returns a pre‑created {@link DummyClient}
     * instance. This allows us to avoid dealing with the abstract nature of the original class.
     */
    static class TestRunner extends ConcurrentServerRunner<DummyClient> {

        private final DummyClient dummyClient;

        TestRunner(int port, DummyClient dummyClient) {
            super(port);
            this.dummyClient = dummyClient;
        }

        @Override
        protected DummyClient createClient(Socket socket) {
            // The socket is ignored – we simply return the dummy client supplied by the test.
            return dummyClient;
        }
    }

    @Test
    public void testAccept() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock a ServerSocket that will return a mocked client Socket.
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        Socket mockClientSocket = Mockito.mock(Socket.class);
        Mockito.when(mockServerSocket.accept()).thenReturn(mockClientSocket);

        // Mock a DummyClient that will be handed to the visitor.
        DummyClient dummyClient = Mockito.mock(DummyClient.class);

        // Mock a ClientVisitor that will receive the DummyClient.
        @SuppressWarnings("unchecked")
        ConcurrentServerRunner.ClientVisitor<DummyClient> mockVisitor =
                (ConcurrentServerRunner.ClientVisitor<DummyClient>) Mockito.mock(ConcurrentServerRunner.ClientVisitor.class);

        // Create a concrete runner instance and inject the mocked ServerSocket.
        TestRunner runner = new TestRunner(0, dummyClient);
        Field serverSocketField = ConcurrentServerRunner.class.getDeclaredField("serverSocket");
        serverSocketField.setAccessible(true);
        serverSocketField.set(runner, mockServerSocket);

        // ----- Act -----------------------------------------------------------
        runner.accept(mockVisitor);

        // ----- Assert --------------------------------------------------------
        // Verify that the visitor's visit method was invoked exactly once with the dummy client.
        Mockito.verify(mockVisitor, Mockito.times(1)).visit(dummyClient);
    }
}
