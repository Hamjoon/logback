package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertTrue;

/**
 * Tests the {@link ConcurrentServerRunner#run()} method.
 */
public class ConcurrentServerRunner_run_5_SDTest {

    @Test
    public void testRun() throws Exception {
        // -----------------------------------------------------------------
        // 1. Find a free port that we can safely bind the server to.
        // -----------------------------------------------------------------
        int port;
        try (ServerSocket ss = new ServerSocket(0)) {
            port = ss.getLocalPort();
        }

        // -----------------------------------------------------------------
        // 2. Prepare mocks for the ServerThreadFactory and the ServerThread
        // -----------------------------------------------------------------
        ConcurrentServerRunner.ServerThreadFactory factoryMock =
                Mockito.mock(ConcurrentServerRunner.ServerThreadFactory.class);
        ConcurrentServerRunner.ServerThread threadMock =
                Mockito.mock(ConcurrentServerRunner.ServerThread.class);

        // Latches let us wait until the runner has called the factory and started the thread.
        CountDownLatch factoryCalled = new CountDownLatch(1);
        CountDownLatch threadStarted = new CountDownLatch(1);

        Mockito.when(factoryMock.makeServerThread(Mockito.any(Socket.class)))
                .thenAnswer(invocation -> {
                    factoryCalled.countDown();          // signal that the factory was used
                    return threadMock;
                });

        Mockito.doAnswer(invocation -> {
            threadStarted.countDown();               // signal that start() was invoked
            return null;
        }).when(threadMock).start();

        // -----------------------------------------------------------------
        // 3. Create the runner and start it in its own thread.
        // -----------------------------------------------------------------
        ConcurrentServerRunner runner = new ConcurrentServerRunner(port, factoryMock, 0, false);
        Thread runnerThread = new Thread(runner, "ConcurrentServerRunner-test-thread");
        runnerThread.start();

        // Give the server a moment to bind and start listening.
        Thread.sleep(200);

        // -----------------------------------------------------------------
        // 4. Open a client socket – this should cause the runner to accept
        //    the connection, invoke the factory and start the server thread.
        // -----------------------------------------------------------------
        try (Socket client = new Socket("localhost", port)) {
            // The client does nothing; the mere connection is enough.
        }

        // -----------------------------------------------------------------
        // 5. Verify that the factory and the thread were exercised.
        // -----------------------------------------------------------------
        assertTrue("Factory should have been called", factoryCalled.await(2, TimeUnit.SECONDS));
        assertTrue("Server thread should have been started", threadStarted.await(2, TimeUnit.SECONDS));

        // -----------------------------------------------------------------
        // 6. Shut the runner down cleanly.
        // -----------------------------------------------------------------
        runnerThread.interrupt();                     // cause the accept loop to exit
        runnerThread.join(2000);                      // wait for termination

        // -----------------------------------------------------------------
        // 7. Verify interactions with the mocks.
        // -----------------------------------------------------------------
        Mockito.verify(factoryMock).makeServerThread(Mockito.any(Socket.class));
        Mockito.verify(threadMock).start();
    }
}
