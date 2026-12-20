package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.StatusPrinter;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Unit tests for {@link OnPrintStreamStatusListenerBase}.
 *
 * The tests use a concrete subclass that supplies a {@link PrintStream}
 * backed by a {@link ByteArrayOutputStream} so that the printed output can be
 * inspected.  A tiny {@link Status} implementation ( {@link StubStatus} )
 * is provided for the purpose of the tests.
 *
 * All public methods of {@code OnPrintStreamStatusListenerBase} are exercised,
 * including the start/stop lifecycle, prefix handling, retrospective
 * configuration and the reset‑resistant flag.
 */
public class OnPrintStreamStatusListenerBaseTest {

    /**
     * Minimal concrete implementation of {@link OnPrintStreamStatusListenerBase}
     * that writes to an in‑memory stream.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        private final ByteArrayOutputStream baos = new ByteArrayOutputStream();
        private final PrintStream ps = new PrintStream(baos);

        @Override
        protected PrintStream getPrintStream() {
            return ps;
        }

        /** Returns everything that has been written so far. */
        String getOutput() {
            return baos.toString();
        }

        /** Clears the captured output. */
        void resetOutput() {
            baos.reset();
        }
    }

    /**
     * Very small {@link Status} implementation used only for testing.
     */
    private static class StubStatus implements Status {
        private final String message;
        private final long timestamp;

        StubStatus(String message, long timestamp) {
            this.message = message;
            this.timestamp = timestamp;
        }

        // ----- constants ----------------------------------------------------
        public static final int INFO = 0;
        public static final int WARN = 1;
        public static final int ERROR = 2;

        // ----- required methods ---------------------------------------------
        @Override
        public int getLevel() {
            return INFO;
        }

        @Override
        public int getEffectiveLevel() {
            return INFO;
        }

        @Override
        public Object getOrigin() {
            return null;
        }

        @Override
        public String getMessage() {
            return message;
        }

        @Override
        public Throwable getThrowable() {
            return null;
        }

        @Override
        public Long getDate() {
            return null;
        }

        @Override
        public long getTimestamp() {
            return timestamp;
        }

        @Override
        public boolean hasChildren() {
            return false;
        }

        @Override
        public void add(Status child) {
            // no‑op – not needed for the tests
        }

        @Override
        public boolean remove(Status child) {
            return false;
        }

        @Override
        public Iterator<Status> iterator() {
            return new ArrayList<Status>().iterator();
        }
    }

    /**
     * Verify that a status event is ignored when the listener has not been
     * started.
     */
    @Test
    public void addStatusEvent_notStarted_nothingPrinted() {
        TestListener listener = new TestListener();
        listener.addStatusEvent(new StubStatus("should not appear", System.currentTimeMillis()));
        assertEquals("No output expected before start()", "", listener.getOutput());
    }

    /**
     * Verify that after {@code start()} the listener prints the status
     * message using {@link StatusPrinter#buildStr}.
     */
    @Test
    public void addStatusEvent_started_messagePrinted() {
        TestListener listener = new TestListener();
        listener.start();
        listener.addStatusEvent(new StubStatus("hello‑world", System.currentTimeMillis()));
        String out = listener.getOutput();
        assertThat("Output should contain the message", out, Matchers.containsString("hello‑world"));
    }

    /**
     * Verify that a configured prefix is written before the formatted status.
     */
    @Test
    public void prefix_isWrittenBeforeMessage() {
        TestListener listener = new TestListener();
        listener.setPrefix("[PREFIX] ");
        listener.start();
        listener.resetOutput();

        listener.addStatusEvent(new StubStatus("msg‑with‑prefix", System.currentTimeMillis()));
        String out = listener.getOutput();
        assertThat("Output should start with the configured prefix",
                out, Matchers.startsWith("[PREFIX] "));
    }

    /**
     * The {@code start()} method must set {@code isStarted} to {@code true}
     * and invoke retrospective printing only when the retrospective threshold
     * is greater than zero.  When the context is {@code null} the retrospective
     * code should simply return without throwing.
     */
    @Test
    public void start_setsIsStarted_andHandlesRetrospectiveWhenContextIsNull() {
        TestListener listener = new TestListener();
        // force a non‑zero threshold to trigger the retrospective branch
        listener.setRetrospective(500L);
        // context is still null (default)
        listener.start();
        assertTrue("Listener should be marked as started", listener.isStarted());
        // No exception means retrospectivePrint handled the null context correctly
    }

    /**
     * Verify that {@code stop()} clears the started flag and that subsequent
     * status events are ignored.
     */
    @Test
    public void stop_resetsStartedFlag_andIgnoresFurtherEvents() {
        TestListener listener = new TestListener();
        listener.start();
        assertTrue(listener.isStarted());

        listener.stop();
        assertFalse("Listener should report not started after stop()", listener.isStarted());

        listener.addStatusEvent(new StubStatus("after‑stop", System.currentTimeMillis()));
        assertEquals("No output expected after stop()", "", listener.getOutput());
    }

    /**
     * Simple getter / setter for the retrospective threshold.
     */
    @Test
    public void retrospective_getSetWorks() {
        TestListener listener = new TestListener();
        listener.setRetrospective(12345L);
        assertEquals(12345L, listener.getRetrospective());
    }

    /**
     * Simple getter / setter for the prefix.
     */
    @Test
    public void prefix_getSetWorks() {
        TestListener listener = new TestListener();
        listener.setPrefix("my‑prefix");
        assertEquals("my‑prefix", listener.getPrefix());
    }

    /**
     * Verify the reset‑resistant flag behaviour.
     */
    @Test
    public void resetResistantFlag_behaviour() {
        TestListener listener = new TestListener();
        assertFalse("Default resetResistant should be false", listener.isResetResistant());

        listener.setResetResistant(true);
        assertTrue("Flag should be true after setter", listener.isResetResistant());

        listener.setResetResistant(false);
        assertFalse("Flag should be false after resetting", listener.isResetResistant());
    }
}
