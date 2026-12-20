package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the protected {@code setRunning(boolean)} method of {@link ConcurrentServerRunner}.
 * The test uses a concrete subclass that exposes a public wrapper for the protected method
 * and a reflective accessor for the {@code running} field.
 */
public class ConcurrentServerRunner_setRunning_2_SBTest {

    /**
     * Minimal concrete implementation of {@link ConcurrentServerRunner} that
     * provides a public method to invoke the protected {@code setRunning}
     * and a method to read the internal {@code running} flag via reflection.
     */
    private static class TestRunner extends ConcurrentServerRunner {
        // No‑arg constructor – the superclass (ContextAwareBase) has a default constructor.
        public TestRunner() {
            super();
        }

        /** Required abstract method – no operation needed for this test. */
        @Override
        public void run() {
            // intentionally empty
        }

        /** Public wrapper that forwards to the protected {@code setRunning}. */
        public void publicSetRunning(boolean running) {
            setRunning(running);
        }

        /** Returns the current value of the protected {@code running} field. */
        public boolean isRunning() {
            try {
                Field f = ConcurrentServerRunner.class.getDeclaredField("running");
                f.setAccessible(true);
                return f.getBoolean(this);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException("Unable to access running field", e);
            }
        }
    }

    @Test
    public void testSetRunning() {
        TestRunner runner = new TestRunner();

        // By default the runner should not be marked as running.
        assertFalse("Initially running should be false", runner.isRunning());

        // Set to true and verify.
        runner.publicSetRunning(true);
        assertTrue("After setRunning(true) running should be true", runner.isRunning());

        // Set back to false and verify.
        runner.publicSetRunning(false);
        assertFalse("After setRunning(false) running should be false", runner.isRunning());
    }
}
