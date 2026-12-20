package ch.qos.logback.core.testUtil;
import ch.qos.logback.core.spi.LifeCycle;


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
 * Public methods of {@link StringListAppender} (including signatures):
 *
 * <ul>
 *   <li>void start()</li>
 *   <li>void stop()</li>
 *   <li>Layout<E> getLayout()</li>
 *   <li>void setLayout(Layout<E> layout)</li>
 *   <li>List<String> strList (public field)</li>
 * </ul>
 *
 * The {@code append(E)} method is {@code protected} (inherited from {@link AppenderBase})
 * and is exercised indirectly via {@code doAppend(E)}.
 *
 * The test suite below provides:
 * <ol>
 *   <li>basic sanity checks for each public method,</li>
 *   <li>edge‑case tests for {@code start()} when the layout is {@code null} or not started,</li>
 *   <li>verification that {@code append} stores the exact string returned by the layout,</li>
 *   <li>behaviour when the layout returns {@code null}, and</li>
 *   <li>lifecycle checks for {@code start()} and {@code stop()}.</li>
 * </ol>
 *
 * A minimal concrete {@link Layout} implementation is provided as an inner class
 * ({@code SimpleStringLayout}) so that no external mocking framework is required.
 */
public class StringListAppenderTest {

    /**
     * Minimal {@link Layout} implementation used for the tests.
     * It simply prefixes the incoming event with a constant string.
     */
    private static class SimpleStringLayout implements Layout<String>, LifeCycle {

        private boolean started = false;
        private final String prefix;

        SimpleStringLayout(String prefix) {
            this.prefix = prefix;
        }

        @Override
        public String doLayout(String event) {
            // Return null deliberately if event itself is null – this helps test the null‑result edge case.
            return event == null ? null : prefix + event;
        }

        // The following methods are required by the Layout interface but are irrelevant for the tests.
        @Override public String getFileHeader() { return null; }
        @Override public String getPresentationHeader() { return null; }
        @Override public String getPresentationFooter() { return null; }
        @Override public String getFileFooter() { return null; }
        @Override public String getContentType() { return null; }

        // LifeCycle methods
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }

        // ContextAware methods – no‑op implementations are sufficient for the test harness.
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /**
     * Helper that creates a fresh {@link StringListAppender} with a started layout.
     */
    private StringListAppender<String> createStartedAppender(String prefix) {
        StringListAppender<String> appender = new StringListAppender<>();
        SimpleStringLayout layout = new SimpleStringLayout(prefix);
        layout.start();                     // ensure layout.isStarted() == true
        appender.setLayout(layout);
        appender.start();                   // should delegate to super.start()
        return appender;
    }

    // -------------------------------------------------------------------------
    // Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testSetAndGetLayout() {
        StringListAppender<String> appender = new StringListAppender<>();
        SimpleStringLayout layout = new SimpleStringLayout(">>");
        appender.setLayout(layout);
        assertSame("The layout returned by getLayout() must be the same instance that was set",
                layout, appender.getLayout());
    }

    @Test
    public void testStartClearsList() {
        StringListAppender<String> appender = new StringListAppender<>();
        // Populate the list manually to simulate previous activity
        appender.strList.add("old1");
        appender.strList.add("old2");
        assertEquals(2, appender.strList.size());

        // Provide a started layout so that super.start() is invoked
        SimpleStringLayout layout = new SimpleStringLayout(">>");
        layout.start();
        appender.setLayout(layout);

        appender.start();   // should clear the list
        assertTrue("List must be empty after start()", appender.strList.isEmpty());
    }

    @Test
    public void testAppendAddsFormattedString() {
        StringListAppender<String> appender = createStartedAppender(">>");
        appender.doAppend("event");
        List<String> list = appender.strList;
        assertEquals(1, list.size());
        assertEquals(">>event", list.get(0));
    }

    @Test
    public void testAppendWithNullResult() {
        // Layout that deliberately returns null for a specific input
        class NullReturningLayout implements Layout<String>, LifeCycle {
            private boolean started = false;
            @Override public String doLayout(String event) { return null; }
            @Override public String getFileHeader() { return null; }
            @Override public String getPresentationHeader() { return null; }
            @Override public String getPresentationFooter() { return null; }
            @Override public String getFileFooter() { return null; }
            @Override public String getContentType() { return null; }
            @Override public void start() { started = true; }
            @Override public void stop() { started = false; }
            @Override public boolean isStarted() { return started; }
            @Override public void setContext(Context context) {}
            @Override public Context getContext() { return null; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
        }

        StringListAppender<String> appender = new StringListAppender<>();
        NullReturningLayout layout = new NullReturningLayout();
        layout.start();
        appender.setLayout(layout);
        appender.start();

        appender.doAppend("any");
        assertEquals(1, appender.strList.size());
        assertNull("When layout returns null, the stored element must be null", appender.strList.get(0));
    }

    @Test
    public void testStopResetsStartedFlag() {
        StringListAppender<String> appender = createStartedAppender(">>");
        assertTrue("Appender should be started after successful start()", appender.isStarted());

        appender.stop();
        assertFalse("Appender must report not started after stop()", appender.isStarted());
    }

    // -------------------------------------------------------------------------
    // Edge‑case & exception handling tests
    // -------------------------------------------------------------------------

    @Test
    public void testStartWithNullLayoutDoesNotStartAppender() {
        StringListAppender<String> appender = new StringListAppender<>();
        appender.setLayout(null);   // explicit null
        appender.start();

        // According to the implementation, super.start() is NOT called.
        assertFalse("Appender must not be started when layout is null", appender.isStarted());
        // The internal list must still be cleared.
        assertTrue("List must be cleared even when layout is null", appender.strList.isEmpty());
    }

    @Test
    public void testStartWithLayoutNotStartedDoesNotStartAppender() {
        StringListAppender<String> appender = new StringListAppender<>();
        SimpleStringLayout layout = new SimpleStringLayout(">>");
        // NOTE: we deliberately do NOT call layout.start()
        appender.setLayout(layout);
        appender.start();

        assertFalse("Appender must not be started when layout is not started", appender.isStarted());
        // List is cleared regardless of layout state.
        assertTrue("List must be cleared even when layout is not started", appender.strList.isEmpty());
    }

    @Test
    public void testMultipleStartsClearListEachTime() {
        StringListAppender<String> appender = new StringListAppender<>();
        SimpleStringLayout layout = new SimpleStringLayout(">>");
        layout.start();
        appender.setLayout(layout);

        // First start – list cleared
        appender.strList.add("first");
        appender.start();
        assertTrue(appender.strList.isEmpty());

        // Append something, then start again – list should be cleared again
        appender.doAppend("event1");
        assertEquals(1, appender.strList.size());

        appender.start();   // second start
        assertTrue("List must be empty after second start()", appender.strList.isEmpty());
    }

    @Test
    public void testChangingLayoutAfterStartAffectsSubsequentAppends() {
        StringListAppender<String> appender = new StringListAppender<>();
        SimpleStringLayout firstLayout = new SimpleStringLayout("first-");
        firstLayout.start();
        appender.setLayout(firstLayout);
        appender.start();

        appender.doAppend("msg");
        assertEquals("first-msg", appender.strList.get(0));

        // Switch to a different layout
        SimpleStringLayout secondLayout = new SimpleStringLayout("second-");
        secondLayout.start();
        appender.setLayout(secondLayout);

        appender.doAppend("msg");
        assertEquals(2, appender.strList.size());
        assertEquals("second-msg", appender.strList.get(1));
    }

    // -------------------------------------------------------------------------
    // Additional sanity checks for getters/setters
    // -------------------------------------------------------------------------

    @Test
    public void testGetterReturnsNullWhenNoLayoutSet() {
        StringListAppender<String> appender = new StringListAppender<>();
        assertNull("getLayout() should return null when no layout has been set", appender.getLayout());
    }
}
