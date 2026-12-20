package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.Status;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Test suite for {@link StringListAppender}.
 * The tests use a tiny concrete {@link Layout} implementation defined
 * inside the test class – no external mocking frameworks are used.
 */
public class StringListAppenderTest {

    /** Simple Layout implementation that records whether it has been started. */
    private static class SimpleLayout implements Layout<String> {
        private boolean started = false;
        private final String prefix;

        SimpleLayout(String prefix) {
            this.prefix = prefix;
        }

        @Override
        public String doLayout(String event) {
            // Return a deterministic string – handle null gracefully.
            return prefix + (event == null ? "null" : event);
        }

        // ----- LifeCycle methods -----
        @Override
        public void start() { started = true; }

        @Override
        public void stop() { started = false; }

        @Override
        public boolean isStarted() { return started; }

        // ----- ContextAware methods (no‑op for the test) -----
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        // ----- Header / footer methods (not used) -----
        @Override public String getFileHeader() { return null; }
        @Override public String getPresentationHeader() { return null; }
        @Override public String getPresentationFooter() { return null; }
        @Override public String getFileFooter() { return null; }
        @Override public String getContentType() { return null; }
    }

    /* --------------------------------------------------------------------- */
    /* 1.  Basic start/stop behaviour                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStartClearsListAndStartsWhenLayoutStarted() {
        StringListAppender<String> appender = new StringListAppender<>();
        SimpleLayout layout = new SimpleLayout(">>");
        layout.start();                     // make layout started
        appender.setLayout(layout);

        // Fill the list with dummy data before start()
        appender.strList.add("old");
        assertEquals(1, appender.strList.size());

        appender.start();

        // List must be cleared
        assertTrue(appender.strList.isEmpty());
        // Appender must be started because layout was started
        assertTrue(appender.isStarted());
    }

    @Test
    public void testStartDoesNotStartWhenLayoutIsNull() {
        StringListAppender<String> appender = new StringListAppender<>();
        // No layout set (null)
        appender.start();

        assertFalse(appender.isStarted());
        // The list should still be cleared
        assertTrue(appender.strList.isEmpty());
    }

    @Test
    public void testStartDoesNotStartWhenLayoutNotStarted() {
        StringListAppender<String> appender = new StringListAppender<>();
        SimpleLayout layout = new SimpleLayout(">>"); // not started
        appender.setLayout(layout);

        appender.start();

        assertFalse(appender.isStarted());
        // List cleared even if not started
        assertTrue(appender.strList.isEmpty());
    }

    @Test
    public void testStopChangesStartedState() {
        StringListAppender<String> appender = new StringListAppender<>();
        SimpleLayout layout = new SimpleLayout(">>");
        layout.start();
        appender.setLayout(layout);
        appender.start();

        assertTrue(appender.isStarted());

        appender.stop();

        assertFalse(appender.isStarted());
    }

    /* --------------------------------------------------------------------- */
    /* 2.  Layout getter / setter                                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetAndGetLayout() {
        StringListAppender<String> appender = new StringListAppender<>();
        SimpleLayout layout = new SimpleLayout(">>");
        appender.setLayout(layout);
        assertSame(layout, appender.getLayout());
    }

    /* --------------------------------------------------------------------- */
    /* 3.  Append behaviour (via doAppend)                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAppendAddsFormattedString() {
        StringListAppender<String> appender = new StringListAppender<>();
        SimpleLayout layout = new SimpleLayout(">>");
        layout.start();
        appender.setLayout(layout);
        appender.start();

        appender.doAppend("event1");
        appender.doAppend("event2");

        List<String> list = appender.strList;
        assertEquals(2, list.size());
        assertEquals(">>event1", list.get(0));
        assertEquals(">>event2", list.get(1));
    }

    @Test
    public void testAppendHandlesNullEvent() {
        StringListAppender<String> appender = new StringListAppender<>();
        SimpleLayout layout = new SimpleLayout(">>");
        layout.start();
        appender.setLayout(layout);
        appender.start();

        appender.doAppend(null);

        assertEquals(1, appender.strList.size());
        assertEquals(">>null", appender.strList.get(0));
    }

    @Test
    public void testAppendWhenLayoutReturnsNull() {
        // Layout that deliberately returns null from doLayout
        Layout<String> nullReturningLayout = new Layout<String>() {
            private boolean started = true;
            @Override public String doLayout(String event) { return null; }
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
            @Override public String getFileHeader() { return null; }
            @Override public String getPresentationHeader() { return null; }
            @Override public String getPresentationFooter() { return null; }
            @Override public String getFileFooter() { return null; }
            @Override public String getContentType() { return null; }
        };

        StringListAppender<String> appender = new StringListAppender<>();
        appender.setLayout(nullReturningLayout);
        appender.start();

        appender.doAppend("anything");

        assertEquals(1, appender.strList.size());
        assertNull(appender.strList.get(0));
    }

    @Test
    public void testDoAppendIgnoredWhenAppenderStopped() {
        StringListAppender<String> appender = new StringListAppender<>();
        SimpleLayout layout = new SimpleLayout(">>");
        layout.start();
        appender.setLayout(layout);
        appender.start();
        assertTrue(appender.isStarted());

        // Stop the appender – after this, doAppend should be a no‑op
        appender.stop();
        assertFalse(appender.isStarted());

        appender.doAppend("shouldBeIgnored");
        assertTrue(appender.strList.isEmpty());
    }
}
