package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link StringListAppender}.
 *
 * The suite covers:
 * <ul>
 *   <li>All public methods (start, stop, getLayout, setLayout) and the
 *       protected {@code append} method via {@link AppenderBase#doAppend(Object)}.</li>
 *   <li>Typical usage scenarios (normal start/stop, successful appending).</li>
 *   <li>Edge‑cases and error handling (null layout, layout not started,
 *       null event objects).</li>
 * </ul>
 *
 * A minimal concrete {@link Layout} implementation is provided inside the test
 * class ( {@code SimpleLayout}) because the library only supplies the
 * {@code Layout} interface.  The implementation obeys the {@link LifeCycle}
 * contract and returns a deterministic string for any event.
 */
public class StringListAppenderTest {

    private StringListAppender<Object> appender;
    private SimpleLayout simpleLayout;

    @Before
    public void setUp() {
        appender = new StringListAppender<>();
        simpleLayout = new SimpleLayout();
    }

    /**
     * Simple concrete Layout used only for testing.  It implements all
     * {@link Layout} methods with minimal behaviour required by the tests.
     */
    private static class SimpleLayout implements Layout<Object>, LifeCycle {

        private boolean started = false;

        @Override
        public String doLayout(Object event) {
            return event == null ? "null-event" : event.toString();
        }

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

        // LifeCycle implementation
        @Override
        public void start() { started = true; }

        @Override
        public void stop() { started = false; }

        @Override
        public boolean isStarted() { return started; }

        // ContextAware methods (no‑op for tests)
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

    /* --------------------------------------------------------------
     *  BASIC FUNCTIONALITY TESTS
     * -------------------------------------------------------------- */

    @Test
    public void testStart_WithNullLayout_ShouldNotStartAppender() {
        // layout is null by default
        appender.start();

        assertFalse("Appender must not be started when layout is null", appender.isStarted());
        assertTrue("String list must be cleared on start()", appender.strList.isEmpty());
    }

    @Test
    public void testStart_WithStartedLayout_ShouldStartAppender() {
        // Prepare a started layout
        simpleLayout.start();
        assertTrue("Layout must be started before assigning", simpleLayout.isStarted());

        appender.setLayout(simpleLayout);
        appender.start();

        assertTrue("Appender should be started when layout is non‑null and started", appender.isStarted());
        assertTrue("String list must be cleared on start()", appender.strList.isEmpty());
    }

    @Test
    public void testStop_ShouldMarkAppenderAsStopped() {
        simpleLayout.start();
        appender.setLayout(simpleLayout);
        appender.start();

        assertTrue(appender.isStarted());

        appender.stop();
        assertFalse("Appender must be stopped after calling stop()", appender.isStarted());
    }

    @Test
    public void testGetSetLayout() {
        appender.setLayout(simpleLayout);
        assertSame("getLayout should return the layout that was set", simpleLayout, appender.getLayout());
    }

    @Test
    public void testAppend_AddsFormattedStringToList() {
        simpleLayout.start();
        appender.setLayout(simpleLayout);
        appender.start();

        String event = "my-event";
        appender.doAppend(event); // triggers protected append(E)

        List<String> list = appender.strList;
        assertEquals("One entry should be added", 1, list.size());
        assertEquals("Entry must be the layout's output", event, list.get(0));
    }

    /* --------------------------------------------------------------
     *  EDGE CASES & EXCEPTION HANDLING
     * -------------------------------------------------------------- */

    @Test
    public void testStart_WithLayoutNotStarted_ShouldNotStartAppender() {
        // Layout exists but is NOT started
        // (do NOT call simpleLayout.start())
        assertFalse("Layout must be not started", simpleLayout.isStarted());

        appender.setLayout(simpleLayout);
        appender.start();

        assertFalse("Appender must remain stopped when layout is not started", appender.isStarted());
    }

    @Test
    public void testAppend_WithNullEvent_ShouldRecordNullPlaceholder() {
        simpleLayout.start();
        appender.setLayout(simpleLayout);
        appender.start();

        appender.doAppend(null);

        assertEquals("List size after null event", 1, appender.strList.size());
        assertEquals("Layout should render a placeholder for null", "null-event", appender.strList.get(0));
    }

    @Test(expected = NullPointerException.class)
    public void testAppend_WithNullLayout_ShouldThrowNPE() {
        // Ensure layout is null
        appender.setLayout(null);
        // start does not matter – we directly invoke doAppend to hit the protected append()
        appender.doAppend("anything");
    }

    @Test
    public void testMultipleAppends_AccumulatesInOrder() {
        simpleLayout.start();
        appender.setLayout(simpleLayout);
        appender.start();

        appender.doAppend("first");
        appender.doAppend("second");
        appender.doAppend("third");

        List<String> list = appender.strList;
        assertEquals("Three entries expected", 3, list.size());
        assertArrayEquals("Entries must preserve order",
                new String[] {"first", "second", "third"},
                list.toArray(new String[0]));
    }

    @Test
    public void testStart_ClearsPreviousContent() {
        simpleLayout.start();
        appender.setLayout(simpleLayout);
        appender.start();

        appender.doAppend("old");
        assertEquals(1, appender.strList.size());

        // Call start again – should clear the list
        appender.start();
        assertTrue("List must be empty after second start()", appender.strList.isEmpty());
    }
}
