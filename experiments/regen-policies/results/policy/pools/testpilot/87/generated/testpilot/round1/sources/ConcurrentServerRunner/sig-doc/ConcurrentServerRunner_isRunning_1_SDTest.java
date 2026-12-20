package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Tests for {@link ConcurrentServerRunner#isRunning()}.
 */
public class ConcurrentServerRunner_isRunning_1_SDTest {

    @Test
    public void testIsRunning() throws Exception {
        // Create a minimal concrete instance of the (likely) abstract class.
        ConcurrentServerRunner runner = new ConcurrentServerRunner() {
            @Override
            protected ServerSocket createServerSocket() throws IOException {
                // Bind to an arbitrary free port – we never actually accept connections.
                return new ServerSocket(0);
            }

            @Override
            protected void processConnection(Socket socket) {
                // No‑op – not needed for this test.
            }
        };

        // By default the runner should not be running.
        assertFalse("Runner should be not running initially", runner.isRunning());

        // Use reflection to manipulate the internal 'running' flag.
        Field runningField = ConcurrentServerRunner.class.getDeclaredField("running");
        runningField.setAccessible(true);

        // Simulate the runner having been started.
        runningField.setBoolean(runner, true);
        assertTrue("Runner should report running after flag set to true", runner.isRunning());

        // Simulate the runner having been stopped.
        runningField.setBoolean(runner, false);
        assertFalse("Runner should report not running after flag set to false", runner.isRunning());
    }
}
