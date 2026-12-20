package ch.qos.logback.core.joran.action;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ContextPropertyAction}.
 *
 * The class under test only records an error message in {@code begin()}
 * and does nothing in {@code end()}.  To verify the behaviour without
 * depending on the full Logback infrastructure we subclass the action
 * and override the {@code addError(String)} method so that the message
 * can be inspected directly.
 */
public class ContextPropertyActionTest {

    /**
     * A test‑specific subclass that captures the last error message
     * passed to {@code addError}.  The original implementation in
     * {@link ch.qos.logback.core.spi.ContextAwareBase} would try to
     * forward the message to a {@code StatusManager}, which would require
     * a fully‑initialised {@code Context}.  Overriding avoids that
     * dependency while still exercising the code path in {@code begin()}.
     */
    private static class TestableContextPropertyAction extends ContextPropertyAction {
        private String lastErrorMessage = null;

        @Override
        public void addError(String msg) {
            this.lastErrorMessage = msg;
            // Do **not** call super.addError(msg) – the base implementation
            // expects a fully configured Context and would otherwise throw NPE.
        }

        @Override
        public void addError(String msg, Throwable ex) {
            this.lastErrorMessage = msg;
        }

        public String getLastErrorMessage() {
            return lastErrorMessage;
        }
    }

    /**
     * Verify that {@code begin()} records the exact deprecation message
     * and does not throw any {@link ActionException}.
     */
    @Test
    public void testBeginAddsCorrectErrorMessage() throws ActionException {
        TestableContextPropertyAction action = new TestableContextPropertyAction();

        // The method does not use the parameters, so we can safely pass null.
        action.begin(null, "contextProperty", (Attributes) null);

        String expected = "The [contextProperty] element has been removed. Please use [property] element instead";
        assertEquals("The error message recorded by begin() is not as expected",
                expected,
                action.getLastErrorMessage());
    }

    /**
     * Calling {@code begin()} repeatedly must always store the same
     * message (the previous value is simply overwritten).
     */
    @Test
    public void testBeginIsIdempotentInMessageRecording() throws ActionException {
        TestableContextPropertyAction action = new TestableContextPropertyAction();

        // First call
        action.begin(null, "firstCall", null);
        String firstMessage = action.getLastErrorMessage();

        // Second call with different element name – the implementation ignores it.
        action.begin(null, "secondCall", null);
        String secondMessage = action.getLastErrorMessage();

        String expected = "The [contextProperty] element has been removed. Please use [property] element instead";
        assertEquals("First call did not record the expected message", expected, firstMessage);
        assertEquals("Second call did not record the expected message", expected, secondMessage);
    }

    /**
     * The {@code end()} method is a no‑op; invoking it must not modify the
     * previously recorded error message.
     */
    @Test
    public void testEndDoesNotChangeState() throws ActionException {
        TestableContextPropertyAction action = new TestableContextPropertyAction();

        // Record a message via begin()
        action.begin(null, "any", null);
        String beforeEnd = action.getLastErrorMessage();

        // Invoke end()
        action.end(null, "any");

        // The message must stay unchanged
        assertEquals("end() should not alter the stored error message", beforeEnd, action.getLastErrorMessage());
    }

    /**
     * Ensure that {@code begin()} does not require a non‑null
     * {@link SaxEventInterpretationContext}.  Passing a fully constructed
     * (but otherwise unused) context should also succeed.
     */
    @Test
    public void testBeginWithRealContextDoesNotThrow() throws ActionException {
        // Minimal, real objects – the context and interpreter are not used
        // by the method under test, but constructing them demonstrates that
        // the method works with non‑null arguments.
        Context dummyContext = new DummyContext();
        SaxEventInterpreter dummyInterpreter = new DummySaxEventInterpreter();
        SaxEventInterpretationContext ec = new SaxEventInterpretationContext(dummyContext, dummyInterpreter);

        TestableContextPropertyAction action = new TestableContextPropertyAction();

        // Should not throw
        action.begin(ec, "contextProperty", null);

        String expected = "The [contextProperty] element has been removed. Please use [property] element instead";
        assertEquals(expected, action.getLastErrorMessage());
    }

    /**
     * A very small implementation of {@link Context} that satisfies the
     * compiler and provides a stub {@link StatusManager}.  Only the
     * methods required by the constructor of {@link SaxEventInterpretationContext}
     * are implemented.
     */
    private static class DummyContext implements ch.qos.logback.core.Context {
        private final StatusManager statusManager = new DummyStatusManager();

        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public void putProperty(String key, String value) { /* no‑op */ }
        @Override public String getProperty(String key) { return null; }
        @Override public void putObject(String key, Object value) { /* no‑op */ }
        @Override public Object getObject(String key) { return null; }
        @Override public void addStatus(Status status) { /* no‑op */ }
        @Override public void addInfo(String msg) { /* no‑op */ }
        @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addWarn(String msg) { /* no‑op */ }
        @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addError(String msg) { /* no‑op */ }
        @Override public void addError(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addError(String msg, Throwable ex, int level) { /* no‑op */ }
        @Override public void addInfo(String msg, int level) { /* no‑op */ }
        @Override public void addWarn(String msg, int level) { /* no‑op */ }
        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public void reset() { /* no‑op */ }
        @Override public void start() { /* no‑op */ }
        @Override public void stop() { /* no‑op */ }
        @Override public boolean isStarted() { return true; }
        @Override public void register(Object obj) { /* no‑op */ }
        @Override public void deregister(Object obj) { /* no‑op */ }
        @Override public void addListener(Object listener) { /* no‑op */ }
        @Override public void removeListener(Object listener) { /* no‑op */ }
    }

    /**
     * Stub {@link StatusManager}.  The real implementation is not needed for
     * the tests, so all methods are empty.
     */
    private static class DummyStatusManager implements StatusManager {
        @Override public void add(Status status) { }
        @Override public void addInfo(String msg) { }
        @Override public void addInfo(String msg, Throwable ex) { }
        @Override public void addWarn(String msg) { }
        @Override public void addWarn(String msg, Throwable ex) { }
        @Override public void addError(String msg) { }
        @Override public void addError(String msg, Throwable ex) { }
        @Override public void add(Status status, int i) { }
        @Override public int getLevel() { return 0; }
        @Override public void setLevel(int i) { }
        @Override public java.util.List<Status> getCopyOfStatusList() { return java.util.Collections.emptyList(); }
        @Override public void reset() { }
    }

    /**
     * Minimal stub for {@link SaxEventInterpreter}.  The class is abstract in
     * Logback; here we provide a concrete implementation with no behaviour.
     */
    private static class DummySaxEventInterpreter extends SaxEventInterpreter {
        @Override public void interpret(SaxEventInterpretationContext context, String elementName, Attributes attributes) { }
    }
}
