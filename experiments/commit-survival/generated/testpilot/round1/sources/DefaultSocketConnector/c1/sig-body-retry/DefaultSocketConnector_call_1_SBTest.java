package ch.qos.logback.core.net;

import ch.qos.logback.core.util.DelayStrategy;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class DefaultSocketConnector_call_1_SBTest {

    @Test
    public void testCall_RetriesUntilSocketIsCreated() throws Exception {
        // -----------------------------------------------------------------
        // 1. Choose a free TCP port that we will later bind a ServerSocket to.
        // -----------------------------------------------------------------
        int freePort;
        try (ServerSocket ss = new ServerSocket(0)) {
            freePort = ss.getLocalPort(); // remember the port, then close the socket
        }

        // -----------------------------------------------------------------
        // 2. Build a DefaultSocketConnector that will try to connect to the
        //    chosen port on localhost.  Use the constructor that takes the
        //    address, port and a dummy DelayStrategy (we will replace it later).
        // -----------------------------------------------------------------
        InetAddress localhost = InetAddress.getByName("127.0.0.1");
        DelayStrategy dummyDelay = Mockito.mock(DelayStrategy.class);
        DefaultSocketConnector connector = new DefaultSocketConnector(localhost, freePort, dummyDelay);

        // -----------------------------------------------------------------
        // 3. Replace the DelayStrategy with a mock that returns 0 so the
        //    retry loop does not actually wait.
        // -----------------------------------------------------------------
        DelayStrategy zeroDelay = Mockito.mock(DelayStrategy.class);
        Mockito.when(zeroDelay.nextDelay()).thenReturn(0L);
        Field delayField = DefaultSocketConnector.class.getDeclaredField("delayStrategy");
        delayField.setAccessible(true);
        delayField.set(connector, zeroDelay);

        // -----------------------------------------------------------------
        // 4. Start a background thread that will open a ServerSocket on the
        //    chosen port *after* a tiny pause.  The first connection attempt
        //    will therefore fail, the second (after the pause) will succeed.
        // -----------------------------------------------------------------
        Thread serverThread = new Thread(() -> {
            try {
                // give the connector a chance to make the first (failing) attempt
                TimeUnit.MILLISECONDS.sleep(10);
                try (ServerSocket server = new ServerSocket(freePort, 1, localhost)) {
                    // accept a single connection – this blocks until the connector connects
                    Socket client = server.accept();
                    // close the client socket immediately; we only need it to be accepted
                    client.close();
                }
            } catch (Exception e) {
                // If something goes wrong we let the test fail later
                throw new RuntimeException(e);
            }
        });
        serverThread.start();

        // -----------------------------------------------------------------
        // 5. Execute the method under test.
        // -----------------------------------------------------------------
        Socket result = connector.call();

        // -----------------------------------------------------------------
        // 6. Verify the outcome.
        // -----------------------------------------------------------------
        assertNotNull("call() should eventually return a non‑null Socket", result);
        assertTrue("Returned socket should be connected", result.isConnected());

        // The delay strategy should have been consulted at least once (between the two attempts)
        Mockito.verify(zeroDelay, Mockito.atLeastOnce()).nextDelay();

        // Clean‑up
        result.close();
        serverThread.join();
    }
}
