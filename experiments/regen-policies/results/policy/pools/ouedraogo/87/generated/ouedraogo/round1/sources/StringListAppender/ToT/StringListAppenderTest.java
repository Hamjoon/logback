package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class StringListAppenderTest {

    /**
     * Minimal concrete Layout implementation used only for testing.
     * It records a started flag and simply returns {@code event.toString()}
     * from {@code doLayout}.
     */
    private static class SimpleLayout<E> extends ContextAwareBase implements Layout<E>, LifeCycle {

        private boolean started = false;

        @Override
        public String doLayout(E event) {
            return event == null ? "null" : event.toString();
        }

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

        // ----- LifeCycle ----------------------------------------------------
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
    }

    /**
     * Helper to create a fresh appender with a started layout.
     */
    private StringListAppender<String> createStartedAppender() {
        StringListAppender<String> appender = new StringListAppender<>();
        SimpleLayout<String> layout = new SimpleLayout<>();
        layout.start();                     // make layout started
        appender.setLayout(layout);
        return appender;
    }

    // -----------------------------------------------------------------------
    // start() tests
    // -----------------------------------------------------------------------

    @Test
    public void start_clearsListAndStartsWhenLayoutIsStarted() {
        StringListAppender<String> appender = createStartedAppender();

        // populate the list before start
        appender.strList.add("oldValue");

        // now start the appender
        appender.start();

        // list must be cleared
        assertTrue("strList should be empty after start()", appender.strList.isEmpty());

        // appender must be marked as started (delegates to AppenderBase)
        assertTrue("Appender should be started", appender.isStarted());
    }

    @Test
    public void start_doesNotStartWhenLayoutIsNull() {
        StringListAppender<String> appender = new StringListAppender<>();

        // Ensure layout is null
        assertNull(appender.getLayout());

        // start must return early – appender stays not started
        appender.start();

        assertFalse("Appender must not be started when layout is null", appender.isStarted());
    }

    @Test
    public void start_doesNotStartWhenLayoutNotStarted() {
        StringListAppender<String> appender = new StringListAppender<>();
        SimpleLayout<String> layout = new SimpleLayout<>(); // not started
        appender.setLayout(layout);

        appender.start();

        assertFalse("Appender must not be started when layout is not started", appender.isStarted());
    }

    // -----------------------------------------------------------------------
    // stop() tests
    // -----------------------------------------------------------------------

    @Test
    public void stop_deactivatesAppender() {
        StringListAppender<String> appender = createStartedAppender();
        appender.start();
        assertTrue(appender.isStarted());

        appender.stop();

        assertFalse("Appender should be stopped after stop()", appender.isStarted());
    }

    // -----------------------------------------------------------------------
    // append / doAppend tests
    // -----------------------------------------------------------------------

    @Test
    public void doAppend_addsFormattedStringToList() {
        StringListAppender<String> appender = createStartedAppender();
        appender.start();

        String event = "testEvent";
        appender.doAppend(event); // triggers protected append()

        List<String> list = appender.strList;
        assertEquals("Exactly one entry should be added", 1, list.size());
        assertEquals("The stored string must be the result of layout.doLayout",
                event, list.get(0));
    }

    @Test
    public void doAppend_ignoresNullEventWhenAppenderStarted() {
        StringListAppender<String> appender = createStartedAppender();
        appender.start();

        // The layout we use returns the literal "null" for a null event
        appender.doAppend(null);

        assertEquals(1, appender.strList.size());
        assertEquals("null", appender.strList.get(0));
    }

    @Test
    public void doAppend_doesNothingWhenAppenderNotStarted() {
        StringListAppender<String> appender = createStartedAppender();
        // deliberately NOT calling appender.start()

        appender.doAppend("won't be recorded");

        // Because the underlying AppenderBase.doAppend checks isStarted(),
        // the list must remain empty.
        assertTrue("List must stay empty when appender is not started", appender.strList.isEmpty());
    }

    // -----------------------------------------------------------------------
    // getLayout / setLayout tests
    // -----------------------------------------------------------------------

    @Test
    public void setLayout_and_getLayout_workCorrectly() {
        StringListAppender<String> appender = new StringListAppender<>();
        SimpleLayout<String> layout = new SimpleLayout<>();

        appender.setLayout(layout);
        assertSame("Returned layout must be the one that was set", layout, appender.getLayout());
    }

    @Test
    public void setLayout_canReplaceExistingLayout() {
        StringListAppender<String> appender = new StringListAppender<>();

        SimpleLayout<String> first = new SimpleLayout<>();
        SimpleLayout<String> second = new SimpleLayout<>();

        appender.setLayout(first);
        assertSame(first, appender.getLayout());

        appender.setLayout(second);
        assertSame(second, appender.getLayout());
    }
}
