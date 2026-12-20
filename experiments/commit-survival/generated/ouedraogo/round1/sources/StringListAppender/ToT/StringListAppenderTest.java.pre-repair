package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link StringListAppender}.
 *
 * The tests cover:
 * <ul>
 *   <li>start() – normal start, start with null layout, start with a layout that is not started.</li>
 *   <li>stop() – ensures the appender reports stopped after a call.</li>
 *   <li>append() – exercised via {@code doAppend(...)}; verifies that the layout is applied and the result is stored.</li>
 *   <li>getLayout()/setLayout() – simple getter / setter contract.</li>
 *   <li>Edge cases – layout returning {@code null}, repeated starts, and that {@code start()} clears the internal list.</li>
 * </ul>
 */
public class StringListAppenderTest {

    /** A very small concrete {@link Layout} implementation used only for testing. */
    private static class TestLayout implements Layout<String>, LifeCycle, ContextAware {

        private boolean started = false;
        private ContextAwareBaseDelegate contextDelegate = new ContextAwareBaseDelegate();

        @Override
        public String doLayout(String event) {
            // Simple deterministic transformation – upper‑case the incoming string.
            return event == null ? null : event.toUpperCase();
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

        // ----- LifeCycle -------------------------------------------------------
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

        // ----- ContextAware ----------------------------------------------------
        @Override
        public void setContext(ch.qos.logback.core.Context context) {
            contextDelegate.setContext(context);
        }

        @Override
        public ch.qos.logback.core.Context getContext() {
            return contextDelegate.getContext();
        }

        @Override
        public void addStatus(ch.qos.logback.core.status.Status status) {
            contextDelegate.addStatus(status);
        }

        @Override
        public void addInfo(String msg) {
            contextDelegate.addInfo(msg);
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            contextDelegate.addInfo(msg, ex);
        }

        @Override
        public void addWarn(String msg) {
            contextDelegate.addWarn(msg);
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            contextDelegate.addWarn(msg, ex);
        }

        @Override
        public void addError(String msg) {
            contextDelegate.addError(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            contextDelegate.addError(msg, ex);
        }
    }

    /**
     * Helper that delegates ContextAware calls to the real {@link ContextAwareBase}
     * implementation without exposing the protected constructor of the original class.
     */
    private static class ContextAwareBaseDelegate extends ch.qos.logback.core.spi.ContextAwareBase {
        // No additional behaviour – we just need a concrete instance.
    }

    private StringListAppender<String> appender;
    private TestLayout layout;

    @Before
    public void setUp() {
        appender = new StringListAppender<>();
        layout = new TestLayout();
        // The layout must be started before the appender can start.
        layout.start();
        appender.setLayout(layout);
    }

    // -------------------------------------------------------------------------
    // start()
    // -------------------------------------------------------------------------

    @Test
    public void start_WithStartedLayout_ShouldClearListAndMarkStarted() {
        // Populate the internal list before start – this mimics a previous run.
        appender.strList.add("pre‑existing");

        // Preconditions
        assertFalse(appender.isStarted());
        assertEquals(1, appender.strList.size());

        // Act
        appender.start();

        // Assertions
        assertTrue("Appender should be started when layout is ready", appender.isStarted());
        assertTrue("Internal string list must be cleared on start", appender.strList.isEmpty());
    }

    @Test
    public void start_WithNullLayout_ShouldNotStartAndShouldClearList() {
        appender.setLayout(null); // layout is now null
        appender.strList.add("something");

        appender.start();

        assertFalse("Appender must stay stopped if layout is null", appender.isStarted());
        assertTrue("Even when layout is null the list must be cleared", appender.strList.isEmpty());
    }

    @Test
    public void start_WithLayoutNotStarted_ShouldNotStartButShouldClearList() {
        // create a fresh layout that is *not* started
        TestLayout notStartedLayout = new TestLayout(); // defaults to not started
        appender.setLayout(notStartedLayout);
        appender.strList.add("dummy");

        appender.start();

        assertFalse("Appender must stay stopped if layout is not started", appender.isStarted());
        assertTrue("List must still be cleared even though start failed", appender.strList.isEmpty());
    }

    @Test
    public void start_CalledMultipleTimes_ShouldBeIdempotent() {
        appender.start();
        assertTrue(appender.isStarted());

        // add an element after first start
        appender.doAppend("first");
        assertEquals(1, appender.strList.size());

        // second start – should clear the list again but keep the started state
        appender.start();
        assertTrue(appender.isStarted());
        assertTrue(appender.strList.isEmpty());
    }

    // -------------------------------------------------------------------------
    // stop()
    // -------------------------------------------------------------------------

    @Test
    public void stop_ShouldMarkAppenderAsStopped() {
        appender.start();
        assertTrue(appender.isStarted());

        appender.stop();

        assertFalse("After stop() the appender must report not started", appender.isStarted());
    }

    // -------------------------------------------------------------------------
    // append() – exercised via doAppend()
    // -------------------------------------------------------------------------

    @Test
    public void doAppend_WithValidEvent_ShouldStoreFormattedString() {
        appender.start(); // ensure the appender is active
        String event = "hello world";

        appender.doAppend(event);

        assertEquals(1, appender.strList.size());
        assertEquals("HELLO WORLD", appender.strList.get(0));
    }

    @Test
    public void doAppend_WithNullEvent_LayoutReturnsNull_ShouldStoreNull() {
        // Adjust layout to return null for a null event
        Layout<String> nullReturningLayout = new Layout<String>() {
            @Override public String doLayout(String event) { return null; }
            @Override public String getFileHeader() { return null; }
            @Override public String getPresentationHeader() { return null; }
            @Override public String getPresentationFooter() { return null; }
            @Override public String getFileFooter() { return null; }
            @Override public String getContentType() { return null; }
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
            @Override public void setContext(Context context) {}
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

        appender.doAppend(null);

        assertEquals(1, appender.strList.size());
        assertNull("The stored value must be null when layout returns null", appender.strList.get(0));
    }

    // -------------------------------------------------------------------------
    // getLayout() / setLayout()
    // -------------------------------------------------------------------------

    @Test
    public void setLayout_ThenGetLayout_ShouldReturnSameInstance() {
        TestLayout newLayout = new TestLayout();
        appender.setLayout(newLayout);
        assertSame("Getter must return the exact layout instance set via setter", newLayout, appender.getLayout());
    }

    @Test
    public void setLayout_ToNull_ShouldAllowGetterToReturnNull() {
        appender.setLayout(null);
        assertNull("Getter should return null after setting layout to null", appender.getLayout());
    }

    // -------------------------------------------------------------------------
    // Miscellaneous internal behaviour verification
    // -------------------------------------------------------------------------

    @Test
    public void strList_IsPubliclyAccessibleAndModifiable() {
        // Direct manipulation should be reflected inside the appender.
        appender.strList.add("direct");
        assertEquals(1, appender.strList.size());

        // After a normal start the list must be cleared regardless of its public nature.
        appender.start();
        assertTrue(appender.strList.isEmpty());
    }
}
