package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Unit tests for {@link StringListAppender}.
 * The tests cover the lifecycle handling (start/stop) and the
 * {@code append} behaviour with different {@link Layout}
 * implementations.
 */
public class StringListAppenderTest {

    /**
     * Minimal {@link Layout} implementation that appends a suffix
     * to the supplied event string. It also implements the required
     * LifeCycle and ContextAware methods with no‑op behaviour.
     */
    private static class SimpleLayout implements Layout<String> {
        private boolean started = false;

        @Override
        public String doLayout(String event) {
            return event + "-formatted";
        }

        // ----- LifeCycle -------------------------------------------------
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

        // ----- ContextAware -----------------------------------------------
        @Override
        public void setContext(Context context) {
            // no‑op for test
        }

        @Override
        public Context getContext() {
            return null;
        }

        @Override
        public void addStatus(Status status) {
            // no‑op for test
        }

        @Override
        public void addInfo(String msg) {
            // no‑op for test
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op for test
        }

        @Override
        public void addWarn(String msg) {
            // no‑op for test
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op for test
        }

        @Override
        public void addError(String msg) {
            // no‑op for test
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op for test
        }

        // ----- Header / Footer methods (unused in these tests) ----------
        @Override
        public String getFileHeader() {
            return null;
        }

        @Override
        public String getPresentationHeader() {
            return null;
        }

        @Override
        public String getPresentationFooter() {
            return null;
        }

        @Override
        public String getFileFooter() {
            return null;
        }

        @Override
        public String getContentType() {
            return null;
        }
    }

    /**
     * Layout that deliberately returns {@code null} from {@code doLayout}.
     */
    private static class NullReturningLayout implements Layout<String> {
        private boolean started = false;

        @Override
        public String doLayout(String event) {
            return null;
        }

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

        // ContextAware methods – no‑op
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        // Header / Footer methods – return null
        @Override public String getFileHeader() { return null; }
        @Override public String getPresentationHeader() { return null; }
        @Override public String getPresentationFooter() { return null; }
        @Override public String getFileFooter() { return null; }
        @Override public String getContentType() { return null; }
    }

    @Test
    public void testStartWithNullLayoutDoesNotStartAppender() {
        StringListAppender<String> appender = new StringListAppender<>();
        appender.setLayout(null);

        appender.start();

        assertFalse("Appender should not be started when layout is null", appender.isStarted());
        assertTrue("strList must be empty after start", appender.strList.isEmpty());
    }

    @Test
    public void testStartWithUnstartedLayoutDoesNotStartAppender() {
        StringListAppender<String> appender = new StringListAppender<>();
        SimpleLayout layout = new SimpleLayout(); // not started

        appender.setLayout(layout);
        appender.start();

        assertFalse("Appender should not be started when layout is not started", appender.isStarted());
        assertTrue("strList must be empty after start", appender.strList.isEmpty());
    }

    @Test
    public void testStartWithStartedLayoutStartsAppenderAndClearsList() {
        StringListAppender<String> appender = new StringListAppender<>();
        SimpleLayout layout = new SimpleLayout();
        layout.start(); // make layout started

        // Fill the list before start to verify it gets cleared
        appender.strList.add("pre-existing");

        appender.setLayout(layout);
        appender.start();

        assertTrue("Appender should be started when layout is started", appender.isStarted());
        assertTrue("strList must be cleared by start()", appender.strList.isEmpty());
    }

    @Test
    public void testAppendAddsFormattedStringToList() {
        StringListAppender<String> appender = new StringListAppender<>();
        SimpleLayout layout = new SimpleLayout();
        layout.start();

        appender.setLayout(layout);
        appender.start();
        assertTrue(appender.isStarted());

        appender.doAppend("event1");
        appender.doAppend("event2");

        List<String> list = appender.strList;
        assertEquals("Two events should have been appended", 2, list.size());
        assertEquals("event1-formatted", list.get(0));
        assertEquals("event2-formatted", list.get(1));
    }

    @Test
    public void testAppendWithLayoutReturningNullStoresNullInList() {
        StringListAppender<String> appender = new StringListAppender<>();
        NullReturningLayout layout = new NullReturningLayout();
        layout.start();

        appender.setLayout(layout);
        appender.start();
        assertTrue(appender.isStarted());

        appender.doAppend("any-event");

        assertEquals("List should contain exactly one element", 1, appender.strList.size());
        assertNull("The stored element should be null", appender.strList.get(0));
    }

    @Test
    public void testStopResetsStartedFlag() {
        StringListAppender<String> appender = new StringListAppender<>();
        SimpleLayout layout = new SimpleLayout();
        layout.start();

        appender.setLayout(layout);
        appender.start();
        assertTrue(appender.isStarted());

        appender.stop();
        assertFalse("Appender should not be started after stop()", appender.isStarted());
    }

    @Test
    public void testStartClearsListEvenAfterPreviousAppends() {
        StringListAppender<String> appender = new StringListAppender<>();
        SimpleLayout layout = new SimpleLayout();
        layout.start();

        appender.setLayout(layout);
        appender.start();
        appender.doAppend("first");

        assertEquals(1, appender.strList.size());

        // Call start again – it should clear the list
        appender.start();
        assertTrue(appender.strList.isEmpty());
        assertTrue(appender.isStarted());
    }

    @Test
    public void testGetAndSetLayout() {
        StringListAppender<String> appender = new StringListAppender<>();
        SimpleLayout layout = new SimpleLayout();

        appender.setLayout(layout);
        assertSame("getLayout should return the layout that was set", layout, appender.getLayout());
    }
}
