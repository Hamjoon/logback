package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.Executor;

/**
 * Tests the protected {@code setRunning(boolean)} method of {@link ConcurrentServerRunner}.
 * The test uses reflection to invoke the method and to read the {@code running} field.
 */
public class ConcurrentServerRunner_setRunning_2_SBTest {

    /**
     * Minimal concrete subclass of {@link ConcurrentServerRunner} that supplies the
     * required constructor arguments and implements the abstract {@code configureClient}
     * method.  No real networking is performed – the implementation is a no‑op.
     */
    private static class TestRunner extends ConcurrentServerRunner<Client> {

        TestRunner(ServerListener listener, Executor executor) {
            super(listener, executor);
        }

        @Override
        public void run() {
            // No‑op – we only need an instance to call the protected method.
        }

        @Override
        protected void configureClient(Client client) {
            // No‑op – not needed for this test.
        }
    }

    @Test
    public void testSetRunning() throws Exception {
        // The constructor of ConcurrentServerRunner requires a ServerListener and an Executor.
        // For the purpose of this unit test we can safely pass null values because the
        // test never exercises any behaviour that depends on them.
        ServerListener dummyListener = null;
        Executor dummyExecutor = null;

        ConcurrentServerRunner<Client> runner = new TestRunner(dummyListener, dummyExecutor);

        // Obtain the protected setRunning method via reflection.
        Method setRunningMethod = ConcurrentServerRunner.class
                .getDeclaredMethod("setRunning", boolean.class);
        setRunningMethod.setAccessible(true);

        // Obtain the running field (the state we want to verify).
        Field runningField = ConcurrentServerRunner.class
                .getDeclaredField("running");
        runningField.setAccessible(true);

        // 1. Set running to true and verify.
        setRunningMethod.invoke(runner, true);
        boolean runningTrue = (Boolean) runningField.get(runner);
        assertTrue("Running should be true after setRunning(true)", runningTrue);

        // 2. Set running to false and verify.
        setRunningMethod.invoke(runner, false);
        boolean runningFalse = (Boolean) runningField.get(runner);
        assertFalse("Running should be false after setRunning(false)", runningFalse);
    }
}
