package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Comprehensive unit tests for {@link StringListAppender}.
 */
public class StringListAppenderTest {

    /**
     * Minimal concrete {@link Layout} implementation used for testing.
     */
    private static class SimpleLayout<E> implements Layout<E>, ContextAware {

        private boolean started = false;
        private Context context;

        @Override
        public String doLayout(E event) {
            // Simple deterministic conversion – useful for assertions.
            return "formatted:" + (event == null ? "null" : event.toString());
        }

        // ----- LifeCycle methods -------------------------------------------------
        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        // ----- Header / Footer / ContentType (not used in tests) -----------------
        @Override
        public String getFileHeader() { return null; }

        @Override
        public String getPresentationHeader() { return null; }

        @Override
        public String getPresentationFooter() { return null; }

        @Override
        public String getFileFooter() { return null; }

        @Override
        public String getContentType() { return null; }

        // ----- ContextAware methods -----------------------------------------------
        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return this.context;
        }

        @Override
        public void addStatus(Status status) {
            // No‑op for test purposes.
        }

        @Override
        public void addInfo(String msg) {
            // No‑op.
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // No‑op.
        }

        @Override
        public void addWarn(String msg) {
            // No‑op.
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // No‑op.
        }

        @Override
        public void addError(String msg) {
            // No‑op.
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // No‑op.
        }
    }

    /**
     * Verify that {@code start()} clears the internal list and starts the appender
     * when a non‑null, started layout is supplied.
     */
    @Test
    public void testStartClearsListAndStartsWhenLayoutStarted() {
        StringListAppender<String> appender = new StringListAppender<>();

        // Populate the list before start to ensure it gets cleared.
        appender.strList.add("preExisting");

        SimpleLayout<String> layout = new SimpleLayout<>();
        layout.start();                     // layout is started
        appender.setLayout(layout);

        appender.start();

        // List must be cleared.
        assertTrue("strList should be empty after start()", appender.strList.isEmpty());

        // Appender must be marked as started (delegates to AppenderBase).
        assertTrue("Appender should be started when layout is started", appender.isStarted());
    }

    /**
     * Verify that {@code start()} clears the internal list but does NOT start the
     * appender when the layout is {@code null}.
     */
    @Test
    public void testStartDoesNotStartWhenLayoutIsNull() {
        StringListAppender<String> appender = new StringListAppender<>();

        // Pre‑populate list.
        appender.strList.add("something");

        // No layout is set (null).
        appender.start();

        // List must be cleared.
        assertTrue("strList should be cleared even when layout is null", appender.strList.isEmpty());

        // Appender must not be started.
        assertFalse("Appender should NOT be started when layout is null", appender.isStarted());
    }

    /**
     * Verify that {@code start()} clears the internal list but does NOT start the
     * appender when a layout is present but not started.
     */
    @Test
    public void testStartDoesNotStartWhenLayoutNotStarted() {
        StringListAppender<String> appender = new StringListAppender<>();

        // Pre‑populate list.
        appender.strList.add("old");

        SimpleLayout<String> layout = new SimpleLayout<>(); // not started
        appender.setLayout(layout);

        appender.start();

        // List must be cleared.
        assertTrue("strList should be cleared when layout is not started", appender.strList.isEmpty());

        // Appender must not be started.
        assertFalse("Appender should NOT be started when layout is not started", appender.isStarted());
    }

    /**
     * Verify that {@code doAppend()} (inherited from {@link AppenderBase}) correctly
     * delegates to {@code append()} and that the formatted string is stored.
     */
    @Test
    public void testAppendAddsFormattedString() {
        StringListAppender<String> appender = new StringListAppender<>();

        SimpleLayout<String> layout = new SimpleLayout<>();
        layout.start();                     // ensure layout.isStarted() == true
        appender.setLayout(layout);
        appender.start();                   // now the appender is started

        // Append several events.
        appender.doAppend("eventOne");
        appender.doAppend("eventTwo");
        appender.doAppend(null);            // also test a null event

        List<String> captured = appender.strList;

        assertEquals("Three entries should have been captured", 3, captured.size());
        assertEquals("formatted:eventOne", captured.get(0));
        assertEquals("formatted:eventTwo", captured.get(1));
        assertEquals("formatted:null", captured.get(2));
    }

    /**
     * Verify that {@code stop()} correctly changes the started state of the appender.
     */
    @Test
    public void testStopChangesStartedFlag() {
        StringListAppender<String> appender = new StringListAppender<>();

        SimpleLayout<String> layout = new SimpleLayout<>();
        layout.start();
        appender.setLayout(layout);
        appender.start();

        assertTrue("Appender should be started before stop()", appender.isStarted());

        appender.stop();

        assertFalse("Appender should not be started after stop()", appender.isStarted());
    }

    /**
     * Simple getter/setter sanity check for the layout property.
     */
    @Test
    public void testGetSetLayout() {
        StringListAppender<Integer> appender = new StringListAppender<>();
        SimpleLayout<Integer> layout = new SimpleLayout<>();

        // Initially null.
        assertNull("Layout should be null before being set", appender.getLayout());

        appender.setLayout(layout);
        assertSame("Getter should return the exact layout instance that was set", layout, appender.getLayout());
    }

    /**
     * Ensure that multiple calls to {@code start()} do not accumulate stale data
     * and that the started flag remains true after repeated starts when layout is ready.
     */
    @Test
    public void testRepeatedStartBehaviour() {
        StringListAppender<String> appender = new StringListAppender<>();

        SimpleLayout<String> layout = new SimpleLayout<>();
        layout.start();
        appender.setLayout(layout);

        // First start – should clear list and start.
        appender.strList.add("old");
        appender.start();
        assertTrue(appender.isStarted());
        assertTrue(appender.strList.isEmpty());

        // Append something.
        appender.doAppend("first");
        assertEquals(1, appender.strList.size());

        // Second start – should clear again but stay started.
        appender.start();
        assertTrue(appender.isStarted());
        assertTrue("List must be cleared on second start", appender.strList.isEmpty());
    }
}
