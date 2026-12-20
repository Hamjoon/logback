package ch.qos.logback.core.net.server;

import org.junit.After;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import static org.junit.Assert.*;

public class ConcurrentServerRunner_isRunning_1_SDTest {

    private Executor executor;

    @Test
    public void testIsRunning() throws Exception {
        // --------------------------------------------------------------------
        // 1. Build a concrete ConcurrentServerRunner instance.
        // --------------------------------------------------------------------
        ServerListener dummyListener = new ServerListener() {
            @Override public void clientConnected(Client client) { }
            @Override public void clientDisconnected(Client client) { }
            @Override public void clientException(Client client, Exception e) { }
        };

        // a single‑thread executor is sufficient for the test
        executor = Executors.newSingleThreadExecutor();

        // Concrete runner – we use the raw type to avoid dealing with the
        // generic parameter of Client, but we still have to implement the
        // abstract configureClient method.
        ConcurrentServerRunner<?> runner = new ConcurrentServerRunner<Object>(dummyListener, executor) {
            @Override
            protected void configureClient(Object client) {
                // No configuration needed for this test.
            }
        };

        // --------------------------------------------------------------------
        // 2. By default the runner must not be running.
        // --------------------------------------------------------------------
        assertFalse("Runner should not be running initially", runner.isRunning());

        // --------------------------------------------------------------------
        // 3. Force the internal 'running' flag to true via reflection and verify.
        // --------------------------------------------------------------------
        Field runningField = ConcurrentServerRunner.class.getDeclaredField("running");
        runningField.setAccessible(true);
        runningField.setBoolean(runner, true);
        assertTrue("Runner should report running after the flag is set to true", runner.isRunning());

        // --------------------------------------------------------------------
        // 4. Reset the flag to false and verify again.
        // --------------------------------------------------------------------
        runningField.setBoolean(runner, false);
        assertFalse("Runner should report not running after the flag is set to false", runner.isRunning());
    }

    @After
    public void tearDown() {
        // Shut down the executor created for the test to avoid thread leaks.
        if (executor != null) {
            if (executor instanceof java.util.concurrent.ExecutorService) {
                ((java.util.concurrent.ExecutorService) executor).shutdownNow();
            }
        }
    }
}
