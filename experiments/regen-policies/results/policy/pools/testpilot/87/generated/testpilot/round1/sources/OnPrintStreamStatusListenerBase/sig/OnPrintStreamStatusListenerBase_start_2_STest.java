package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.io.PrintStream;

import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBase_start_2_STest {

    /**
     * Concrete subclass that exposes the protected fields of
     * {@link OnPrintStreamStatusListenerBase} for verification.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        @Override
        public void addStatusEvent(Status status) {
            // No‑op for the purpose of this test.
        }

        PrintStream getTargetPrintStream() {
            return targetPrintStream;
        }
    }

    @Test
    public void testStart() {
        // Default target should be System.out
        TestListener defaultListener = new TestListener();
        assertFalse("Listener should not be started before start()", defaultListener.isStarted());

        defaultListener.start();

        assertTrue("Listener should be started after start()", defaultListener.isStarted());
        assertSame("Default targetPrintStream must be System.out",
                System.out, defaultListener.getTargetPrintStream());

        // Explicitly set target to System.err and verify
        TestListener errListener = new TestListener();
        errListener.setTarget("System.err");
        assertFalse(errListener.isStarted());

        errListener.start();

        assertTrue(errListener.isStarted());
        assertSame("When target is System.err, targetPrintStream must be System.err",
                System.err, errListener.getTargetPrintStream());
    }
}
