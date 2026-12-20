package ch.qos.logback.core.net;

import org.junit.Test;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class DefaultSocketConnector_call_1_STest {

    @Test
    public void testCall() throws Exception {
        // ----- arrange -------------------------------------------------------
        // 1. Choose a free port and close the ServerSocket immediately – this
        //    guarantees that the first connection attempt will fail.
        ServerSocket placeholder = new ServerSocket(0);
        int port = placeholder.getLocalPort();
        placeholder.close();

        // 2. Create the connector under test.
        //    Use the constructor that accepts (InetAddress, int, long, long)
        //    where the last two arguments are connection timeout and reconnection
        //    delay (both in milliseconds).
        InetAddress address = InetAddress.getByName("localhost");
        // connection timeout = 200 ms, reconnection delay = 100 ms
        DefaultSocketConnector connector = new DefaultSocketConnector(address, port, 200L, 100L);

        // 3. Start a server *after* a short delay so the first attempt fails.
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Future<ServerSocket> serverFuture = executor.submit(() -> {
            // wait a little before opening the server socket
            Thread.sleep(150);
            ServerSocket server = new ServerSocket(port);
            // accept a single connection then close – the connector only needs
            // the socket to be established.
            Socket client = server.accept();
            client.close();
            return server;
        });

        // ----- act -----------------------------------------------------------
        // The call() method should block, retry, and eventually return a connected socket.
        Socket resultSocket = connector.call();

        // ----- assert ---------------------------------------------------------
        assertNotNull("Connector should return a non‑null socket", resultSocket);
        assertTrue("Returned socket should be connected", resultSocket.isConnected());

        // Clean‑up
        resultSocket.close();
        ServerSocket server = serverFuture.get(1, TimeUnit.SECONDS);
        server.close();
        executor.shutdownNow();
    }
}
