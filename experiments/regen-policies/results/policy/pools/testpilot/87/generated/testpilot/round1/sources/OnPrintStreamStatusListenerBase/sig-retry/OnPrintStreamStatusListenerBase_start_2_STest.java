package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.io.PrintStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBase_start_2_STest {

    /**
     * Concrete subclass that supplies the missing abstract method and
     * exposes the internal {@code targetPrintStream} and {@code target}
     * fields via reflection for verification.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {

        /** No‑op implementation – the test does not need to handle status events. */
        @Override
        public void addStatusEvent(Status status) {
            // intentionally empty
        }

        /** Implements the abstract method required by the base class. */
        @Override
        protected PrintStream getPrintStream() {
            // The base class stores the desired target name in the field "target".
            // If it equals "System.err" (ignoring case) we return System.err,
            // otherwise we fall back to System.out.
            String target = getTargetViaReflection();
            return "System.err".equalsIgnoreCase(target) ? System.err : System.out;
        }

        /** Helper that reads the private/protected {@code target} field from the superclass. */
        private String getTargetViaReflection() {
            try {
                Field f = OnPrintStreamStatusListenerBase.class.getDeclaredField("target");
                f.setAccessible(true);
                Object value = f.get(this);
                return value == null ? null : value.toString();
            } catch (Exception e) {
                throw new AssertionError("Unable to read 'target' field via reflection", e);
            }
        }

        /** Public wrapper that sets the {@code target} field of the superclass. */
        public void setTarget(String target) {
            try {
                Field f = OnPrintStreamStatusListenerBase.class.getDeclaredField("target");
                f.setAccessible(true);
                f.set(this, target);
            } catch (Exception e) {
                throw new AssertionError("Unable to set 'target' field via reflection", e);
            }
        }

        /** Returns the {@code targetPrintStream} that the base class initialises in {@code start()}. */
        public PrintStream getTargetPrintStream() {
            try {
                Field f = OnPrintStreamStatusListenerBase.class.getDeclaredField("targetPrintStream");
                f.setAccessible(true);
                return (PrintStream) f.get(this);
            } catch (Exception e) {
                throw new AssertionError("Unable to read 'targetPrintStream' field via reflection", e);
            }
        }
    }

    @Test
    public void testStart() {
        // 1. Default listener – should use System.out
        TestListener defaultListener = new TestListener();
        assertFalse("Listener should not be started before start()", defaultListener.isStarted());

        defaultListener.start();

        assertTrue("Listener should be started after start()", defaultListener.isStarted());
        assertSame("Default targetPrintStream must be System.out",
                System.out, defaultListener.getTargetPrintStream());

        // 2. Listener with explicit target System.err
        TestListener errListener = new TestListener();
        errListener.setTarget("System.err");
        assertFalse("Listener should not be started before start()", errListener.isStarted());

        errListener.start();

        assertTrue("Listener should be started after start()", errListener.isStarted());
        assertSame("When target is System.err, targetPrintStream must be System.err",
                System.err, errListener.getTargetPrintStream());
    }
}
