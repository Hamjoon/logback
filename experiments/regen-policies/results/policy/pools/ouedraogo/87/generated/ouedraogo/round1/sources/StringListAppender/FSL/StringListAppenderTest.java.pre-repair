package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class StringListAppenderTest {

    /**
     * Simple Layout implementation used only for testing.
     * It records whether {@link #start()} has been called and
     * returns a deterministic string for {@link #doLayout(Object)}.
     */
    private static class TestLayout<E> implements Layout<E>, ContextAware, LifeCycle {
        private boolean started = false;
        private final String prefix;

        TestLayout(String prefix) {
            this.prefix = prefix;
        }

        @Override
        public String doLayout(E event) {
            return prefix + String.valueOf(event);
        }

        // --- LifeCycle -------------------------------------------------------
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

        // --- ContextAware ----------------------------------------------------
        @Override
        public void setContext(ch.qos.logback.core.Context context) {
            // no‑op for test
        }

        @Override
        public ch.qos.logback.core.Context getContext() {
            return null;
        }

        @Override
        public void addStatus(ch.qos.logback.core.status.Status status) {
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

        // --- Layout specific --------------------------------------------------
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
     * Helper to create a fresh appender with a fresh list.
     */
    private <E> StringListAppender<E> newAppender() {
        return new StringListAppender<>();
    }

    @Test
    public void testStartClearsListWhenLayoutIsNull() {
        StringListAppender<String> appender = newAppender();
        // pre‑populate the list
        appender.strList.add("pre‑existing");
        assertFalse(appender.strList.isEmpty());

        // layout is null by default
        appender.start();

        // list must be cleared and appender must not be started
        assertTrue("list should be empty after start with null layout", appender.strList.isEmpty());
        assertFalse("appender should not be started when layout is null", appender.isStarted());
    }

    @Test
    public void testStartDoesNotStartWhenLayoutNotStarted() {
        StringListAppender<String> appender = newAppender();
        TestLayout<String> layout = new TestLayout<>("L:");
        // deliberately do NOT call layout.start()
        appender.setLayout(layout);
        appender.start();

        assertFalse("appender should not start when layout is not started", appender.isStarted());
    }

    @Test
    public void testStartStartsWhenLayoutIsStarted() {
        StringListAppender<String> appender = newAppender();
        TestLayout<String> layout = new TestLayout<>("L:");
        layout.start(); // mark layout as started
        appender.setLayout(layout);
        appender.start();

        assertTrue("appender should be started when layout is started", appender.isStarted());
    }

    @Test
    public void testAppendAddsResultOfLayoutToList() {
        StringListAppender<String> appender = newAppender();
        TestLayout<String> layout = new TestLayout<>("L:");
        layout.start();
        appender.setLayout(layout);
        appender.start();

        // invoke protected append directly (same package)
        appender.append("event1");
        List<String> list = appender.strList;
        assertEquals(1, list.size());
        assertEquals("L:event1", list.get(0));
    }

    @Test
    public void testDoAppendUsesAppendWhenStarted() {
        StringListAppender<String> appender = newAppender();
        TestLayout<String> layout = new TestLayout<>("D:");
        layout.start();
        appender.setLayout(layout);
        appender.start();

        // doAppend is the public entry point
        appender.doAppend("event2");

        List<String> list = appender.strList;
        assertEquals(1, list.size());
        assertEquals("D:event2", list.get(0));
    }

    @Test
    public void testStopResetsStartedFlag() {
        StringListAppender<String> appender = newAppender();
        TestLayout<String> layout = new TestLayout<>("X:");
        layout.start();
        appender.setLayout(layout);
        appender.start();

        assertTrue(appender.isStarted());
        appender.stop();
        assertFalse(appender.isStarted());
    }

    @Test
    public void testGetAndSetLayout() {
        StringListAppender<Integer> appender = newAppender();
        TestLayout<Integer> layout = new TestLayout<>("N:");
        appender.setLayout(layout);
        assertSame("getLayout should return the layout that was set", layout, appender.getLayout());
    }

    @Test
    public void testMultipleAppendsAccumulateInList() {
        StringListAppender<String> appender = newAppender();
        TestLayout<String> layout = new TestLayout<>("M:");
        layout.start();
        appender.setLayout(layout);
        appender.start();

        appender.doAppend("a");
        appender.doAppend("b");
        appender.doAppend("c");

        List<String> list = appender.strList;
        assertEquals(3, list.size());
        assertEquals("M:a", list.get(0));
        assertEquals("M:b", list.get(1));
        assertEquals("M:c", list.get(2));
    }

    @Test
    public void testStartDoesNotThrowWhenLayoutIsNullAndStopIsCalled() {
        StringListAppender<String> appender = newAppender();
        // layout is null
        appender.start(); // should simply clear the list
        // calling stop must not depend on layout
        appender.stop();
        assertFalse(appender.isStarted());
    }
}
