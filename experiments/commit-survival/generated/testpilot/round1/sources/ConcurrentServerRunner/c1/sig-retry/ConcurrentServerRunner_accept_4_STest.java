package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

import static org.junit.Assert.*;

public class ConcurrentServerRunner_accept_4_STest {

    @Test
    public void testAccept() throws Exception {
        /* -------------------------------------------------------------
         * Arrange – mock the low‑level networking objects and the listener
         * ------------------------------------------------------------- */
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        Socket mockSocket = Mockito.mock(Socket.class);
        Mockito.when(mockServerSocket.accept()).thenReturn(mockSocket);

        // a dummy ServerListener – the concrete type is irrelevant for this test
        ServerListener<?> mockListener = Mockito.mock(ServerListener.class);

        // an executor – a simple direct‑executor is enough
        Executor executor = Executors.newSingleThreadExecutor();

        // -----------------------------------------------------------------
        // Create a concrete (anonymous) ConcurrentServerRunner.
        // The generic type parameter is raw to avoid dealing with the
        // “T extends Client” bound that the real class declares.
        // -----------------------------------------------------------------
        ConcurrentServerRunner<?> runner = new ConcurrentServerRunner(mockListener, executor) {
            @Override
            protected void configureClient(Object client) {
                // no special configuration needed for the test
            }
        };

        // inject the mocked ServerSocket via reflection (field is package‑private)
        java.lang.reflect.Field ssField = ConcurrentServerRunner.class.getDeclaredField("serverSocket");
        ssField.setAccessible(true);
        ssField.set(runner, mockServerSocket);

        // --------------------------------------------------------------
        // Act – invoke the accept method.
        // The real accept method expects a visitor; we supply a simple
        // Consumer that records the client and signals a latch.
        // --------------------------------------------------------------
        CountDownLatch latch = new CountDownLatch(1);
        final Object[] capturedClient = new Object[1];

        // The accept method in the current Logback version takes a
        // java.util.function.Consumer<Client>.  Using a raw Consumer works
        // with the generic signature.
        @SuppressWarnings("unchecked")
        Consumer<Object> visitor = client -> {
            capturedClient[0] = client;
            latch.countDown();
        };

        // locate the accept method (it may be overloaded; we pick the one
        // that takes a single argument)
        Method acceptMethod = null;
        for (Method m : ConcurrentServerRunner.class.getDeclaredMethods()) {
            if ("accept".equals(m.getName()) && m.getParameterCount() == 1) {
                acceptMethod = m;
                break;
            }
        }
        assertNotNull("Could not find accept method", acceptMethod);
        acceptMethod.setAccessible(true);
        acceptMethod.invoke(runner, visitor);

        // --------------------------------------------------------------
        // Assert – the visitor must have been invoked and the client must
        // wrap the mocked socket.
        // --------------------------------------------------------------
        assertTrue("Visitor was not invoked within timeout", latch.await(2, TimeUnit.SECONDS));

        Object client = capturedClient[0];
        assertNotNull("Captured client is null", client);

        // The client class should expose a getSocket() method.
        Method getSocket = client.getClass().getMethod("getSocket");
        Object socketFromClient = getSocket.invoke(client);
        assertSame("Client should contain the mocked socket", mockSocket, socketFromClient);
    }
}
