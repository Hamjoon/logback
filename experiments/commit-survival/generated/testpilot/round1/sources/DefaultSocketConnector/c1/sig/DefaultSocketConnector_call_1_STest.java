package ch.qos.logback.core.net;

import ch.qos.logback.core.util.DelayStrategy;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.*;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class DefaultSocketConnector_call_1_STest {

    @Test
    public void testCall() throws Exception {
        // ----- arrange -------------------------------------------------------
        // 1. Choose a free port and close the ServerSocket immediately – this
        //    guarantees that the first connection attempt will fail.
        ServerSocket placeholder = new ServerSocket(0);
        int port = placeholder.getLocalPort();
        placeholder.close();

        // 2. Mock a DelayStrategy so we can verify that a pause occurs when the
        //    connection initially fails.
        DelayStrategy mockDelay = mock(DelayStrategy.class);
        // make pause() a no‑op (it already is, but we keep the mock explicit)
        doNothing().when(mockDelay).pause();

        // 3. Create the connector under test.
        DefaultSocketConnector connector = new DefaultSocketConnector("localhost", port);
        connector.setDelayStrategy(mockDelay);
        // use a short timeout so the test runs quickly
        connector.setConnectionTimeout(200);

        // 4. Start a server *after* a short delay so the first attempt fails.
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

        // Verify that the delay strategy was invoked at least once because the
        // first connection attempt could not succeed.
        verify(mockDelay, atLeastOnce()).pause();

        // Clean‑up
        resultSocket.close();
        ServerSocket server = serverFuture.get(1, TimeUnit.SECONDS);
        server.close();
        executor.shutdownNow();
    }
}
