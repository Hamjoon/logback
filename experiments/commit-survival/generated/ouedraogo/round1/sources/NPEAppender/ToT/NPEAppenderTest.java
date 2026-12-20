package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class NPEAppenderTest {

    /**
     * Verify that the name can be set and retrieved correctly.
     */
    @Test
    public void testSetAndGetName() {
        NPEAppender<String> appender = new NPEAppender<>();
        assertNull("Initial name should be null", appender.getName());

        appender.setName("myAppender");
        assertEquals("myAppender", appender.getName());
    }

    /**
     * Verify start/stop lifecycle behaviour.
     */
    @Test
    public void testStartStopLifecycle() {
        NPEAppender<String> appender = new NPEAppender<>();

        assertFalse("Appender should not be started initially", appender.isStarted());

        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        appender.stop();
        assertFalse("Appender should not be started after stop()", appender.isStarted());
    }

    /**
     * The {@code doAppend} method should delegate to {@code append} only when the
     * appender is started. Since {@code NPEAppender.append} always throws a
     * {@link NullPointerException}, we expect that exception only when the
     * appender is started.
     */
    @Test(expected = NullPointerException.class)
    public void testDoAppendThrowsWhenStarted() {
        NPEAppender<String> appender = new NPEAppender<>();
        appender.start();               // make it started
        appender.doAppend("event");     // should throw NPE
    }

    /**
     * When the appender is *not* started, {@code doAppend} must simply return
     * without invoking {@code append}. Therefore no exception is expected.
     */
    @Test
    public void testDoAppendWhenNotStartedDoesNotThrow() {
        NPEAppender<String> appender = new NPEAppender<>();
        // not started – should be a no‑op
        appender.doAppend("event");
        // nothing to assert; the test passes if no exception is thrown
    }

    /**
     * {@code toString()} of {@link AppenderBase} includes the appender name.
     */
    @Test
    public void testToStringContainsName() {
        NPEAppender<String> appender = new NPEAppender<>();
        appender.setName("testAppender");
        String s = appender.toString();
        assertTrue("toString should contain the appender name", s.contains("testAppender"));
    }

    /**
     * Verify default filter chain decision when no filters are attached.
     * According to {@link AppenderBase#getFilterChainDecision}, the default
     * is {@link FilterReply#NEUTRAL}.
     */
    @Test
    public void testDefaultFilterChainDecision() {
        NPEAppender<String> appender = new NPEAppender<>();
        FilterReply decision = appender.getFilterChainDecision("anyEvent");
        assertEquals("Default filter decision should be NEUTRAL", FilterReply.NEUTRAL, decision);
    }

    /**
     * Add a concrete filter, verify it is stored, and then clear it.
     */
    @Test
    public void testAddAndClearFilters() {
        NPEAppender<String> appender = new NPEAppender<>();

        // A minimal concrete filter that always denies the event
        class DenyAllFilter extends Filter<String> {
            @Override
            public FilterReply decide(String event) {
                return FilterReply.DENY;
            }
        }

        DenyAllFilter filter = new DenyAllFilter();
        appender.addFilter(filter);

        List<Filter<String>> attached = appender.getCopyOfAttachedFiltersList();
        assertEquals("There should be exactly one filter attached", 1, attached.size());
        assertSame("The attached filter should be the one we added", filter, attached.get(0));

        // Verify that the filter chain decision now reflects the added filter
        FilterReply decision = appender.getFilterChainDecision("event");
        assertEquals("Decision should be DENY because of our filter", FilterReply.DENY, decision);

        // Clear filters and verify the list is empty again
        appender.clearAllFilters();
        assertTrue("Filter list should be empty after clearAllFilters()", appender.getCopyOfAttachedFiltersList().isEmpty());

        // After clearing, decision falls back to NEUTRAL
        assertEquals("Decision should be NEUTRAL after clearing filters",
                FilterReply.NEUTRAL, appender.getFilterChainDecision("event"));
    }

    /**
     * Verify that the context can be set and retrieved.
     */
    @Test
    public void testContextAware() {
        NPEAppender<String> appender = new NPEAppender<>();
        assertNull("Context should be null initially", appender.getContext());

        Context fakeContext = new Context() {
            // Minimal stub implementation – only methods required for compilation
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return false; }
            @Override public String getName() { return "fake"; }
            @Override public void setName(String name) {}
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public StatusManager getStatusManager() { return null; }
            @Override public void setContext(Context context) {}
        };

        appender.setContext(fakeContext);
        assertSame("Context retrieved should be the one we set", fakeContext, appender.getContext());
    }
}
