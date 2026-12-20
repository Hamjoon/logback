package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.StatusPrinter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBaseTest {

    /**
     * Minimal concrete implementation of {@link Status} used only for the
     * assertions in this test suite.
     */
    private static class SimpleStatus implements Status {
        private final String message;
        private final long timestamp;

        SimpleStatus(String message, long timestamp) {
            this.message = message;
            this.timestamp = timestamp;
        }

        @Override public int getLevel() { return 0; }
        @Override public int getEffectiveLevel() { return 0; }
        @Override public Object getOrigin() { return null; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return null; }
        @Override public Long getDate() { return null; }
        @Override public long getTimestamp() { return timestamp; }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) { /* no‑op */ }
        @Override public boolean remove(Status child) { return false; }
        @Override public Iterator<Status> iterator() { return Collections.emptyIterator(); }
    }

    /**
     * Concrete subclass of the abstract class under test.  It simply
     * returns the {@link PrintStream} supplied at construction time.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        private final PrintStream ps;

        TestListener(PrintStream ps) {
            this.ps = ps;
        }

        @Override
        protected PrintStream getPrintStream() {
            return ps;
        }
    }

    /**
     * Helper that creates a fresh listener backed by a {@link ByteArrayOutputStream}
     * and returns both the listener and the output stream for easy inspection.
     */
    private static class ListenerWithOutput {
        final ByteArrayOutputStream baos = new ByteArrayOutputStream();
        final TestListener listener = new TestListener(new PrintStream(baos, true));

        String getOutput() {
            return baos.toString();
        }

        void resetOutput() {
            baos.reset();
        }
    }

    @Test
    public void testPrefixIsPrependedToPrintedMessage() {
        ListenerWithOutput holder = new ListenerWithOutput();
        TestListener listener = holder.listener;

        listener.setPrefix("PRE-");
        listener.start();

        SimpleStatus status = new SimpleStatus("hello‑world", System.currentTimeMillis());
        listener.addStatusEvent(status);

        String out = holder.getOutput();
        assertTrue("Output should start with the configured prefix", out.startsWith("PRE-"));
        assertTrue("Output should contain the original status message", out.contains("hello‑world"));
    }

    @Test
    public void testNoOutputWhenListenerNotStarted() {
        ListenerWithOutput holder = new ListenerWithOutput();
        TestListener listener = holder.listener;

        SimpleStatus status = new SimpleStatus("should‑not‑appear", System.currentTimeMillis());
        listener.addStatusEvent(status);

        assertEquals("No output should be produced when the listener has not been started",
                "", holder.getOutput());
    }

    @Test
    public void testStartSetsStartedFlagAndDoesNotThrowWhenContextIsNull() {
        ListenerWithOutput holder = new ListenerWithOutput();
        TestListener listener = holder.listener;

        // ensure the retrospective threshold is positive so that retrospectivePrint()
        // would be invoked – it must handle a null context gracefully.
        listener.setRetrospective(200L);
        listener.start();

        assertTrue("Listener must report started after start()", listener.isStarted());
        // No exception means the null‑context path was safe.
    }

    @Test
    public void testStartWithZeroRetrospectiveSkipsRetrospectivePrint() {
        ListenerWithOutput holder = new ListenerWithOutput();
        TestListener listener = holder.listener;

        listener.setRetrospective(0L); // disables retrospective printing
        listener.start();

        assertTrue("Listener must be started", listener.isStarted());
        // No further assertions – the important part is that start() completes
        // without trying to access a (null) context.
    }

    @Test
    public void testRetrospectiveGetterAndSetter() {
        ListenerWithOutput holder = new ListenerWithOutput();
        TestListener listener = holder.listener;

        listener.setRetrospective(12345L);
        assertEquals("Getter must return the value set by the setter",
                12345L, listener.getRetrospective());
    }

    @Test
    public void testResetResistantFlag() {
        ListenerWithOutput holder = new ListenerWithOutput();
        TestListener listener = holder.listener;

        assertFalse("Default reset‑resistant flag should be false", listener.isResetResistant());

        listener.setResetResistant(true);
        assertTrue("Flag must be true after setting to true", listener.isResetResistant());

        listener.setResetResistant(false);
        assertFalse("Flag must be false after setting to false", listener.isResetResistant());
    }

    @Test
    public void testAddStatusEventPrintsOnlyWhenStarted() {
        ListenerWithOutput holder = new ListenerWithOutput();
        TestListener listener = holder.listener;

        SimpleStatus first = new SimpleStatus("first", System.currentTimeMillis());
        SimpleStatus second = new SimpleStatus("second", System.currentTimeMillis());

        // not started – nothing should be printed
        listener.addStatusEvent(first);
        assertEquals("", holder.getOutput());

        // start – now events are printed
        listener.start();
        listener.addStatusEvent(first);
        String outAfterFirst = holder.getOutput();
        assertTrue(outAfterFirst.contains("first"));

        // stop – further events must be ignored
        listener.stop();
        holder.resetOutput();
        listener.addStatusEvent(second);
        assertEquals("No output after stop()", "", holder.getOutput());
    }

    @Test
    public void testPrefixCanBeNull() {
        ListenerWithOutput holder = new ListenerWithOutput();
        TestListener listener = holder.listener;

        listener.setPrefix(null); // explicitly set to null
        listener.start();

        SimpleStatus status = new SimpleStatus("noprefix", System.currentTimeMillis());
        listener.addStatusEvent(status);

        String out = holder.getOutput();
        assertFalse("Output must not start with \"null\" when prefix is null", out.startsWith("null"));
        assertTrue("Output must contain the status message", out.contains("noprefix"));
    }
}
