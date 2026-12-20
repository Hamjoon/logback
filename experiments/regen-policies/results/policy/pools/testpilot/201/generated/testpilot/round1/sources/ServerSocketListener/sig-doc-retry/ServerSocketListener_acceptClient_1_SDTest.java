package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class ServerSocketListener_acceptClient_1_SDTest {

    /**
     * Minimal {@link Client} implementation that simply exposes the underlying
     * {@link Socket}.  The {@code run()} method is a no‑op because the test
     * only cares about the socket returned by {@code acceptClient()}.
     */
    private static class TestClient extends Client {

        TestClient(ServerSocketListener<?> listener, Socket socket) {
            super(listener, socket);
        }

        @Override
        public void run() {
            // no‑op – we never start the client thread in this test
        }

        /** Expose the socket so the test can perform assertions on it. */
        Socket getSocket() {
            return this.socket;
        }
    }

    /**
     * Minimal concrete {@link ServerSocketListener} that creates a {@link TestClient}
     * for each accepted connection.
     */
    private static class TestListener extends ServerSocketListener<TestClient> {

        TestListener(ServerSocket serverSocket) {
            super(serverSocket);
        }

        @Override
        protected TestClient createClient(String remoteHost, Socket socket) {
            // simply wrap the raw socket in our TestClient implementation
            return new TestClient(this, socket);
        }

        @Override
        public void run() {
            // No‑op – the test invokes {@code acceptClient()} directly.
        }
    }

    /**
     * Returns a free TCP port by opening a temporary {@link ServerSocket}
     * and immediately closing it.
     */
    private static int findFreePort() throws IOException {
        try (ServerSocket ss = new ServerSocket(0)) {
            return ss.getLocalPort();
        }
    }

    @Test
    public void testAcceptClient() throws Exception {
        // ------------------------------------------------------------
        // 1. Set up a server socket on a free port and wrap it in the test
        //    listener.
        // ------------------------------------------------------------
        int port = findFreePort();
        ServerSocket serverSocket = new ServerSocket(port);
        TestListener listener = new TestListener(serverSocket);

        // ------------------------------------------------------------
        // 2. Run {@code acceptClient()} in a separate thread – it will block
        //    until a client connects.
        // ------------------------------------------------------------
        Callable<TestClient> acceptTask = listener::acceptClient;
        FutureTask<TestClient> future = new FutureTask<>(acceptTask);
        Thread acceptThread = new Thread(future, "accept-client-thread");
        acceptThread.start();

        // Give the listener a tiny window to start listening.
        Thread.sleep(50);

        // ------------------------------------------------------------
        // 3. Connect a client socket to the server.
        // ------------------------------------------------------------
        Socket client = new Socket("127.0.0.1", port);

        // ------------------------------------------------------------
        // 4. Retrieve the client object returned by {@code acceptClient()}.
        // ------------------------------------------------------------
        TestClient serverSideClient = future.get(5, TimeUnit.SECONDS);
        Socket serverSide = serverSideClient.getSocket();

        // ------------------------------------------------------------
        // 5. Verify that the returned socket is the one accepted by the
        //    server and that it is connected.
        // ------------------------------------------------------------
        assertNotNull("acceptClient() should return a non‑null client", serverSideClient);
        assertNotNull("The underlying socket should not be null", serverSide);
        assertTrue("Returned socket should be connected", serverSide.isConnected());

        // The remote address of the server‑side socket should match the
        // client we just created.
        assertEquals("Remote address of the accepted socket should be the client",
                client.getLocalAddress(), serverSide.getInetAddress());

        // ------------------------------------------------------------
        // 6. Clean up all resources.
        // ------------------------------------------------------------
        client.close();
        serverSide.close();
        // The listener does not expose a public stop method, so we close the
        // underlying ServerSocket directly.
        CloseUtil.closeQuietly(serverSocket);
        // Ensure the accept thread terminates.
        acceptThread.join(1000);
    }
}
