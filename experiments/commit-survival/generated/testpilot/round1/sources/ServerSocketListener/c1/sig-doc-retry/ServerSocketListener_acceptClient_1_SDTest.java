package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.Client;
import ch.qos.logback.core.net.SocketClient;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.net.Socket;

import static org.junit.Assert.*;

/**
 * Tests the {@code acceptClient()} method of {@link ServerSocketListener}.
 *
 * The original test failed because:
 * <ul>
 *   <li>{@code ServerSocketListener} is generic and its type parameter must extend {@link Client}.</li>
 *   <li>The class does not have a no‑arg constructor – it requires a {@link ServerSocket}.</li>
 *   <li>The abstract {@code createClient} method has the signature {@code createClient(String, Socket)}.</li>
 * </ul>
 *
 * This fixed version:
 * <ol>
 *   <li>Creates a real {@link ServerSocket} on an ephemeral port.</li>
 *   <li>Instantiates a concrete {@link ServerSocketListener} using the required constructor.</li>
 *   <li>Provides an anonymous {@link SocketClient} implementation for the generic type {@code T}.</li>
 *   <li>Uses reflection to obtain the underlying {@link Socket} from the returned {@link SocketClient}.</li>
 *   <li>Performs the same assertions as the original test.</li>
 * </ol>
 */
public class ServerSocketListener_acceptClient_1_SDTest {

    @Test
    public void testAcceptClient() throws Exception {
        // ------------------------------------------------------------
        // Arrange: create a real ServerSocket bound to an ephemeral port
        // ------------------------------------------------------------
        ServerSocket serverSocket = new ServerSocket(0); // 0 => any free port

        // ------------------------------------------------------------
        // Create a concrete listener that returns a minimal SocketClient
        // ------------------------------------------------------------
        ServerSocketListener<SocketClient> listener = new ServerSocketListener<SocketClient>(serverSocket) {
            @Override
            protected SocketClient createClient(String remoteHost, Socket socket) {
                // Minimal SocketClient – we only need a runnable that does nothing.
                return new SocketClient(remoteHost, socket) {
                    @Override
                    public void run() {
                        // No‑op – the test only cares about the socket being accepted.
                    }

                    @Override
                    public void close() {
                        try {
                            socket.close();
                        } catch (Exception ignored) {
                        }
                    }

                    @Override
                    public boolean isClosed() {
                        return socket.isClosed();
                    }
                };
            }
        };

        // ------------------------------------------------------------
        // Act: start a client that connects to the server, then call
        //      acceptClient() which should block until the connection
        // ------------------------------------------------------------
        Thread clientThread = new Thread(() -> {
            try (Socket ignored = new Socket("localhost", serverSocket.getLocalPort())) {
                // Keep the socket open a short while so the listener can
                // obtain it before the client thread exits.
                Thread.sleep(200);
            } catch (Exception e) {
                // Any failure will cause the test to fail later.
            }
        });
        clientThread.start();

        // The method under test – it should return a non‑null client.
        SocketClient client = listener.acceptClient();

        // ------------------------------------------------------------
        // Extract the underlying Socket from the client (via reflection)
        // ------------------------------------------------------------
        Field socketField = SocketClient.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        Socket acceptedSocket = (Socket) socketField.get(client);

        // ------------------------------------------------------------
        // Assert: verify the returned socket is usable and matches expectations
        // ------------------------------------------------------------
        assertNotNull("acceptClient() should return a non‑null client", client);
        assertNotNull("The client should contain a non‑null socket", acceptedSocket);
        assertTrue("Returned socket should be connected", acceptedSocket.isConnected());
        assertFalse("Returned socket should not be closed", acceptedSocket.isClosed());

        // Clean‑up resources
        acceptedSocket.close();
        serverSocket.close();
        clientThread.join();
    }
}
