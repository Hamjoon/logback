package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link StringListAppender}.
 *
 * The tests exercise:
 * <ul>
 *   <li>the {@code start()} method under all relevant conditions (null layout,
 *       layout not started, layout started)</li>
 *   <li>the {@code stop()} method and the {@code isStarted()} lifecycle flag</li>
 *   <li>the protected {@code append(E)} method via the public {@code doAppend(E)}
 *       entry point of {@link AppenderBase}</li>
 *   <li>getter / setter for the {@code Layout}</li>
 *   <li>behaviour of the internal {@code strList} collection (clearing, ordering)</li>
 * </ul>
 *
 * No external mocking frameworks are used; a minimal concrete {@code Layout}
 * implementation is provided inside the test class, satisfying the required
 * interfaces without relying on the rest of the Logback library.
 */
public class StringListAppenderTest {

    /**
     * Simple {@link Layout} implementation that records whether it has been
     * started and concatenates the event's {@code toString()} value with a
     * configurable prefix.
     */
    private static class SimpleLayout<E> implements Layout<E>, LifeCycle, ContextAware {

        private boolean started = false;
        private final String prefix;

        SimpleLayout(String prefix) {
            this.prefix = prefix;
        }

        @Override
        public String doLayout(E event) {
            return prefix + (event == null ? "null" : event.toString());
        }

        // -----------------------------------------------------------------
        // LifeCycle implementation
        // -----------------------------------------------------------------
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

        // -----------------------------------------------------------------
        // ContextAware implementation – not needed for these tests
        // -----------------------------------------------------------------
        @Override public void setContext(ch.qos.logback.core.Context context) {}
        @Override public ch.qos.logback.core.Context getContext() { return null; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        // -----------------------------------------------------------------
        // Unused Layout methods – return null or empty strings as appropriate
        // -----------------------------------------------------------------
        @Override public String getFileHeader() { return null; }
        @Override public String getPresentationHeader() { return null; }
        @Override public String getPresentationFooter() { return null; }
        @Override public String getFileFooter() { return null; }
        @Override public String getContentType() { return null; }
    }

    // -----------------------------------------------------------------
    // Helper to create a fresh appender with a started layout
    // -----------------------------------------------------------------
    private StringListAppender<String> createStartedAppender() {
        StringListAppender<String> appender = new StringListAppender<>();
        SimpleLayout<String> layout = new SimpleLayout<>("msg:");
        layout.start();                     // make layout started
        appender.setLayout(layout);
        appender.start();                   // start the appender itself
        assertTrue("Appender should be started", appender.isStarted());
        return appender;
    }

    // -----------------------------------------------------------------
    // 1. start() – layout is null → appender must NOT become started
    // -----------------------------------------------------------------
    @Test
    public void start_WithNullLayout_DoesNotStartAppender() {
        StringListAppender<String> appender = new StringListAppender<>();
        // pre‑populate the list to ensure clear() is exercised
        appender.strList.add("old");
        appender.start(); // layout is null

        assertFalse("Appender must not be started when layout is null", appender.isStarted());
        assertTrue("strList must be cleared even if appender does not start", appender.strList.isEmpty());
    }

    // -----------------------------------------------------------------
    // 2. start() – layout exists but is NOT started → appender remains stopped
    // -----------------------------------------------------------------
    @Test
    public void start_WithUnstartedLayout_DoesNotStartAppender() {
        StringListAppender<String> appender = new StringListAppender<>();
        SimpleLayout<String> layout = new SimpleLayout<>("msg:");
        // deliberately NOT calling layout.start()
        appender.setLayout(layout);
        appender.start();

        assertFalse("Appender must not start when its layout is not started", appender.isStarted());
        assertTrue("strList must be cleared on start()", appender.strList.isEmpty());
    }

    // -----------------------------------------------------------------
    // 3. start() – layout started → appender starts and list is cleared
    // -----------------------------------------------------------------
    @Test
    public void start_WithStartedLayout_AppenderStartsAndClearsList() {
        StringListAppender<String> appender = new StringListAppender<>();
        SimpleLayout<String> layout = new SimpleLayout<>("msg:");
        layout.start();                     // layout is started
        appender.setLayout(layout);

        // put a dummy element to verify clear()
        appender.strList.add("dummy");
        appender.start();

        assertTrue("Appender should be started when layout is started", appender.isStarted());
        assertTrue("strList must be cleared by start()", appender.strList.isEmpty());
    }

    // -----------------------------------------------------------------
    // 4. append via doAppend – normal operation
    // -----------------------------------------------------------------
    @Test
    public void append_WithStartedAppender_AddsFormattedStringToList() {
        StringListAppender<String> appender = createStartedAppender();

        // Append three distinct events
        appender.doAppend("first");
        appender.doAppend("second");
        appender.doAppend(null); // also test null handling

        List<String> captured = appender.strList;
        assertThat("Three entries must be recorded", captured, hasSize(3));
        assertThat(captured, contains("msg:first", "msg:second", "msg:null"));
    }

    // -----------------------------------------------------------------
    // 5. stop() – after a successful start the appender must stop
    // -----------------------------------------------------------------
    @Test
    public void stop_AfterStart_AppenderIsNoLongerStarted() {
        StringListAppender<String> appender = createStartedAppender();

        // sanity check before stop
        assertTrue(appender.isStarted());

        appender.stop();

        assertFalse("Appender should report not started after stop()", appender.isStarted());
    }

    // -----------------------------------------------------------------
    // 6. start() called twice – list is cleared each time, start flag stays true
    // -----------------------------------------------------------------
    @Test
    public void start_CalledMultipleTimes_ClearsListEachTime() {
        StringListAppender<String> appender = new StringListAppender<>();
        SimpleLayout<String> layout = new SimpleLayout<>("msg:");
        layout.start();
        appender.setLayout(layout);

        // first start
        appender.strList.add("old1");
        appender.start();
        assertTrue(appender.isStarted());
        assertTrue(appender.strList.isEmpty());

        // add some entries, then start again
        appender.doAppend("a");
        appender.doAppend("b");
        assertThat(appender.strList, hasSize(2));

        // second start – should clear the list again
        appender.start();
        assertTrue(appender.isStarted());
        assertTrue(appender.strList.isEmpty());
    }

    // -----------------------------------------------------------------
    // 7. Getter / Setter for layout – ensure they work as expected
    // -----------------------------------------------------------------
    @Test
    public void layoutGetterSetter_WorkAsExpected() {
        StringListAppender<String> appender = new StringListAppender<>();
        SimpleLayout<String> layout = new SimpleLayout<>("x:");
        appender.setLayout(layout);
        assertSame("getLayout should return the layout set via setLayout", layout, appender.getLayout());
    }
}
