package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link StringListAppender}.
 *
 * The suite covers:
 *   • basic functional behaviour of every public method,
 *   • edge‑cases (null layout, layout not started, null events, etc.),
 *   • exception scenarios (NPE when layout is missing),
 *   • state transitions (start / stop / re‑start).
 *
 * No external mocking frameworks are used – a small concrete {@code Layout}
 * implementation is supplied inside the test class.
 */
public class StringListAppenderTest {

    private StringListAppender<String> appender;
    private SimpleLayout layout;

    /** Minimal {@link Layout} implementation used by the tests. */
    private static class SimpleLayout implements Layout<String> {
        private boolean started = false;
        private Context context;
        private final String prefix;

        SimpleLayout() {
            this.prefix = "";
        }

        SimpleLayout(String prefix) {
            this.prefix = prefix;
        }

        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }

        @Override
        public String doLayout(String event) {
            if (event == null) {
                return prefix + "null-event";
            }
            return prefix + "formatted:" + event;
        }

        // The remaining Layout methods are irrelevant for the tests.
        @Override public String getFileHeader() { return null; }
        @Override public String getPresentationHeader() { return null; }
        @Override public String getPresentationFooter() { return null; }
        @Override public String getFileFooter() { return null; }
        @Override public String getContentType() { return null; }

        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return this.context; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    @Before
    public void setUp() {
        appender = new StringListAppender<>();
        layout = new SimpleLayout();
        appender.setLayout(layout);
    }

    /* --------------------------------------------------------------
     *  BASIC FUNCTIONALITY
     * -------------------------------------------------------------- */

    @Test
    public void testStartClearsListAndStartsWhenLayoutReady() {
        // Fill the list first to prove that start() clears it.
        appender.strList.add("pre‑existing");
        layout.start();               // layout is started → appender may start
        appender.start();

        assertTrue("Appender should be started", appender.isStarted());
        assertTrue("strList must be empty after start()", appender.strList.isEmpty());
    }

    @Test
    public void testStartDoesNotStartWhenLayoutIsNull() {
        appender.setLayout(null);
        appender.start();

        assertFalse("Appender must NOT be started when layout is null", appender.isStarted());
    }

    @Test
    public void testStartDoesNotStartWhenLayoutNotStarted() {
        // layout is created but not started
        appender.start();

        assertFalse("Appender must NOT be started when layout is not started", appender.isStarted());
    }

    @Test
    public void testStopStopsAppender() {
        layout.start();
        appender.start();
        assertTrue(appender.isStarted());

        appender.stop();
        assertFalse("Appender must be stopped after stop()", appender.isStarted());
    }

    @Test
    public void testSetAndGetLayout() {
        SimpleLayout another = new SimpleLayout("X-");
        appender.setLayout(another);
        assertSame("getLayout should return the layout that was set", another, appender.getLayout());
    }

    @Test
    public void testAppendAddsResultOfDoLayout() {
        layout.start();
        appender.start();

        appender.doAppend("hello");
        List<String> list = appender.strList;
        assertEquals("Exactly one entry should be added", 1, list.size());
        assertEquals("formatted:hello", list.get(0));
    }

    /* --------------------------------------------------------------
     *  EDGE‑CASE & EXCEPTION TESTS
     * -------------------------------------------------------------- */

    @Test
    public void testAppendWithNullEvent() {
        layout.start();
        appender.start();

        appender.doAppend(null);
        assertEquals(1, appender.strList.size());
        assertEquals("null-event", appender.strList.get(0));
    }

    @Test
    public void testLayoutReturnsNullIsStored() {
        // Layout that deliberately returns null
        Layout<String> nullReturningLayout = new Layout<String>() {
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
            @Override public String doLayout(String event) { return null; }
            @Override public String getFileHeader() { return null; }
            @Override public String getPresentationHeader() { return null; }
            @Override public String getPresentationFooter() { return null; }
            @Override public String getFileFooter() { return null; }
            @Override public String getContentType() { return null; }
            @Override public void setContext(Context ctx) {}
            @Override public Context getContext() { return null; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
        };
        appender.setLayout(nullReturningLayout);
        appender.start();

        appender.doAppend("anything");
        assertEquals(1, appender.strList.size());
        assertNull("The stored value must be null when layout returns null", appender.strList.get(0));
    }

    @Test(expected = NullPointerException.class)
    public void testDoAppendWithoutLayoutThrowsNPE() {
        appender.setLayout(null);
        // start() will not start the appender but we can still call doAppend,
        // which will invoke append() and dereference the null layout.
        appender.doAppend("boom");
    }

    @Test
    public void testMultipleStartsClearListEachTime() {
        layout.start();
        appender.start();
        appender.doAppend("first");
        assertEquals(1, appender.strList.size());

        // second start – list must be cleared
        appender.start();
        assertTrue("strList must be empty after second start()", appender.strList.isEmpty());

        // third start with a new event
        appender.doAppend("second");
        assertEquals(1, appender.strList.size());
        assertEquals("formatted:second", appender.strList.get(0));
    }

    @Test
    public void testChangingLayoutAfterStartUsesNewLayout() {
        layout.start();
        appender.start();

        // first layout
        appender.doAppend("msg");
        assertEquals("formatted:msg", appender.strList.get(0));

        // replace layout with a different prefix
        SimpleLayout other = new SimpleLayout("X-");
        other.start();
        appender.setLayout(other);

        appender.doAppend("msg");
        // list now contains two entries, second one from the new layout
        assertEquals(2, appender.strList.size());
        assertEquals("X-formatted:msg", appender.strList.get(1));
    }
}
