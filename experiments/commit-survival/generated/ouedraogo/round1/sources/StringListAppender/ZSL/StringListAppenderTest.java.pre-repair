package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import static org.junit.Assert.*;

import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link StringListAppender}.
 *
 * The tests cover:
 * <ul>
 *   <li>Lifecycle handling (start/stop) with various layout states.</li>
 *   <li>Correct clearing of the internal {@code strList} on start.</li>
 *   <li>Appending behaviour via {@code doAppend} and the interaction with the layout.</li>
 *   <li>Getter / setter for the {@code Layout}.</li>
 * </ul>
 *
 * A tiny concrete {@link Layout} implementation is provided as a static inner class.
 * It converts a {@link String} event to upper‑case text and tracks its own lifecycle
 * flag so that we can verify the {@code StringListAppender} start‑up logic.
 */
public class StringListAppenderTest {

    /**
     * Very small Layout implementation used only for the tests.
     * It implements the full {@link Layout} contract but only the methods
     * required for the tests carry real behaviour.
     */
    private static class UpperCaseStringLayout extends ContextAwareBase implements Layout<String> {

        private boolean started = false;

        @Override
        public String doLayout(String event) {
            // Simple deterministic transformation – upper‑case the input.
            return event == null ? "null" : event.toUpperCase();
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

        // The following methods are part of the Layout contract but are not
        // needed for the behaviour under test. Returning {@code null} is
        // acceptable for the purposes of this test suite.
        @Override public String getFileHeader() { return null; }
        @Override public String getPresentationHeader() { return null; }
        @Override public String getPresentationFooter() { return null; }
        @Override public String getFileFooter() { return null; }
        @Override public String getContentType() { return null; }

        // ContextAware methods are already supplied by ContextAwareBase.
    }

    /**
     * Helper to create a fresh {@link StringListAppender} with a fresh layout.
     */
    private StringListAppender<String> createAppenderWithLayout(boolean layoutStarted) {
        StringListAppender<String> appender = new StringListAppender<>();
        UpperCaseStringLayout layout = new UpperCaseStringLayout();
        if (layoutStarted) {
            layout.start();
        }
        appender.setLayout(layout);
        return appender;
    }

    @Test
    public void testStartClearsListWhenLayoutIsNull() {
        StringListAppender<String> appender = new StringListAppender<>();
        // Pre‑populate the internal list to ensure it gets cleared.
        appender.strList.add("pre‑existing");
        assertFalse(appender.strList.isEmpty());

        // No layout is set – start should clear the list and *not* start the appender.
        appender.start();

        assertTrue("strList must be empty after start with null layout", appender.strList.isEmpty());
        assertFalse("Appender must not be started when layout is null", appender.isStarted());
    }

    @Test
    public void testStartDoesNotStartWhenLayoutNotStarted() {
        StringListAppender<String> appender = createAppenderWithLayout(false);
        // Populate list to verify clear.
        appender.strList.add("something");
        assertEquals(1, appender.strList.size());

        appender.start();

        assertTrue("strList must be cleared even if layout is not started", appender.strList.isEmpty());
        assertFalse("Appender must not be started when layout has not been started", appender.isStarted());
        // The layout itself should still be not started.
        assertFalse("Layout should remain not started", appender.getLayout().isStarted());
    }

    @Test
    public void testStartWhenLayoutIsStarted() {
        StringListAppender<String> appender = createAppenderWithLayout(true);
        // Insert some dummy data to prove that start clears it.
        appender.strList.add("dummy");
        assertEquals(1, appender.strList.size());

        appender.start();

        assertTrue("strList must be cleared on start", appender.strList.isEmpty());
        assertTrue("Appender must be started when layout is started", appender.isStarted());
        assertTrue("Layout must still be started after appender.start()", appender.getLayout().isStarted());
    }

    @Test
    public void testAppendAddsUpperCasedString() {
        StringListAppender<String> appender = createAppenderWithLayout(true);
        appender.start();
        assertTrue("Pre‑condition: appender must be started", appender.isStarted());

        // Append a few events via the public doAppend method.
        appender.doAppend("hello");
        appender.doAppend("World");
        appender.doAppend("");

        List<String> captured = appender.strList;
        assertEquals("Three events should be captured", 3, captured.size());
        assertEquals("HELLO", captured.get(0));
        assertEquals("WORLD", captured.get(1));
        assertEquals("", captured.get(2));
    }

    @Test
    public void testGetAndSetLayout() {
        StringListAppender<String> appender = new StringListAppender<>();
        assertNull("Initially layout should be null", appender.getLayout());

        UpperCaseStringLayout layout = new UpperCaseStringLayout();
        appender.setLayout(layout);
        assertSame("Getter must return the layout set via setter", layout, appender.getLayout());
    }

    @Test
    public void testStopResetsStartedFlag() {
        StringListAppender<String> appender = createAppenderWithLayout(true);
        appender.start();
        assertTrue("Appender must be started before stop", appender.isStarted());

        appender.stop();

        assertFalse("Appender must not be started after stop", appender.isStarted());
        // The layout remains started – stop only affects the appender itself.
        assertTrue("Layout state should be unchanged by appender.stop()", appender.getLayout().isStarted());
    }

    @Test
    public void testMultipleStartStopCycles() {
        StringListAppender<String> appender = createAppenderWithLayout(true);

        // First cycle
        appender.start();
        assertTrue(appender.isStarted());
        appender.doAppend("first");
        assertEquals(1, appender.strList.size());

        // Stop
        appender.stop();
        assertFalse(appender.isStarted());

        // Second cycle – start again, list must be cleared.
        appender.start();
        assertTrue(appender.isStarted());
        assertTrue("List must be cleared on second start", appender.strList.isEmpty());

        appender.doAppend("second");
        assertEquals(1, appender.strList.size());
        assertEquals("SECOND", appender.strList.get(0));
    }
}
