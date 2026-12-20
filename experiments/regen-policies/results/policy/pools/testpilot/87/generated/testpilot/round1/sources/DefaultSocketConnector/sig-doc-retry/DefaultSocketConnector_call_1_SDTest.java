package ch.qos.logback.core.net;

import ch.qos.logback.core.util.DelayStrategy;
import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class DefaultSocketConnector_call_1_SDTest {

    @Test
    public void testCall() throws Exception {
        // ------------------------------------------------------------
        // 1. Find a free port that we will later bind a ServerSocket to.
        // ------------------------------------------------------------
        int port;
        try (ServerSocket ss = new ServerSocket(0)) {
            port = ss.getLocalPort();
        }

        // ------------------------------------------------------------
        // 2. Prepare a latch so the server thread can signal that it
        //    has started listening. This allows us to verify that the
        //    connector really retries until the server becomes available.
        // ------------------------------------------------------------
        CountDownLatch serverReady = new CountDownLatch(1);
        CountDownLatch clientDone = new CountDownLatch(1);

        Thread serverThread = new Thread(() -> {
            try {
                // Simulate a short delay before the server is up.
                TimeUnit.MILLISECONDS.sleep(150);
                try (ServerSocket serverSocket = new ServerSocket(port)) {
                    serverReady.countDown();               // tell the test we are listening
                    try (Socket ignored = serverSocket.accept()) {
                        // simply accept the connection; nothing else to do.
                    }
                }
            } catch (Exception e) {
                // In a test we just print the stack trace – the main thread will
                // fail if the connector does not obtain a socket.
                e.printStackTrace();
            } finally {
                clientDone.countDown();
            }
        }, "Test-Server-Thread");
        serverThread.setDaemon(true);
        serverThread.start();

        // ------------------------------------------------------------
        // 3. Build the connector with a tiny fixed delay (10 ms) so that
        //    it retries quickly while the server is still sleeping.
        // ------------------------------------------------------------
        DelayStrategy delay = new FixedDelay(10);
        InetAddress address = InetAddress.getByName("127.0.0.1");
        DefaultSocketConnector connector = new DefaultSocketConnector(address, port, delay);

        // ------------------------------------------------------------
        // 4. Invoke the method under test. It should block until the
        //    server thread starts listening, then return a connected socket.
        // ------------------------------------------------------------
        Socket clientSocket = connector.call();   // may throw InterruptedException

        // ------------------------------------------------------------
        // 5. Verify the result.
        // ------------------------------------------------------------
        assertNotNull("Connector should return a non‑null socket", clientSocket);
        assertTrue("Returned socket must be connected", clientSocket.isConnected());
        assertFalse("Returned socket must not be closed", clientSocket.isClosed());

        // ------------------------------------------------------------
        // 6. Clean up.
        // ------------------------------------------------------------
        clientSocket.close();
        // Wait for the server side to finish its accept() and close.
        clientDone.await(2, TimeUnit.SECONDS);
        // Ensure the server thread actually started – otherwise the test would be
        // meaningless (it would have succeeded because the server never existed).
        assertTrue("Server thread should have started listening", serverReady.getCount() == 0);
    }
}
