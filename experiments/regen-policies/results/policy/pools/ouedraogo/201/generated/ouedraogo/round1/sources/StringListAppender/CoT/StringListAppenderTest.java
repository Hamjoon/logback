package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Unit tests for {@link StringListAppender}.
 *
 * The tests cover:
 * 1. Public API (start, stop, setLayout, getLayout).
 * 2. Normal operation of {@code doAppend} via the inherited {@code doAppend} method.
 * 3. Edge‑cases such as null layout, layout not started, layout returning {@code null},
 *    and layout throwing an exception.
 *
 * All tests use concrete implementations of {@link Layout} created as simple
 * inner classes – no mocking or subclassing of abstract Logback classes is performed.
 */
public class StringListAppenderTest {

    /** ----------------------------------------------------------------------
     *  Helper concrete Layout implementation used in most tests.
     *  It records whether {@code start()} has been called and simply
     *  returns a formatted string for the supplied event.
     * ---------------------------------------------------------------------- */
    private static class SimpleStringLayout implements Layout<String> {
        private boolean started = false;
        private Context context; // not used but required by the interface

        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return this.context; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }

        @Override public String doLayout(String event) {
            return "LAYOUTED:" + event;
        }

        // The remaining methods are not used by the tests – return null / defaults.
        @Override public String getFileHeader() { return null; }
        @Override public String getPresentationHeader() { return null; }
        @Override public String getPresentationFooter() { return null; }
        @Override public String getFileFooter() { return null; }
        @Override public String getContentType() { return null; }
    }

    /** ----------------------------------------------------------------------
     *  Layout that returns {@code null} from {@code doLayout}.
     * ---------------------------------------------------------------------- */
    private static class NullReturningLayout implements Layout<String> {
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }

        @Override public String doLayout(String event) { return null; }

        @Override public String getFileHeader() { return null; }
        @Override public String getPresentationHeader() { return null; }
        @Override public String getPresentationFooter() { return null; }
        @Override public String getFileFooter() { return null; }
        @Override public String getContentType() { return null; }
    }

    /** ----------------------------------------------------------------------
     *  Layout that throws a RuntimeException from {@code doLayout}.
     * ---------------------------------------------------------------------- */
    private static class ExceptionThrowingLayout implements Layout<String> {
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }

        @Override public String doLayout(String event) {
            throw new IllegalStateException("forced exception");
        }

        @Override public String getFileHeader() { return null; }
        @Override public String getPresentationHeader() { return null; }
        @Override public String getPresentationFooter() { return null; }
        @Override public String getFileFooter() { return null; }
        @Override public String getContentType() { return null; }
    }

    /** ----------------------------------------------------------------------
     *  1. Public method signatures of {@link StringListAppender}
     *
     *  - void start()
     *  - void stop()
     *  - Layout<E> getLayout()
     *  - void setLayout(Layout<E> layout)
     *
     *  (Inherited public methods such as doAppend, isStarted, etc. are also
     *   exercised indirectly in the tests below.)
     * ---------------------------------------------------------------------- */

    /** ----------------------------------------------------------------------
     *  Test that {@code start()} clears the internal list and starts the appender
     *  when a non‑null, started layout is supplied.
     * ---------------------------------------------------------------------- */
    @Test
    public void testStartClearsListAndStartsWhenLayoutStarted() {
        StringListAppender<String> appender = new StringListAppender<>();
        SimpleStringLayout layout = new SimpleStringLayout();
        layout.start();                     // layout is started
        appender.setLayout(layout);

        // Populate list before start
        appender.strList.add("preExisting");
        assertEquals(1, appender.strList.size());

        appender.start();

        // List must be cleared
        assertTrue(appender.strList.isEmpty());

        // Appender should be marked as started
        assertTrue(appender.isStarted());
    }

    /** ----------------------------------------------------------------------
     *  Test that {@code start()} does NOT start the appender when layout is null.
     * ---------------------------------------------------------------------- */
    @Test
    public void testStartDoesNotStartWhenLayoutIsNull() {
        StringListAppender<String> appender = new StringListAppender<>();
        appender.setLayout(null);
        appender.start();

        // Appender must remain stopped
        assertFalse(appender.isStarted());
    }

    /** ----------------------------------------------------------------------
     *  Test that {@code start()} does NOT start the appender when the layout
     *  exists but is NOT started.
     * ---------------------------------------------------------------------- */
    @Test
    public void testStartDoesNotStartWhenLayoutNotStarted() {
        StringListAppender<String> appender = new StringListAppender<>();
        SimpleStringLayout layout = new SimpleStringLayout(); // not started
        appender.setLayout(layout);
        appender.start();

        assertFalse(appender.isStarted());
    }

    /** ----------------------------------------------------------------------
     *  Verify simple getter/setter behaviour for the layout.
     * ---------------------------------------------------------------------- */
    @Test
    public void testSetAndGetLayout() {
        StringListAppender<String> appender = new StringListAppender<>();
        SimpleStringLayout layout = new SimpleStringLayout();
        appender.setLayout(layout);
        assertSame(layout, appender.getLayout());
    }

    /** ----------------------------------------------------------------------
     *  Normal operation: after a proper start, calling {@code doAppend}
     *  should add the formatted string to {@code strList}.
     * ---------------------------------------------------------------------- */
    @Test
    public void testDoAppendAddsFormattedString() {
        StringListAppender<String> appender = new StringListAppender<>();
        SimpleStringLayout layout = new SimpleStringLayout();
        layout.start();
        appender.setLayout(layout);
        appender.start();

        String event = "myEvent";
        appender.doAppend(event); // uses protected append internally

        List<String> captured = appender.strList;
        assertEquals(1, captured.size());
        assertEquals("LAYOUTED:" + event, captured.get(0));
    }

    /** ----------------------------------------------------------------------
     *  Edge case: calling {@code doAppend} when layout is null should raise
     *  a NullPointerException (the implementation does not guard against it).
     * ---------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testDoAppendWithNullLayoutThrowsNPE() {
        StringListAppender<String> appender = new StringListAppender<>();
        appender.setLayout(null);
        // start does not matter – we directly invoke doAppend to hit the NPE
        appender.doAppend("event");
    }

    /** ----------------------------------------------------------------------
     *  Edge case: layout that returns {@code null} – the null value should be
     *  added to the list (no exception should be thrown).
     * ---------------------------------------------------------------------- */
    @Test
    public void testDoAppendWhenLayoutReturnsNullAddsNull() {
        StringListAppender<String> appender = new StringListAppender<>();
        NullReturningLayout layout = new NullReturningLayout();
        layout.start();
        appender.setLayout(layout);
        appender.start();

        appender.doAppend("anyEvent");

        assertEquals(1, appender.strList.size());
        assertNull(appender.strList.get(0));
    }

    /** ----------------------------------------------------------------------
     *  Edge case: layout throws a runtime exception – the exception must
     *  propagate out of {@code doAppend}.
     * ---------------------------------------------------------------------- */
    @Test(expected = IllegalStateException.class)
    public void testDoAppendWhenLayoutThrowsExceptionPropagates() {
        StringListAppender<String> appender = new StringListAppender<>();
        ExceptionThrowingLayout layout = new ExceptionThrowingLayout();
        layout.start();
        appender.setLayout(layout);
        appender.start();

        // The following call should throw IllegalStateException from the layout
        appender.doAppend("trigger");
    }

    /** ----------------------------------------------------------------------
     *  Verify that {@code stop()} correctly stops the appender.
     * ---------------------------------------------------------------------- */
    @Test
    public void testStopStopsAppender() {
        StringListAppender<String> appender = new StringListAppender<>();
        SimpleStringLayout layout = new SimpleStringLayout();
        layout.start();
        appender.setLayout(layout);
        appender.start();

        assertTrue(appender.isStarted());

        appender.stop();

        assertFalse(appender.isStarted());
    }
}
