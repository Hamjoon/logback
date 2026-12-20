package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.Status;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link StringListAppender}.
 *
 * The suite covers:
 *   • Basic happy‑path usage of all public methods.
 *   • Edge‑case behaviour when the layout is {@code null} or not started.
 *   • Exception scenarios (e.g., NPE when layout is missing).
 *   • Verification that the internal {@code strList} is correctly managed.
 */
public class StringListAppenderTest {

    /**
     * Minimal concrete {@link Layout} implementation used by the tests.
     * It records a simple “formatted:” prefix and honours the {@link LifeCycle}
     * contract required by {@code StringListAppender.start()}.
     */
    private static class SimpleStringLayout implements Layout<String> {
        private boolean started = false;

        @Override public void setContext(Context context) { /* no‑op */ }
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) { /* no‑op */ }
        @Override public void addInfo(String msg) { /* no‑op */ }
        @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addWarn(String msg) { /* no‑op */ }
        @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addError(String msg) { /* no‑op */ }
        @Override public void addError(String msg, Throwable ex) { /* no‑op */ }

        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }

        @Override public String doLayout(String event) {
            return "formatted:" + event;
        }

        // The remaining Layout methods are irrelevant for these tests.
        @Override public String getFileHeader() { return null; }
        @Override public String getPresentationHeader() { return null; }
        @Override public String getPresentationFooter() { return null; }
        @Override public String getFileFooter() { return null; }
        @Override public String getContentType() { return null; }
    }

    /**
     * Layout whose {@code doLayout} deliberately returns {@code null}.
     * Used to verify that {@code StringListAppender} stores the null value
     * without throwing.
     */
    private static class NullReturningLayout implements Layout<String> {
        private boolean started = false;

        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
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

        @Override public String doLayout(String event) { return null; }

        @Override public String getFileHeader() { return null; }
        @Override public String getPresentationHeader() { return null; }
        @Override public String getPresentationFooter() { return null; }
        @Override public String getFileFooter() { return null; }
        @Override public String getContentType() { return null; }
    }

    /**
     * Helper to create a fresh {@link StringListAppender} instance for each test.
     */
    private StringListAppender<String> createAppender() {
        return new StringListAppender<>();
    }

    // -----------------------------------------------------------------------
    // 1.  Public method: setLayout / getLayout
    // -----------------------------------------------------------------------
    @Test
    public void testSetAndGetLayout() {
        StringListAppender<String> appender = createAppender();
        SimpleStringLayout layout = new SimpleStringLayout();

        // initially null
        assertNull(appender.getLayout());

        appender.setLayout(layout);
        assertSame(layout, appender.getLayout());
    }

    // -----------------------------------------------------------------------
    // 2.  Public method: start()
    // -----------------------------------------------------------------------
    @Test
    public void testStartClearsListAndStartsWhenLayoutStarted() {
        StringListAppender<String> appender = createAppender();
        SimpleStringLayout layout = new SimpleStringLayout();
        layout.start();                     // layout is started
        appender.setLayout(layout);

        // Fill the list before start to verify it gets cleared.
        appender.strList.add("pre‑existing");
        assertEquals(1, appender.strList.size());

        appender.start();

        // List must be empty and the appender must be started.
        assertTrue(appender.strList.isEmpty());
        assertTrue(appender.isStarted());
    }

    @Test
    public void testStartDoesNotStartWhenLayoutIsNull() {
        StringListAppender<String> appender = createAppender();
        appender.setLayout(null);   // explicit null
        appender.start();

        assertFalse(appender.isStarted());
    }

    @Test
    public void testStartDoesNotStartWhenLayoutNotStarted() {
        StringListAppender<String> appender = createAppender();
        SimpleStringLayout layout = new SimpleStringLayout(); // not started
        appender.setLayout(layout);
        appender.start();

        assertFalse(appender.isStarted());
    }

    // -----------------------------------------------------------------------
    // 3.  Public method: stop()
    // -----------------------------------------------------------------------
    @Test
    public void testStopTransitionsToStoppedState() {
        StringListAppender<String> appender = createAppender();
        SimpleStringLayout layout = new SimpleStringLayout();
        layout.start();
        appender.setLayout(layout);
        appender.start();

        assertTrue(appender.isStarted());

        appender.stop();
        assertFalse(appender.isStarted());
    }

    // -----------------------------------------------------------------------
    // 4.  Public method: append() via doAppend()
    // -----------------------------------------------------------------------
    @Test
    public void testDoAppendAddsFormattedStringToList() {
        StringListAppender<String> appender = createAppender();
        SimpleStringLayout layout = new SimpleStringLayout();
        layout.start();
        appender.setLayout(layout);
        appender.start();

        appender.doAppend("hello");

        List<String> list = appender.strList;
        assertEquals(1, list.size());
        assertEquals("formatted:hello", list.get(0));
    }

    @Test(expected = NullPointerException.class)
    public void testDoAppendThrowsNPEWhenLayoutIsNull() {
        StringListAppender<String> appender = createAppender();
        appender.setLayout(null);
        // start does not matter – we directly invoke doAppend to hit the NPE.
        appender.doAppend("boom");
    }

    @Test
    public void testDoAppendHandlesLayoutReturningNull() {
        StringListAppender<String> appender = createAppender();
        NullReturningLayout layout = new NullReturningLayout();
        layout.start();
        appender.setLayout(layout);
        appender.start();

        appender.doAppend("any");

        assertEquals(1, appender.strList.size());
        assertNull(appender.strList.get(0));
    }

    // -----------------------------------------------------------------------
    // 5.  Interaction: changing layout after start
    // -----------------------------------------------------------------------
    @Test
    public void testChangingLayoutAfterStartAffectsSubsequentAppends() {
        StringListAppender<String> appender = createAppender();
        SimpleStringLayout layout1 = new SimpleStringLayout();
        layout1.start();
        appender.setLayout(layout1);
        appender.start();

        appender.doAppend("first");
        assertEquals("formatted:first", appender.strList.get(0));

        // Switch to a different layout that prefixes differently.
        Layout<String> layout2 = new Layout<String>() {
            private boolean started = false;
            @Override public void setContext(Context context) {}
            @Override public Context getContext() { return null; }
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
            @Override public String doLayout(String event) { return "alt:" + event; }
            @Override public String getFileHeader() { return null; }
            @Override public String getPresentationHeader() { return null; }
            @Override public String getPresentationFooter() { return null; }
            @Override public String getFileFooter() { return null; }
            @Override public String getContentType() { return null; }
        };
        layout2.start();
        appender.setLayout(layout2);

        appender.doAppend("second");
        assertEquals(2, appender.strList.size());
        assertEquals("alt:second", appender.strList.get(1));
    }

    // -----------------------------------------------------------------------
    // 6.  Verify that start() always clears the internal list
    // -----------------------------------------------------------------------
    @Test
    public void testRepeatedStartClearsListEachTime() {
        StringListAppender<String> appender = createAppender();
        SimpleStringLayout layout = new SimpleStringLayout();
        layout.start();
        appender.setLayout(layout);
        appender.start();

        appender.doAppend("a");
        assertEquals(1, appender.strList.size());

        // Second start should wipe the list.
        appender.start();
        assertTrue(appender.strList.isEmpty());
    }
}
