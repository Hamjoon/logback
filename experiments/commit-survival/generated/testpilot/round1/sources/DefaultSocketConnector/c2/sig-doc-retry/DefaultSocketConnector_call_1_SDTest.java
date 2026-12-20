package ch.qos.logback.core.net;

import ch.qos.logback.core.util.DelayStrategy;
import org.junit.Test;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;

import static org.junit.Assert.*;

public class DefaultSocketConnector_call_1_SDTest {

    @Test
    public void testCall() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a ServerSocket that will start accepting connections only
        //    after a short delay. This forces the connector to retry at least
        //    once.
        // -----------------------------------------------------------------
        final ServerSocket serverSocket = new ServerSocket(0); // 0 → any free port
        final int port = serverSocket.getLocalPort();

        Thread acceptThread = new Thread(() -> {
            try {
                // Delay the accept so the connector experiences a failure first
                Thread.sleep(200);
                serverSocket.accept(); // block until the client connects
            } catch (InterruptedException | IOException ignored) {
                // test teardown will close the socket
            }
        });
        acceptThread.start();

        // -----------------------------------------------------------------
        // 2. A simple DelayStrategy that only counts how many times pause()
        //    is invoked – it does **not** actually sleep, keeping the test fast.
        // -----------------------------------------------------------------
        class CountingDelay implements DelayStrategy {
            int pauseCount = 0;

            @Override
            public void pause() {
                pauseCount++;
            }

            // The current DelayStrategy contract also requires a nextDelay()
            // method. For the purpose of this test we can return a constant
            // (e.g. 0) because the pause() implementation already records the
            // retry attempts.
            @Override
            public long nextDelay() {
                return 0L;
            }
        }
        CountingDelay countingDelay = new CountingDelay();

        // -----------------------------------------------------------------
        // 3. Build the connector, inject the counting delay and a modest
        //    connection timeout.
        // -----------------------------------------------------------------
        InetAddress address = InetAddress.getByName("127.0.0.1");
        DefaultSocketConnector connector = new DefaultSocketConnector(address, port);
        connector.setDelayStrategy(countingDelay);
        connector.setConnectionTimeout(500L); // ms

        // -----------------------------------------------------------------
        // 4. Invoke the method under test.
        // -----------------------------------------------------------------
        Socket clientSocket = connector.call();

        // -----------------------------------------------------------------
        // 5. Verify the outcome.
        // -----------------------------------------------------------------
        assertNotNull("Connector should return a non‑null socket", clientSocket);
        assertTrue("Returned socket must be connected", clientSocket.isConnected());

        // At least one retry must have happened because the server was not ready
        // immediately.
        assertTrue("DelayStrategy.pause() should have been called at least once",
                countingDelay.pauseCount >= 1);

        // -----------------------------------------------------------------
        // 6. Clean‑up.
        // -----------------------------------------------------------------
        clientSocket.close();
        serverSocket.close();
        acceptThread.join();
    }
}
