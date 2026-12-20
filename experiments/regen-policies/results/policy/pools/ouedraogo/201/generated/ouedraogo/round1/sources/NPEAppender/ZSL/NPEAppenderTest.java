package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.LogbackException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit‑4 test suite for {@link NPEAppender}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Lifecycle handling (start / stop / isStarted).</li>
 *   <li>Name handling (setName / getName).</li>
 *   <li>Filter attachment API (addFilter, getCopyOfAttachedFiltersList, clearAllFilters).</li>
 *   <li>Behaviour of {@code doAppend} – it must not let the {@link NullPointerException}
 *       thrown from {@code append} escape the call.</li>
 *   <li>Behaviour when the appender is not started – {@code doAppend} should simply return.</li>
 * </ul>
 *
 * <p>Only the public API that is listed in the problem statement is used.
 * No external mocking frameworks are employed; a minimal {@link DummyContext}
 * implementation is provided solely to satisfy the {@code setContext} contract
 * (the tests do not depend on any context‑related behaviour).</p>
 */
public class NPEAppenderTest {

    /**
     * Minimal {@link Context} implementation required only so that
     * {@link AppenderBase#setContext(Context)} can be called without
     * triggering a {@link NullPointerException}. The implementation does
     * nothing – the tests never query the context.
     */
    private static class DummyContext implements Context {
        // LifeCycle methods
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return false; }

        // PropertyContainer methods (no‑op implementations)
        @Override public void putObject(String key, Object value) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void putProperty(String key, String val) {}
        @Override public String getProperty(String key) { return null; }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return java.util.Collections.emptyMap(); }

        // ContextListener handling (no‑op)
        @Override public void addListener(ch.qos.logback.core.spi.ContextListener listener) {}
        @Override public void removeListener(ch.qos.logback.core.spi.ContextListener listener) {}

        // Reset method
        @Override public void reset() {}
    }

    /**
     * Simple {@link Filter} implementation that always returns the supplied
     * {@link FilterReply}. Used to verify that the filter‑attachment API works
     * correctly.
     */
    private static class SimpleFilter<E> extends Filter<E> {
        private final FilterReply reply;

        SimpleFilter(FilterReply reply) {
            this.reply = reply;
        }

        @Override
        public FilterReply decide(E event) {
            return reply;
        }
    }

    /** Helper to create a fresh, started NPEAppender instance. */
    private NPEAppender<String> createStartedAppender() {
        NPEAppender<String> appender = new NPEAppender<>();
        appender.setContext(new DummyContext());
        appender.setName("testAppender");
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());
        return appender;
    }

    @Test
    public void testLifecycleStartStop() {
        NPEAppender<String> appender = new NPEAppender<>();
        assertFalse("Initially not started", appender.isStarted());

        appender.start();
        assertTrue("After start() should be started", appender.isStarted());

        appender.stop();
        assertFalse("After stop() should not be started", appender.isStarted());
    }

    @Test
    public void testNameGetterSetter() {
        NPEAppender<String> appender = new NPEAppender<>();
        assertNull("Default name should be null", appender.getName());

        appender.setName("myAppender");
        assertEquals("Getter should return the name set via setter", "myAppender", appender.getName());
    }

    @Test
    public void testFilterAttachmentApi() {
        NPEAppender<String> appender = new NPEAppender<>();

        // Initially there should be no filters attached.
        assertThat("Filter list should be empty initially",
                appender.getCopyOfAttachedFiltersList(), Matchers.empty());

        // Attach two filters with different decisions.
        SimpleFilter<String> filter1 = new SimpleFilter<>(FilterReply.NEUTRAL);
        SimpleFilter<String> filter2 = new SimpleFilter<>(FilterReply.DENY);
        appender.addFilter(filter1);
        appender.addFilter(filter2);

        assertThat("Two filters should be attached",
                appender.getCopyOfAttachedFiltersList(), Matchers.hasSize(2));
        assertThat("First filter should be the one added first",
                appender.getCopyOfAttachedFiltersList().get(0), Matchers.sameInstance(filter1));
        assertThat("Second filter should be the one added second",
                appender.getCopyOfAttachedFiltersList().get(1), Matchers.sameInstance(filter2));

        // Clear all filters and verify the list is empty again.
        appender.clearAllFilters();
        assertThat("Filter list should be empty after clearAllFilters()", 
                appender.getCopyOfAttachedFiltersList(), Matchers.empty());
    }

    @Test
    public void testDoAppendWhenStartedDoesNotPropagateNPE() {
        NPEAppender<String> appender = createStartedAppender();

        // The overridden append() always throws NullPointerException.
        // doAppend() must catch it internally; the test succeeds if no exception leaks.
        try {
            appender.doAppend("someEvent");
        } catch (Exception e) {
            fail("doAppend should not let NullPointerException escape; caught: " + e);
        }
    }

    @Test
    public void testDoAppendWhenNotStartedDoesNothing() {
        NPEAppender<String> appender = new NPEAppender<>();
        // Do NOT start the appender.
        assertFalse("Appender must be not started", appender.isStarted());

        // Calling doAppend on a non‑started appender must not invoke append()
        // (and therefore must not throw NullPointerException).
        try {
            appender.doAppend("eventWhileStopped");
        } catch (Exception e) {
            fail("doAppend on a non‑started appender should not throw; caught: " + e);
        }
    }

    @Test
    public void testToStringContainsClassNameAndAppenderName() {
        NPEAppender<String> appender = new NPEAppender<>();
        appender.setName("myAppender");
        String description = appender.toString();

        assertThat("toString should contain the class simple name",
                description, Matchers.containsString(NPEAppender.class.getSimpleName()));
        assertThat("toString should contain the appender name when set",
                description, Matchers.containsString("myAppender"));
    }

    @Test
    public void testFilterChainDecisionDefault() {
        NPEAppender<String> appender = new NPEAppender<>();
        // With no filters attached the default decision is NEUTRAL.
        FilterReply reply = appender.getFilterChainDecision("anyEvent");
        assertEquals("Default filter chain decision should be NEUTRAL",
                FilterReply.NEUTRAL, reply);
    }
}
