package ch.qos.logback.core.net.server;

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

        /* --------------------------------------------------------------------
         *  A minimal ServerRunner implementation.
         *
         *  The current Logback API defines ServerRunner as an abstract class
         *  with a single abstract method `accept(ClientVisitor)`.  For the
         *  purpose of this test we do not need any real client handling, so
         *  the method is implemented as a no‑op.
         * -------------------------------------------------------------------- */
        ServerRunner dummyRunner = new ServerRunner() {
            @Override
            public void accept(ClientVisitor clientVisitor) {
                // no‑op – we are not testing client handling here
            }
        };

        ServerSocket serverSocket = new ServerSocket(0); // bind to an ephemeral port

        /* --------------------------------------------------------------------
         *  Concrete ConcurrentServerRunner.
         *
         *  The original ConcurrentServerRunner class is abstract (it inherits
         *  the abstract `accept` method from ServerRunner).  We create an
         *  anonymous subclass that:
         *
         *   1. Implements the required `accept` method (delegating to the
         *      dummyRunner – which is a no‑op anyway).
         *   2. Overrides `run()` so that we can signal the latch and keep the
         *      thread alive for a short period (500 ms).  This mimics the
         *      behaviour of the original test where the runner stayed alive
         *      long enough for the `isRunning()` checks.
         * -------------------------------------------------------------------- */
        ConcurrentServerRunner runner = new ConcurrentServerRunner(serverSocket, dummyRunner) {
            @Override
            public void accept(ClientVisitor clientVisitor) {
                // delegate to the dummy runner (still a no‑op)
                dummyRunner.accept(clientVisitor);
            }

            @Override
            public void run() {
                // Signal that the thread has entered its run method
                enteredRun.countDown();
                try {
                    // Keep the thread alive briefly so the test can observe the flag
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    // Restore the interrupt status – the stop() method may interrupt us
                    Thread.currentThread().interrupt();
                }
                // When this method returns the runner will consider itself stopped
            }
        };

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

        // give the thread a moment to finish (the dummyRunner sleeps only 500 ms)
        Thread.sleep(2000);

        // after stop the runner must report not running
        assertFalse("Runner should not be running after stop()", runner.isRunning());

        // clean up the socket
        serverSocket.close();
    }
}
