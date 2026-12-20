package ch.qos.logback.core.layout;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class EchoLayoutTest {

    /**
     * Basic sanity check – a regular String should be echoed with a line separator.
     */
    @Test
    public void testDoLayoutWithString() {
        EchoLayout<String> layout = new EchoLayout<>();
        String input = "hello world";
        String expected = input + CoreConstants.LINE_SEPARATOR;
        assertEquals("Echoed string should match", expected, layout.doLayout(input));
    }

    /**
     * Null event – Java string concatenation converts null to the literal "null".
     */
    @Test
    public void testDoLayoutWithNull() {
        EchoLayout<Object> layout = new EchoLayout<>();
        String expected = "null" + CoreConstants.LINE_SEPARATOR;
        assertEquals("Null event should be rendered as the literal \"null\"", expected, layout.doLayout(null));
    }

    /**
     * Verify that non‑String objects are converted using their {@code toString()} method.
     */
    @Test
    public void testDoLayoutWithNonStringObject() {
        EchoLayout<Integer> layout = new EchoLayout<>();
        Integer input = 12345;
        String expected = input.toString() + CoreConstants.LINE_SEPARATOR;
        assertEquals("Integer should be rendered via toString()", expected, layout.doLayout(input));
    }

    /**
     * Custom object whose {@code toString()} returns an empty string.
     */
    @Test
    public void testDoLayoutWithEmptyStringFromToString() {
        EchoLayout<EmptyToString> layout = new EchoLayout<>();
        EmptyToString obj = new EmptyToString();
        String expected = "" + CoreConstants.LINE_SEPARATOR; // just the line separator
        assertEquals("Object with empty toString() should produce only the line separator", expected, layout.doLayout(obj));
    }

    /**
     * Custom object whose {@code toString()} contains a line separator itself.
     * The layout must *append* another separator, not replace the existing one.
     */
    @Test
    public void testDoLayoutWithEmbeddedLineSeparator() {
        EchoLayout<WithSeparator> layout = new EchoLayout<>();
        WithSeparator obj = new WithSeparator();
        String expected = obj.toString() + CoreConstants.LINE_SEPARATOR;
        assertEquals("Existing separator should be preserved and a new one added", expected, layout.doLayout(obj));
    }

    /**
     * Verify that the layout can be started and stopped via the {@link LayoutBase}
     * lifecycle methods and that {@code isStarted()} reflects the state.
     */
    @Test
    public void testLifecycleMethods() {
        EchoLayout<String> layout = new EchoLayout<>();
        assertFalse("Initially not started", layout.isStarted());

        layout.start();
        assertTrue("After start() it should be started", layout.isStarted());

        layout.stop();
        assertFalse("After stop() it should no longer be started", layout.isStarted());
    }

    /**
     * Ensure that calling {@code doLayout} after {@code stop()} still works
     * (the layout does not depend on the started flag for its core logic).
     */
    @Test
    public void testDoLayoutAfterStop() {
        EchoLayout<String> layout = new EchoLayout<>();
        layout.start();
        layout.stop(); // stop before using it
        String input = "after stop";
        String expected = input + CoreConstants.LINE_SEPARATOR;
        assertEquals("doLayout should still function after stop()", expected, layout.doLayout(input));
    }

    /**
     * Verify that the layout correctly propagates the context when one is set.
     * This indirectly tests the inherited {@code setContext}/{@code getContext}
     * methods from {@link ContextAwareBase}.
     */
    @Test
    public void testContextPropagation() {
        EchoLayout<String> layout = new EchoLayout<>();
        MockContext mockContext = new MockContext();
        layout.setContext(mockContext);
        assertSame("Context should be the one that was set", mockContext, layout.getContext());
    }

    // ----------------------------------------------------------------------
    // Helper classes used in the tests
    // ----------------------------------------------------------------------

    /**
     * Simple POJO whose {@code toString()} returns an empty string.
     */
    private static class EmptyToString {
        @Override
        public String toString() {
            return "";
        }
    }

    /**
     * POJO whose {@code toString()} deliberately contains a line separator.
     */
    private static class WithSeparator {
        @Override
        public String toString() {
            return "line1" + CoreConstants.LINE_SEPARATOR + "line2";
        }
    }

    /**
     * Minimal stub implementation of {@link Context} used only to verify that
     * {@code setContext}/{@code getContext} work as expected.
     */
    private static class MockContext implements Context {
        // All methods are irrelevant for this test; they can remain empty.
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return false; }
        @Override public String getName() { return "mock"; }
        @Override public void setName(String name) {}
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public StatusManager getStatusManager() { return null; }
        // The remaining Context methods are omitted for brevity as they are
        // not required for the assertions performed in this test suite.
    }
}
