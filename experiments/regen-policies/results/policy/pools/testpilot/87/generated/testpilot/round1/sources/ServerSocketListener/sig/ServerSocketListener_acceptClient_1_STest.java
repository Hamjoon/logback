package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ServerSocketListener;
import ch.qos.logback.core.net.server.ServerSocketListenerFactory;
import org.junit.Test;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class ServerSocketListener_acceptClient_1_STest {

    @Test
    public void testAcceptClient() throws Exception {
        // Arrange: create a real ServerSocket bound to an ephemeral port
        try (ServerSocket serverSocket = new ServerSocket(0)) {
            // Simple factory that just returns the accepted Socket
            ServerSocketListenerFactory<Socket> factory = new ServerSocketListenerFactory<Socket>() {
                @Override
                public Socket create(Socket socket) {
                    return socket;
                }
            };

            // Minimal concrete subclass of the abstract ServerSocketListener
            ServerSocketListener<Socket> listener = new ServerSocketListener<Socket>(serverSocket, factory) {
                @Override
                public void start() {
                    // not needed for this test
                }

                @Override
                public void stop() {
                    // not needed for this test
                }
            };

            // Act: run acceptClient() in a separate thread and connect a client socket
            ExecutorService executor = Executors.newSingleThreadExecutor();
            Future<Socket> future = executor.submit(() -> listener.acceptClient());

            // Give the accept thread a moment to start and then connect
            try (Socket client = new Socket("localhost", serverSocket.getLocalPort())) {
                // Wait for the server side socket to be returned
                Socket serverSide = future.get(5, TimeUnit.SECONDS);

                // Assert: the server side socket is non‑null, open and corresponds to the client
                assertNotNull("acceptClient should return a non‑null Socket", serverSide);
                assertTrue("Server side socket should be connected", serverSide.isConnected());
                assertFalse("Server side socket should not be closed", serverSide.isClosed());

                // The remote address of the server side socket should match the client’s local address
                assertEquals("Remote address of server side socket should be client’s address",
                        client.getLocalAddress(), serverSide.getInetAddress());

                // Clean up the server side socket
                serverSide.close();
            } finally {
                executor.shutdownNow();
            }
        }
    }
}
