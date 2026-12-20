package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link StringListAppender}.
 *
 * The tests use a minimal concrete {@link Layout} implementation
 * ( {@code SimpleStringLayout} ) that satisfies the {@link Layout} contract
 * without pulling in any external library code.  This respects the
 * requirement to avoid mocking or subclassing abstract library classes.
 */
public class StringListAppenderTest {

    /**
     * Very small {@link Layout} implementation used only for testing.
     * It records whether {@link #start()} has been called and returns a
     * deterministic string for {@link #doLayout(Object)}.
     */
    private static class SimpleStringLayout implements Layout<String> {

        private boolean started = false;
        private Context context = null;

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

        @Override
        public String doLayout(String event) {
            // Return a simple transformation that makes test expectations clear.
            return event == null ? "null-event" : ("formatted:" + event);
        }

        // The remaining Layout methods are not needed for the current tests.
        @Override public String getFileHeader() { return null; }
        @Override public String getPresentationHeader() { return null; }
        @Override public String getPresentationFooter() { return null; }
        @Override public String getFileFooter() { return null; }
        @Override public String getContentType() { return null; }

        // ContextAware methods – no‑op implementations are sufficient.
        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return this.context; }
        @Override public void addStatus(Status status) { /* no‑op */ }
        @Override public void addInfo(String msg) { /* no‑op */ }
        @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addWarn(String msg) { /* no‑op */ }
        @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addError(String msg) { /* no‑op */ }
        @Override public void addError(String msg, Throwable ex) { /* no‑op */ }
    }

    /** Helper to create a fresh appender with a started layout. */
    private StringListAppender<String> createStartedAppender() {
        StringListAppender<String> appender = new StringListAppender<>();
        SimpleStringLayout layout = new SimpleStringLayout();
        layout.start();                       // make the layout started
        appender.setLayout(layout);
        appender.start();                    // start the appender (it will be started because layout.isStarted())
        return appender;
    }

    @Test
    public void testSetAndGetLayout() {
        StringListAppender<String> appender = new StringListAppender<>();
        SimpleStringLayout layout = new SimpleStringLayout();
        appender.setLayout(layout);
        assertSame("Getter should return the same layout that was set", layout, appender.getLayout());
    }

    @Test
    public void testStartClearsListWhenLayoutIsStarted() {
        StringListAppender<String> appender = new StringListAppender<>();
        SimpleStringLayout layout = new SimpleStringLayout();
        layout.start();                       // layout is started
        appender.setLayout(layout);

        // Pre‑populate the list to ensure start() clears it.
        appender.strList.add("pre‑existing");
        assertEquals("Pre‑condition: list should contain one element", 1, appender.strList.size());

        appender.start();                     // should clear list and start the appender
        assertTrue("Appender must be started when layout is started", appender.isStarted());
        assertTrue("strList must be cleared by start()", appender.strList.isEmpty());
    }

    @Test
    public void testStartDoesNotStartWhenLayoutIsNull() {
        StringListAppender<String> appender = new StringListAppender<>();
        // No layout is set (null)
        appender.strList.add("something");
        appender.start();
        assertFalse("Appender must NOT be started when layout is null", appender.isStarted());
        assertTrue("strList must still be cleared even if layout is null", appender.strList.isEmpty());
    }

    @Test
    public void testStartDoesNotStartWhenLayoutNotStarted() {
        StringListAppender<String> appender = new StringListAppender<>();
        SimpleStringLayout layout = new SimpleStringLayout(); // layout not started
        appender.setLayout(layout);
        appender.strList.add("foo");
        appender.start();
        assertFalse("Appender must NOT be started when layout.isStarted() is false", appender.isStarted());
        assertTrue("strList must be cleared even when layout is not started", appender.strList.isEmpty());
    }

    @Test
    public void testAppendAddsFormattedString() {
        StringListAppender<String> appender = createStartedAppender();

        // Append a few events
        appender.doAppend("event1");
        appender.doAppend("event2");
        appender.doAppend(null); // test handling of a null event

        List<String> captured = appender.strList;
        assertEquals("Three events should have been appended", 3, captured.size());
        assertEquals("formatted:event1", captured.get(0));
        assertEquals("formatted:event2", captured.get(1));
        assertEquals("null-event", captured.get(2));
    }

    @Test
    public void testStopDelegatesToSuperAndChangesState() {
        StringListAppender<String> appender = createStartedAppender();
        assertTrue("Pre‑condition: appender must be started", appender.isStarted());

        appender.stop();
        assertFalse("Appender must be stopped after calling stop()", appender.isStarted());
    }

    @Test
    public void testAppendDoesNotThrowWhenAppenderNotStarted() {
        // Build an appender whose layout is started, but we deliberately do NOT start the appender.
        StringListAppender<String> appender = new StringListAppender<>();
        SimpleStringLayout layout = new SimpleStringLayout();
        layout.start();
        appender.setLayout(layout);

        // According to AppenderBase contract, doAppend should safely ignore the call
        // when the appender is not started. We verify that no exception is thrown
        // and that the internal list remains untouched.
        try {
            appender.doAppend("ignored");
        } catch (Exception e) {
            fail("doAppend should not throw when the appender is not started, but got: " + e);
        }
        assertTrue("strList must stay empty when appender is not started", appender.strList.isEmpty());
    }
}
