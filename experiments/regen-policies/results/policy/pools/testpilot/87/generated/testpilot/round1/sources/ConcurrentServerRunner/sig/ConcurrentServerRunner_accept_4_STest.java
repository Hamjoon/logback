package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.net.Socket;

import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

/**
 * Tests the {@code accept(ClientVisitor<T>)} method of {@link ConcurrentServerRunner}.
 */
public class ConcurrentServerRunner_accept_4_STest {

    @Test
    public void testAccept() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a dummy client that will be returned by the overridden createClient()
        final Object dummyClient = new Object();

        // mock visitor that should receive the dummy client
        @SuppressWarnings("unchecked")
        ClientVisitor<Object> visitor = (ClientVisitor<Object>) Mockito.mock(ClientVisitor.class);

        // a real ServerSocket bound to an arbitrary free port
        ServerSocket serverSocket = new ServerSocket(0);

        // concrete runner that returns the dummy client for any incoming socket
        ConcurrentServerRunner<Object> runner = new ConcurrentServerRunner<Object>() {
            @Override
            protected Object createClient(Socket socket) {
                // we do not need the real socket – just return the dummy client
                return dummyClient;
            }
        };

        // inject the ServerSocket into the runner (the field is private in the
        // original implementation)
        Field ssField = ConcurrentServerRunner.class.getDeclaredField("serverSocket");
        ssField.setAccessible(true);
        ssField.set(runner, serverSocket);

        // ----- act -----------------------------------------------------------
        // run accept() in a separate thread because it blocks on accept()
        Thread acceptThread = new Thread(() -> runner.accept(visitor));
        acceptThread.start();

        // trigger a connection so that ServerSocket.accept() returns
        try (Socket client = new Socket("localhost", serverSocket.getLocalPort())) {
            // just opening the socket is enough; the body can stay empty
        }

        // ----- assert --------------------------------------------------------
        // verify that the visitor's visit method was called exactly once with the dummy client
        verify(visitor, timeout(2000)).visit(dummyClient);

        // clean‑up: stop the runner and wait for the thread to finish
        // the ServerRunner hierarchy provides a stop() method that closes the socket
        // and makes the accept loop exit.
        runner.stop();
        acceptThread.join(2000);
    }
}
