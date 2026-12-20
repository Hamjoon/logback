package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import ch.qos.logback.core.net.server.ServerRunner;
import org.junit.Test;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class ConcurrentServerRunner_isRunning_1_STest {

    @Test
    public void testIsRunning() throws IOException, InterruptedException {
        // a latch that tells us when the runner thread has actually entered its run() method
        final CountDownLatch enteredRun = new CountDownLatch(1);
        // a simple ServerRunner that signals the latch and then sleeps a little
        ServerRunner dummyRunner = new ServerRunner() {
            @Override
            public void run(ServerSocket serverSocket) {
                enteredRun.countDown();               // signal that we are inside run()
                try {
                    // keep the thread alive for a short while so we can observe the running flag
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    // restore interrupt status – the stop() method may interrupt us
                    Thread.currentThread().interrupt();
                }
            }
        };

        ServerSocket serverSocket = new ServerSocket(0); // bind to an ephemeral port
        ConcurrentServerRunner runner = new ConcurrentServerRunner(serverSocket, dummyRunner);

        // initially the runner must not be running
        assertFalse("Runner should not be running before start()", runner.isRunning());

        // start the runner in its own thread
        runner.start();

        // wait until the dummyRunner has entered its run() method
        assertTrue("Runner thread did not start in time",
                enteredRun.await(2, TimeUnit.SECONDS));

        // now the runner should report that it is running
        assertTrue("Runner should be running after start()", runner.isRunning());

        // request a graceful stop
        runner.stop();

        // give the thread a moment to finish
        // (the dummyRunner sleeps only 500 ms, so 2 s is plenty)
        Thread.sleep(2000);

        // after stop the runner must report not running
        assertFalse("Runner should not be running after stop()", runner.isRunning());

        // clean up the socket
        serverSocket.close();
    }
}
