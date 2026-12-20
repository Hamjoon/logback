package ch.qos.logback.core.net.server;

import org.junit.Test;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class ServerSocketListener_acceptClient_1_STest {

    @Test
    public void testAcceptClient() throws Exception {
        // Arrange: create a real ServerSocket bound to an ephemeral port
        try (ServerSocket serverSocket = new ServerSocket(0)) {

            // Factory that creates a minimal Client implementation wrapping the socket
            ServerSocketListener.ServerSocketListenerFactory<Client> factory =
                    new ServerSocketListener.ServerSocketListenerFactory<Client>() {
                        @Override
                        public Client create(Socket socket) {
                            return new Client(socket) {
                                @Override
                                public void run() {
                                    // No‑op – we only need the socket for the test
                                }
                            };
                        }
                    };

            // Concrete listener that satisfies the abstract createClient method
            ServerSocketListener<Client> listener = new ServerSocketListener<Client>(serverSocket, factory) {
                @Override
                public void start() {
                    // not needed for this test
                }

                @Override
                public void stop() {
                    // not needed for this test
                }

                @Override
                protected Client createClient(String name, Socket socket) {
                    // Re‑use the factory logic to create the client
                    return factory.create(socket);
                }
            };

            // Act: run acceptClient() in a separate thread and connect a client socket
            ExecutorService executor = Executors.newSingleThreadExecutor();
            Future<Client> future = executor.submit(() -> listener.acceptClient());

            // Give the accept thread a moment to start and then connect
            try (Socket client = new Socket("localhost", serverSocket.getLocalPort())) {
                // Wait for the server‑side client to be returned
                Client serverSideClient = future.get(5, TimeUnit.SECONDS);

                // Assert: the server side client and its socket are non‑null, open and correspond to the client
                assertNotNull("acceptClient should return a non‑null Client", serverSideClient);
                Socket serverSideSocket = serverSideClient.getSocket();
                assertNotNull("Server side socket should not be null", serverSideSocket);
                assertTrue("Server side socket should be connected", serverSideSocket.isConnected());
                assertFalse("Server side socket should not be closed", serverSideSocket.isClosed());

                // The remote address of the server side socket should match the client’s local address
                assertEquals("Remote address of server side socket should be client’s address",
                        client.getLocalAddress(), serverSideSocket.getInetAddress());

                // Clean up the server side client (which also closes its socket)
                serverSideClient.close();
            } finally {
                executor.shutdownNow();
            }
        }
    }
}
