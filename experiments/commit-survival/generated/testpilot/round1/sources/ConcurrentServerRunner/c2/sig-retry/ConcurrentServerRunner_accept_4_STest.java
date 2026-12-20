package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.Executor;

/**
 * Unit test for {@link ConcurrentServerRunner#accept(ClientVisitor)}.
 */
public class ConcurrentServerRunner_accept_4_STest {

    /**
     * Verify that {@code accept} obtains a client {@link Socket} from the
     * underlying {@link ServerSocket} and forwards it to the supplied
     * {@link ClientVisitor}.
     */
    @Test
    public void testAccept() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the low‑level ServerSocket and the client Socket it will return
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        Socket mockClientSocket = Mockito.mock(Socket.class);
        Mockito.when(mockServerSocket.accept()).thenReturn(mockClientSocket);

        // mock the ServerListener and Executor required by the runner's ctor
        ServerListener<DummyClient> mockListener = Mockito.mock(ServerListener.class);
        Executor mockExecutor = Mockito.mock(Executor.class);

        // create a concrete runner that uses the mocked ServerSocket
        TestConcurrentServerRunner runner = new TestConcurrentServerRunner(
                mockListener, mockExecutor, mockServerSocket);

        // mock a visitor that will receive the client socket
        @SuppressWarnings("unchecked")
        ConcurrentServerRunner.ClientVisitor<DummyClient> mockVisitor =
                (ConcurrentServerRunner.ClientVisitor<DummyClient>) Mockito.mock(
                        ConcurrentServerRunner.ClientVisitor.class);

        // ----- act -----------------------------------------------------------
        runner.accept(mockVisitor);

        // ----- assert --------------------------------------------------------
        // the visitor must be invoked exactly once with the socket returned by accept()
        Mockito.verify(mockVisitor, Mockito.times(1)).visit(Mockito.eq(mockClientSocket));
    }

    /**
     * Minimal concrete subclass of {@link ConcurrentServerRunner} that allows us
     * to inject a mocked {@link ServerSocket}. The {@code run} method is a no‑op
     * because it is irrelevant for this test.
     */
    private static class TestConcurrentServerRunner
            extends ConcurrentServerRunner<DummyClient> {

        TestConcurrentServerRunner(ServerListener<DummyClient> listener,
                                   Executor executor,
                                   ServerSocket serverSocket) {
            super(listener, executor);
            // The field in ConcurrentServerRunner that holds the ServerSocket is
            // named "serverSocket".  We set it via reflection because it is
            // package‑private / private in the production code.
            try {
                java.lang.reflect.Field f = ConcurrentServerRunner.class
                        .getDeclaredField("serverSocket");
                f.setAccessible(true);
                f.set(this, serverSocket);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
        }

        @Override
        public void run() {
            // No background thread is needed for this unit test.
        }

        @Override
        protected void configureClient(DummyClient client) {
            // No configuration needed for the test.
        }
    }

    /**
     * Simple {@link Client} implementation used as the generic type argument
     * for {@link ConcurrentServerRunner}. It satisfies the {@code T extends Client}
     * bound.
     */
    private static class DummyClient implements Client {
        // The real {@code Client} interface does not require any methods for this test.
    }
}
