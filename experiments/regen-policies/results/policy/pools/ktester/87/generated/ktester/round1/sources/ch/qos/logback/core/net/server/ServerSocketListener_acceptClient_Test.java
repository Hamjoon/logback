import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketAddress;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServerSocketListener_acceptClient_Test {

    private ServerSocket serverSocket;

//     private ServerSocketListener<RemoteClient> listener;

    class ExplodingAddress extends SocketAddress {

        @Override
        public String toString() {
            throw new NullPointerException("boom");
        }
    }

    /**
     * A {@link SocketAddress} implementation whose {@code toString()} throws an exception.
     */
//     class ExplodingAddress extends SocketAddress {

        @Override
        public String toString() {
            throw new NullPointerException("boom");
        }
    }

    /**
     * Minimal {@link Client} implementation used by the listener.
     */
//     private static class RemoteClient implements Client {

        private final Socket socket;

        RemoteClient(Socket socket) {
            this.socket = socket;
        }

//         @Override
//         public void close() {
//             try {
//                 socket.close();
//             } catch (IOException ignored) {
//                 // Ignored – this is only test code.
//             }
//         }
    }

    /**
     * Simple client that connects to a given host/port and then blocks until
     * {@link #close()} is called.  It implements {@link Client} so that it can
     * be used interchangeably with the server‑side client.
     */
//     private static class RunnableClient implements Client, Runnable {

        private final InetAddress host;

        private final int port;

        private boolean connected;

        private boolean closed;

        RunnableClient(InetAddress host, int port) {
            this.host = host;
            this.port = port;
        }

        synchronized boolean isConnected() {
            return connected;
        }

        synchronized void setConnected(boolean value) {
            this.connected = value;
        }

        @Override
        public void run() {
            try (Socket socket = new Socket(host, port)) {
                synchronized (this) {
                    setConnected(true);
                    notifyAll();
                    // Wait until the test signals that the client may terminate.
                    while (!closed && !Thread.currentThread().isInterrupted()) {
                        try {
                            wait();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    }
                }
            } catch (IOException e) {
                // For test purposes we simply print the stack trace.
                e.printStackTrace(System.err);
            }
        }

//         @Override
//         public synchronized void close() {
//             closed = true;
//             notifyAll();
//         }
    }

    /**
     * Concrete implementation of {@link ServerSocketListener} that creates a
     * {@link RemoteClient} for each accepted socket.
     */
//     private static class InstrumentedServerSocketListener extends ServerSocketListener<RemoteClient> {

        InstrumentedServerSocketListener(ServerSocket serverSocket) {
            super(serverSocket);
        }

//         @Override
//         protected RemoteClient createClient(String id, Socket socket) throws IOException {
//             // The {@code id} is not needed for these tests; we just wrap the socket.
//             return new RemoteClient(socket);
//         }
    }

//     class ExplodingAddress extends SocketAddress {

        @Override
        public String toString() {
            throw new NullPointerException("boom");
        }
    }

    /**
     * A {@link SocketAddress} implementation whose {@code toString()} throws an exception.
     */
    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a server socket bound to an available port.
        serverSocket = new ServerSocket(0);
        assertNotNull(serverSocket, "Failed to create ServerSocket");
        // Instantiate the concrete listener that will be exercised.
        listener = new InstrumentedServerSocketListener(serverSocket);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Close the client‑side listener (if any) and the server socket.
        if (listener != null) {
            listener.close();
        }
        if (serverSocket != null && !serverSocket.isClosed()) {
            serverSocket.close();
        }
    }

    @Test
    void testAcceptClient() throws Exception {
        // Arrange – start a client that will connect to the server socket.
        RunnableClient clientTask = new RunnableClient(InetAddress.getLocalHost(), serverSocket.getLocalPort());
        Thread clientThread = new Thread(clientTask);
        clientThread.start();
        // Wait until the client reports that it has successfully connected.
        synchronized (clientTask) {
            // up to 2 seconds (200 × 10 ms)
            int retries = 200;
            while (retries-- > 0 && !clientTask.isConnected()) {
                clientTask.wait(10);
            }
        }
        assertTrue(clientTask.isConnected(), "Client failed to connect to the server socket");
        // Act – accept the incoming connection on the server side.
        // guard against blocking forever
        serverSocket.setSoTimeout(5000);
        RemoteClient serverSideClient = listener.acceptClient();
        // Assert – a non‑null client object should be returned.
        assertNotNull(serverSideClient, "acceptClient() returned null");
        // Clean up the server‑side client.
        serverSideClient.close();
        // Finally, shut down the client thread.
        clientTask.close();
        clientThread.join(1000);
    }

    /**
     * Scenario: {@code Socket.getRemoteSocketAddress()} returns {@code null}.
     * The private {@code socketAddressToString(null)} should be invoked and
     * its result (whatever it is) must be passed to {@code createClient}.
     * The method must not fail and must return a non‑null client.
     */
//     @Test
//     void acceptClient_remoteSocketAddressIsNull() throws Exception {
//         // Mock a Socket that returns null for getRemoteSocketAddress()
//         Socket mockSocket = mock(Socket.class);
//         when(mockSocket.getRemoteSocketAddress()).thenReturn(null);
//         // Mock a ServerSocket that returns the above mock socket.
//         ServerSocket mockServerSocket = mock(ServerSocket.class);
//         when(mockServerSocket.accept()).thenReturn(mockSocket);
//         // Use a listener that simply wraps the socket into a RemoteClient.
//         ServerSocketListener<RemoteClient> nullAddressListener = new InstrumentedServerSocketListener(mockServerSocket);
//         RemoteClient client = nullAddressListener.acceptClient();
//         assertNotNull(client, "Client should be created even when remote address is null");
//         client.close();
//     }

    /**
     * Scenario: the listener is constructed with a {@code null}
     * {@link ServerSocket}.  Calling {@code acceptClient()} should throw a
     * {@link NullPointerException} because {@code serverSocket.accept()} dereferences
     * a null reference.
     */
//     @Test
//     void acceptClient_serverSocketIsNull() {
//         ServerSocketListener<RemoteClient> nullSocketListener = new InstrumentedServerSocketListener(null);
//         assertThrows(NullPointerException.class, nullSocketListener::acceptClient, "Expected NPE when serverSocket is null");
//     }

    /**
     * Scenario: {@code ServerSocket.accept()} throws an {@link IOException}.
     * The exception must be propagated unchanged.
     */
//     @Test
//     void acceptClient_serverSocketAcceptThrowsIOException() throws IOException {
//         ServerSocket mockServerSocket = mock(ServerSocket.class);
//         when(mockServerSocket.accept()).thenThrow(new IOException("simulated accept failure"));
//         ServerSocketListener<RemoteClient> listenerWithFailingAccept = new InstrumentedServerSocketListener(mockServerSocket);
//         IOException ex = assertThrows(IOException.class, listenerWithFailingAccept::acceptClient, "IOException from accept() should be propagated");
//         assertEquals("simulated accept failure", ex.getMessage());
//     }

    /**
     * Scenario: {@code socketAddressToString} throws a {@link RuntimeException}
     * (e.g., because {@code SocketAddress.toString()} throws).  The exception
     * must bubble up from {@code acceptClient()}.
     *
     * <p>We achieve this by providing a custom {@link SocketAddress}
     * implementation whose {@code toString()} throws a {@link NullPointerException}.</p>
     */
//     @Test
//     void acceptClient_socketAddressToStringThrowsRuntimeException() throws IOException {
//         // Custom SocketAddress that throws when toString() is called.
//         class ExplodingAddress extends SocketAddress {
// 
//             @Override
//             public String toString() {
//                 throw new NullPointerException("boom");
//             }
//         }
//         Socket mockSocket = mock(Socket.class);
//         when(mockSocket.getRemoteSocketAddress()).thenReturn(new ExplodingAddress());
//         ServerSocket mockServerSocket = mock(ServerSocket.class);
//         when(mockServerSocket.accept()).thenReturn(mockSocket);
//         ServerSocketListener<RemoteClient> listener = new InstrumentedServerSocketListener(mockServerSocket);
//         NullPointerException ex = assertThrows(NullPointerException.class, listener::acceptClient, "RuntimeException from socketAddressToString should propagate");
//         assertEquals("boom", ex.getMessage());
//     }

    /**
     * Scenario: the concrete {@code createClient} implementation throws an
     * {@link IOException}.  The exception must be propagated.
     */
//     @Test
//     void acceptClient_createClientThrowsIOException() throws IOException {
//         // Use a real ServerSocket so that accept() works.
//         ServerSocket realServer = new ServerSocket(0);
//         // Listener that deliberately throws IOException from createClient.
//         ServerSocketListener<RemoteClient> throwingListener = new ServerSocketListener<RemoteClient>(realServer) {
// 
//             @Override
//             protected RemoteClient createClient(String id, Socket socket) throws IOException {
//                 throw new IOException("createClient failure");
//             }
//         };
//         // Start a client thread to make accept() succeed.
//         Thread clientThread = new Thread(() -> {
//             try (Socket s = new Socket(InetAddress.getLocalHost(), realServer.getLocalPort())) {
//                 // keep the socket open until test finishes
//                 Thread.sleep(500);
//             } catch (Exception ignored) {
//             }
//         });
//         clientThread.start();
//         // Ensure accept() does not block forever.
//         realServer.setSoTimeout(5000);
//         IOException ex = assertThrows(IOException.class, throwingListener::acceptClient, "IOException from createClient should propagate");
//         assertEquals("createClient failure", ex.getMessage());
//         realServer.close();
//         clientThread.interrupt();
//     }

    /**
     * Scenario: the concrete {@code createClient} implementation throws a
     * {@link RuntimeException}.  The exception must be propagated.
     */
//     @Test
//     void acceptClient_createClientThrowsRuntimeException() throws IOException {
//         // Use a real ServerSocket.
//         ServerSocket realServer = new ServerSocket(0);
//         // Listener that throws IllegalArgumentException from createClient.
//         ServerSocketListener<RemoteClient> throwingListener = new ServerSocketListener<RemoteClient>(realServer) {
// 
//             @Override
//             protected RemoteClient createClient(String id, Socket socket) {
//                 throw new IllegalArgumentException("bad id");
//             }
//         };
//         // Start a client to unblock accept().
//         Thread clientThread = new Thread(() -> {
//             try (Socket s = new Socket(InetAddress.getLocalHost(), realServer.getLocalPort())) {
//                 Thread.sleep(500);
//             } catch (Exception ignored) {
//             }
//         });
//         clientThread.start();
//         realServer.setSoTimeout(5000);
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, throwingListener::acceptClient, "RuntimeException from createClient should propagate");
//         assertEquals("bad id", ex.getMessage());
//         realServer.close();
//         clientThread.interrupt();
//     }
}