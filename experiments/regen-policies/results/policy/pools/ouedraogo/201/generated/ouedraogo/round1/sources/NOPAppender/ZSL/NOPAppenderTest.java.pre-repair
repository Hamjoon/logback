package ch.qos.logback.core.helpers;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link NOPAppender}.
 *
 * The tests cover:
 * <ul>
 *   <li>Getter / setter for the appender name.</li>
 *   <li>Life‑cycle handling (start / stop / isStarted).</li>
 *   <li>Behaviour of {@code doAppend} when the appender is started or not.</li>
 *   <li>Filter handling (add, clear, decision).</li>
 *   <li>String representation.</li>
 *   <li>Context‑aware methods inherited from {@code ContextAwareBase} (they must not throw).</li>
 * </ul>
 *
 * No external mocking frameworks are used for Logback classes – only real objects
 * constructed via public constructors or simple test‑specific implementations.
 */
public class NOPAppenderTest {

    /**
     * A concrete subclass that records whether {@code append} was invoked
     * and with which event.  This allows us to verify that {@code doAppend}
     * delegates correctly to {@code append} when the appender is started.
     */
    private static class SpyAppender<E> extends NOPAppender<E> {
        private boolean appendCalled = false;
        private E receivedEvent = null;

        @Override
        protected void append(E eventObject) {
            appendCalled = true;
            receivedEvent = eventObject;
        }

        boolean wasAppendCalled() {
            return appendCalled;
        }

        E getReceivedEvent() {
            return receivedEvent;
        }
    }

    /**
     * Minimal {@link Filter} implementation that always returns a
     * pre‑configured {@link FilterReply}.  Used to test filter chain behaviour.
     */
    private static class FixedReplyFilter<E> extends Filter<E> {
        private final FilterReply reply;

        FixedReplyFilter(FilterReply reply) {
            this.reply = reply;
        }

        @Override
        public FilterReply decide(E event) {
            return reply;
        }
    }

    @Test
    public void testNameGetterAndSetter() {
        NOPAppender<String> appender = new NOPAppender<>();
        assertNull("Default name should be null", appender.getName());

        String name = "myNOPAppender";
        appender.setName(name);
        assertEquals("Name must be returned unchanged", name, appender.getName());
    }

    @Test
    public void testLifecycleMethods() {
        NOPAppender<String> appender = new NOPAppender<>();
        assertFalse("Appender should be stopped initially", appender.isStarted());

        appender.start();
        assertTrue("Appender must be started after start()", appender.isStarted());

        appender.stop();
        assertFalse("Appender must be stopped after stop()", appender.isStarted());
    }

    @Test
    public void testDoAppendWhenStartedInvokesAppend() {
        SpyAppender<String> appender = new SpyAppender<>();
        appender.start();

        String event = "test-event";
        appender.doAppend(event);

        assertTrue("append() should have been called", appender.wasAppendCalled());
        assertEquals("append() must receive the exact event object", event, appender.getReceivedEvent());
    }

    @Test
    public void testDoAppendWhenNotStartedDoesNotInvokeAppend() {
        SpyAppender<String> appender = new SpyAppender<>();
        // deliberately do NOT start the appender
        String event = "event";
        appender.doAppend(event);
        assertFalse("append() must NOT be called when the appender is not started", appender.wasAppendCalled());
    }

    @Test
    public void testFilterAddClearAndDecision() {
        NOPAppender<String> appender = new NOPAppender<>();

        // Initially there are no filters attached
        List<Filter<String>> empty = appender.getCopyOfAttachedFiltersList();
        assertTrue("Filter list should be empty initially", empty.isEmpty());

        // Add a filter that always returns DENY
        FixedReplyFilter<String> denyFilter = new FixedReplyFilter<>(FilterReply.DENY);
        appender.addFilter(denyFilter);

        List<Filter<String>> afterAdd = appender.getCopyOfAttachedFiltersList();
        assertEquals("Exactly one filter must be present after add", 1, afterAdd.size());
        assertSame("The stored filter must be the one we added", denyFilter, afterAdd.get(0));

        // The decision should be the reply of the first filter (DENY)
        FilterReply decision = appender.getFilterChainDecision("any-event");
        assertEquals("Filter chain decision must be DENY", FilterReply.DENY, decision);

        // Clear filters and verify the list is empty again
        appender.clearAllFilters();
        assertTrue("Filters must be cleared", appender.getCopyOfAttachedFiltersList().isEmpty());

        // Without filters the default decision is NEUTRAL (as defined by AppenderBase)
        FilterReply afterClearDecision = appender.getFilterChainDecision("any-event");
        assertEquals("Decision without filters should be NEUTRAL", FilterReply.NEUTRAL, afterClearDecision);
    }

    @Test
    public void testToStringContainsClassName() {
        NOPAppender<String> appender = new NOPAppender<>();
        String repr = appender.toString();
        assertNotNull("toString must never return null", repr);
        assertTrue("toString should contain the simple class name",
                repr.contains("NOPAppender"));
    }

    @Test
    public void testContextAwareOperationsDoNotThrow() {
        NOPAppender<String> appender = new NOPAppender<>();

        // setContext with null is allowed; getContext must return null afterwards
        appender.setContext(null);
        assertNull("Context must be null after setting null", appender.getContext());

        // Create a minimal Status implementation; adding it must not raise an exception
        Status status = new Status() {
            @Override public int getLevel() { return 0; }
            @Override public String getMessage() { return "test status"; }
            @Override public Throwable getThrowable() { return null; }
            @Override public long getDate() { return System.currentTimeMillis(); }
            @Override public void add(Status s) {}
            @Override public List<Status> getCopyOfStatusList() { return null; }
        };
        appender.addStatus(status);
        // No assertion needed – the test passes if no exception is thrown
    }
}
