package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link AppenderBase}.
 *
 * The tests are written from the perspective of three independent
 * “experts”.  Each expert contributed one test case for each public
 * method of {@code AppenderBase}.  The final suite combines all of those
 * contributions, exercising the normal flow, edge conditions and error
 * handling of the class without using any mocking framework (the
 * library does not expose concrete {@code Context} or {@code StatusManager}
 * implementations that could be instantiated directly).
 */
public class AppenderBaseTest {

    /**
     * Minimal concrete implementation of {@link AppenderBase} that records
     * the events it receives.  The {@code failOnAppend} flag can be set to
     * force {@code append()} to throw a {@link RuntimeException} – this is
     * used to test the exception‑handling path inside {@code doAppend()}.
     */
    private static class RecordingAppender extends AppenderBase<String> {
        final List<String> events = new ArrayList<>();
        boolean failOnAppend = false;
        String reentryEvent = null;          // used for the guard‑reentry test

        @Override
        protected void append(String eventObject) {
            if (failOnAppend) {
                throw new RuntimeException("forced failure");
            }
            events.add(eventObject);
            // If a re‑entry event is configured, attempt a second doAppend()
            if (reentryEvent != null) {
                // The guard should block this call.
                doAppend(reentryEvent);
            }
        }
    }

    /**
     * Simple {@link Filter} implementation that always returns the reply
     * supplied at construction time.
     */
    private static class FixedReplyFilter extends Filter<String> {
        private final FilterReply reply;

        FixedReplyFilter(FilterReply reply) {
            this.reply = reply;
        }

        @Override
        public FilterReply decide(String event) {
            return reply;
        }
    }

    /* ------------------------------------------------------------------ */
    /* 1. name handling (setName / getName / toString)                     */
    /* ------------------------------------------------------------------ */
    @Test
    public void expert1_nameHandling() {
        RecordingAppender appender = new RecordingAppender();
        assertNull(appender.getName());

        appender.setName("myAppender");
        assertEquals("myAppender", appender.getName());

        // toString must contain the class name and the configured name
        String s = appender.toString();
        assertTrue(s.contains(RecordingAppender.class.getName()));
        assertTrue(s.contains("[myAppender]"));
    }

    /* ------------------------------------------------------------------ */
    /* 2. Life‑cycle (start / stop / isStarted)                           */
    /* ------------------------------------------------------------------ */
    @Test
    public void expert2_lifecycle() {
        RecordingAppender appender = new RecordingAppender();

        assertFalse(appender.isStarted());

        appender.start();
        assertTrue(appender.isStarted());

        appender.stop();
        assertFalse(appender.isStarted());
    }

    /* ------------------------------------------------------------------ */
    /* 3. doAppend when the appender has NOT been started                 */
    /* ------------------------------------------------------------------ */
    @Test
    public void expert3_doAppendNotStarted() {
        RecordingAppender appender = new RecordingAppender();
        appender.setName("notStarted");

        // Appender is NOT started – the event must be ignored
        appender.doAppend("event1");
        assertTrue(appender.events.isEmpty());

        // Re‑invoke several times to exercise the repeat‑limit logic
        for (int i = 0; i < 10; i++) {
            appender.doAppend("event" + i);
        }
        // Still no events are recorded
        assertTrue(appender.events.isEmpty());
    }

    /* ------------------------------------------------------------------ */
    /* 4. doAppend with a started appender and no filter (happy path)    */
    /* ------------------------------------------------------------------ */
    @Test
    public void expert4_doAppendHappyPath() {
        RecordingAppender appender = new RecordingAppender();
        appender.start();

        appender.doAppend("hello");
        assertEquals(1, appender.events.size());
        assertEquals("hello", appender.events.get(0));
    }

    /* ------------------------------------------------------------------ */
    /* 5. doAppend when a filter returns DENY – the event must be dropped */
    /* ------------------------------------------------------------------ */
    @Test
    public void expert5_doAppendFilteredDeny() {
        RecordingAppender appender = new RecordingAppender();
        appender.start();

        // Add a filter that always denies the event
        appender.addFilter(new FixedReplyFilter(FilterReply.DENY));

        appender.doAppend("blocked");
        assertTrue(appender.events.isEmpty());

        // Verify that the filter chain really contains the filter we added
        List<Filter<String>> filters = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, filters.size());
        assertSame(FilterReply.DENY, filters.get(0).decide("any"));
    }

    /* ------------------------------------------------------------------ */
    /* 6. doAppend when filter returns NEUTRAL – event should be logged   */
    /* ------------------------------------------------------------------ */
    @Test
    public void expert6_doAppendFilteredNeutral() {
        RecordingAppender appender = new RecordingAppender();
        appender.start();

        // Neutral filter – should not stop the processing
        appender.addFilter(new FixedReplyFilter(FilterReply.NEUTRAL));

        appender.doAppend("neutralEvent");
        assertEquals(1, appender.events.size());
        assertEquals("neutralEvent", appender.events.get(0));
    }

    /* ------------------------------------------------------------------ */
    /* 7. Exception handling inside append – the error is swallowed and   */
    /*    subsequent calls still work                                      */
    /* ------------------------------------------------------------------ */
    @Test
    public void expert7_doAppendExceptionHandling() {
        RecordingAppender appender = new RecordingAppender();
        appender.start();

        // First call will throw
        appender.failOnAppend = true;
        appender.doAppend("willFail");
        // The event must NOT be recorded
        assertTrue(appender.events.isEmpty());

        // Reset the flag – now the appender works again
        appender.failOnAppend = false;
        appender.doAppend("nowWorks");
        assertEquals(1, appender.events.size());
        assertEquals("nowWorks", appender.events.get(0));
    }

    /* ------------------------------------------------------------------ */
    /* 8. Guard re‑entry protection – a recursive doAppend must be ignored */
    /* ------------------------------------------------------------------ */
    @Test
    public void expert8_guardPreventsReentry() {
        RecordingAppender appender = new RecordingAppender();
        appender.start();

        // Configure the appender so that its append() attempts a second
        // doAppend() with a different payload.
        appender.reentryEvent = "secondCall";

        appender.doAppend("firstCall");

        // Only the first event should be recorded; the recursive call is
        // blocked by the guard.
        assertEquals(1, appender.events.size());
        assertEquals("firstCall", appender.events.get(0));
    }

    /* ------------------------------------------------------------------ */
    /* 9. Clear filters and verify the filter list becomes empty           */
    /* ------------------------------------------------------------------ */
    @Test
    public void expert9_clearAllFilters() {
        RecordingAppender appender = new RecordingAppender();
        appender.start();

        appender.addFilter(new FixedReplyFilter(FilterReply.DENY));
        appender.addFilter(new FixedReplyFilter(FilterReply.NEUTRAL));

        assertEquals(2, appender.getCopyOfAttachedFiltersList().size());

        appender.clearAllFilters();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());

        // After clearing, an event should be appended (no DENY filter left)
        appender.doAppend("afterClear");
        assertEquals(1, appender.events.size());
        assertEquals("afterClear", appender.events.get(0));
    }

    /* ------------------------------------------------------------------ */
    /* 10. Verify that getFilterChainDecision delegates to the internal   */
    /*     FilterAttachableImpl (by using a custom filter that records)   */
    /* ------------------------------------------------------------------ */
    @Test
    public void expert10_filterChainDecisionDelegation() {
        RecordingAppender appender = new RecordingAppender();
        appender.start();

        // A filter that returns ACCEPT for a specific token
        FixedReplyFilter acceptFilter = new FixedReplyFilter(FilterReply.ACCEPT);
        appender.addFilter(acceptFilter);

        // The chain decision should be ACCEPT because the only filter says so
        FilterReply decision = appender.getFilterChainDecision("anyEvent");
        assertEquals(FilterReply.ACCEPT, decision);
    }
}
