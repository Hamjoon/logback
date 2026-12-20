package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;

/**
 * Tests the {@code ConcurrentServerRunner#accept(ClientVisitor)} method.
 * The test creates a real {@link ServerSocket}, injects it into a
 * {@link ConcurrentServerRunner} instance via reflection and then
 * connects a client socket to the server.  A Mockito mock of the
 * {@link ConcurrentServerRunner.ClientVisitor} is used to verify that
 * {@code accept} invokes {@code visit} exactly once with the accepted
 * {@link Socket}.
 */
public class ConcurrentServerRunner_accept_4_SDTest {

    @Test
    public void testAccept() throws Exception {
        // 1. Create a real server socket bound to an arbitrary free port.
        ServerSocket serverSocket = new ServerSocket(0);
        int port = serverSocket.getLocalPort();

        // 2. Instantiate the class under test.
        ConcurrentServerRunner runner = new ConcurrentServerRunner();

        // 3. Inject the server socket into the runner (the field is private in the
        //    actual Logback source).  The field name in the current Logback version
        //    is "serverSocket".
        Field ssField = ConcurrentServerRunner.class.getDeclaredField("serverSocket");
        ssField.setAccessible(true);
        ssField.set(runner, serverSocket);

        // 4. Prepare a mock visitor.  The generic type is irrelevant for the test,
        //    we use String just to have a concrete type.
        @SuppressWarnings("unchecked")
        ConcurrentServerRunner.ClientVisitor<String> visitor =
                (ConcurrentServerRunner.ClientVisitor<String>) Mockito.mock(ConcurrentServerRunner.ClientVisitor.class);
        // The visitor returns a dummy value – the return value is not used by the
        // test but makes the mock more realistic.
        Mockito.when(visitor.visit(any(Socket.class))).thenReturn("ok");

        // 5. Use a latch to know when the accept method has finished.
        CountDownLatch done = new CountDownLatch(1);
        Thread acceptThread = new Thread(() -> {
            try {
                // The method under test – it should block until a client connects.
                runner.accept(visitor);
            } catch (Exception e) {
                // Propagate any unexpected exception to the test thread.
                throw new RuntimeException(e);
            } finally {
                done.countDown();
            }
        });
        acceptThread.start();

        // 6. Give the accept thread a moment to start and block on ServerSocket.accept().
        Thread.sleep(100);

        // 7. Connect a client socket – this will unblock the accept call.
        try (Socket client = new Socket("localhost", port)) {
            // keep the socket open just long enough for the server side to accept it.
            Thread.sleep(100);
        }

        // 8. Wait for the accept thread to finish (with a reasonable timeout).
        assertTrue("accept() did not return in time", done.await(5, TimeUnit.SECONDS));

        // 9. Verify that the visitor was invoked exactly once with a non‑null socket.
        Mockito.verify(visitor, Mockito.times(1)).visit(Mockito.argThat(s -> s != null && s.isConnected()));
    }
}
