package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.testUtil.StringListAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Unit tests for {@link StringListAppender}.
 *
 * The tests cover:
 * <ul>
 *   <li>behaviour of {@code start()} with null, not‑started and started layouts</li>
 *   <li>that {@code stop()} changes the lifecycle state</li>
 *   <li>that {@code doAppend()} (inherited from {@link ch.qos.logback.core.AppenderBase})
 *       correctly delegates to {@code append()} and stores the formatted string</li>
 *   <li>the getter / setter for the {@code Layout}</li>
 *   <li>that {@code start()} clears any previously collected strings</li>
 * </ul>
 *
 * A minimal concrete {@link Layout} implementation is provided as a private static class
 * because the library only supplies the {@code Layout} interface. This implementation
 * is deliberately simple – it records whether it has been started and formats an event
 * by prefixing it with a constant string.
 */
public class StringListAppenderTest {

    /**
     * Very small {@link Layout} implementation used only for testing.
     * It implements the {@code Layout} contract and the {@code LifeCycle}
     * methods required by {@link StringListAppender}.
     */
    private static class SimpleLayout implements Layout<Object> {
        private boolean started = false;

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
        public String doLayout(Object event) {
            // Simple deterministic formatting – the test can rely on this exact output.
            return "formatted:" + String.valueOf(event);
        }

        // The remaining Layout methods are not used by the tests; returning null is acceptable.
        @Override public String getFileHeader() { return null; }
        @Override public String getPresentationHeader() { return null; }
        @Override public String getPresentationFooter() { return null; }
        @Override public String getFileFooter() { return null; }
        @Override public String getContentType() { return null; }

        // ContextAware methods – not needed for these tests.
        @Override public void setContext(ch.qos.logback.core.Context context) {}
        @Override public ch.qos.logback.core.Context getContext() { return null; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /*** 1. start() behaviour when layout is null ***/
    @Test
    public void testStartWithNullLayout() {
        StringListAppender<Object> appender = new StringListAppender<>();
        // Explicitly ensure layout is null (default is null)
        appender.setLayout(null);

        // Populate the list to verify that start() clears it even when it aborts.
        appender.strList.add("preexisting");

        appender.start();

        assertFalse("Appender should not be started when layout is null", appender.isStarted());
        assertTrue("String list must be cleared even if start aborts", appender.strList.isEmpty());
    }

    /*** 2. start() when layout is present but not started ***/
    @Test
    public void testStartWithUnstartedLayout() {
        StringListAppender<Object> appender = new StringListAppender<>();
        SimpleLayout layout = new SimpleLayout(); // not started
        appender.setLayout(layout);

        appender.start();

        assertFalse("Appender should not be started when layout is not started", appender.isStarted());
        assertTrue("String list must be cleared on start", appender.strList.isEmpty());
        assertFalse("Layout must still be not started", layout.isStarted());
    }

    /*** 3. start() when layout is started ***/
    @Test
    public void testStartWithStartedLayout() {
        StringListAppender<Object> appender = new StringListAppender<>();
        SimpleLayout layout = new SimpleLayout();
        layout.start();                     // make the layout started
        appender.setLayout(layout);

        // Add a dummy entry to verify that start() clears it.
        appender.strList.add("old");

        appender.start();

        assertTrue("Appender should be started when layout is started", appender.isStarted());
        assertTrue("String list must be cleared on successful start", appender.strList.isEmpty());
        assertTrue("Layout must remain started", layout.isStarted());
    }

    /*** 4. Getter / setter for layout ***/
    @Test
    public void testGetSetLayout() {
        StringListAppender<Object> appender = new StringListAppender<>();
        SimpleLayout layout = new SimpleLayout();
        appender.setLayout(layout);
        assertSame("getLayout() must return the layout that was set", layout, appender.getLayout());
    }

    /*** 5. doAppend() stores formatted strings ***/
    @Test
    public void testAppendAddsFormattedString() {
        StringListAppender<Object> appender = new StringListAppender<>();
        SimpleLayout layout = new SimpleLayout();
        layout.start();
        appender.setLayout(layout);
        appender.start();   // now the appender is started

        Object event = "myEvent";
        appender.doAppend(event);   // triggers protected append()

        List<String> list = appender.strList;
        assertEquals("Exactly one entry should be stored", 1, list.size());
        assertEquals("formatted:myEvent", list.get(0));
    }

    /*** 6. Multiple appends preserve order ***/
    @Test
    public void testMultipleAppendsPreserveOrder() {
        StringListAppender<Object> appender = new StringListAppender<>();
        SimpleLayout layout = new SimpleLayout();
        layout.start();
        appender.setLayout(layout);
        appender.start();

        appender.doAppend("first");
        appender.doAppend("second");
        appender.doAppend("third");

        List<String> list = appender.strList;
        assertEquals(3, list.size());
        assertEquals("formatted:first", list.get(0));
        assertEquals("formatted:second", list.get(1));
        assertEquals("formatted:third", list.get(2));
    }

    /*** 7. stop() puts the appender into the stopped state ***/
    @Test
    public void testStopTransitionsState() {
        StringListAppender<Object> appender = new StringListAppender<>();
        SimpleLayout layout = new SimpleLayout();
        layout.start();
        appender.setLayout(layout);
        appender.start();

        assertTrue("Pre‑condition: appender must be started", appender.isStarted());

        appender.stop();

        assertFalse("Appender must be stopped after stop()", appender.isStarted());
    }

    /*** 8. start() clears previously collected strings ***/
    @Test
    public void testStartClearsPreviousStrings() {
        StringListAppender<Object> appender = new StringListAppender<>();
        SimpleLayout layout = new SimpleLayout();
        layout.start();
        appender.setLayout(layout);
        appender.start();

        // Append a couple of events
        appender.doAppend("a");
        appender.doAppend("b");
        assertEquals(2, appender.strList.size());

        // Call start() again – it should clear the list
        appender.start();
        assertTrue("String list must be empty after a subsequent start()", appender.strList.isEmpty());
    }
}
