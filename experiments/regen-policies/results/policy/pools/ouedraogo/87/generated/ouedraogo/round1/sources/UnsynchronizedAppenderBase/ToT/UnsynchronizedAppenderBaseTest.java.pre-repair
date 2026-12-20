package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Comprehensive JUnit‑4 tests for {@link UnsynchronizedAppenderBase}.
 *
 * The test suite covers:
 * <ul>
 *   <li>basic bean properties (name, start/stop, toString)</li>
 *   <li>filter handling (add, clear, decision chain)</li>
 *   <li>the {@code doAppend} workflow:
 *       <ul>
 *         <li>behaviour when the appender is not started</li>
 *         <li>filter denial</li>
 *         <li>normal successful append</li>
 *         <li>exception handling inside {@code append}</li>
 *         <li>re‑entrancy guard</li>
 *       </ul>
 *   </li>
 * </ul>
 *
 * No external mocking frameworks are used; concrete test‑only subclasses are created
 * for the abstract types required by the API.
 */
public class UnsynchronizedAppenderBaseTest {

    /** Simple concrete implementation that records appended events. */
    private static class TestAppender extends UnsynchronizedAppenderBase<String> {
        final List<String> events = new ArrayList<>();
        boolean throwException = false;
        int appendInvocations = 0;
        /** optional re‑entry trigger */
        boolean reenter = false;

        @Override
        protected void append(String eventObject) {
            appendInvocations++;
            if (throwException) {
                throw new RuntimeException("forced exception");
            }
            events.add(eventObject);
            if (reenter) {
                // attempt a second call to doAppend – the guard must stop recursion
                this.doAppend(eventObject);
            }
        }

        int getAppendInvocations() {
            return appendInvocations;
        }

        List<String> getEvents() {
            return events;
        }
    }

    /** Minimal filter that always returns a predefined {@link FilterReply}. */
    private static class StubFilter extends Filter<String> {
        private final FilterReply reply;

        StubFilter(FilterReply reply) {
            this.reply = reply;
        }

        @Override
        public FilterReply decide(String event) {
            return reply;
        }
    }

    @Test
    public void testNameGetterSetter() {
        TestAppender appender = new TestAppender();
        appender.setName("myAppender");
        assertEquals("myAppender", appender.getName());
    }

    @Test
    public void testStartStopIsStarted() {
        TestAppender appender = new TestAppender();
        assertFalse(appender.isStarted());

        appender.start();
        assertTrue(appender.isStarted());

        appender.stop();
        assertFalse(appender.isStarted());
    }

    @Test
    public void testToStringContainsClassNameAndAppenderName() {
        TestAppender appender = new TestAppender();
        appender.setName("demo");
        String s = appender.toString();
        assertTrue(s.contains(TestAppender.class.getName()));
        assertTrue(s.contains("[demo]"));
    }

    @Test
    public void testAddAndClearFilters() {
        TestAppender appender = new TestAppender();
        StubFilter f1 = new StubFilter(FilterReply.NEUTRAL);
        StubFilter f2 = new StubFilter(FilterReply.DENY);

        appender.addFilter(f1);
        appender.addFilter(f2);
        List<Filter<String>> list = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, list.size());
        assertTrue(list.contains(f1));
        assertTrue(list.contains(f2));

        appender.clearAllFilters();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());
    }

    @Test
    public void testFilterChainDecision() {
        TestAppender appender = new TestAppender();
        StubFilter denyFilter = new StubFilter(FilterReply.DENY);
        appender.addFilter(denyFilter);

        FilterReply decision = appender.getFilterChainDecision("any event");
        assertEquals(FilterReply.DENY, decision);
    }

    @Test
    public void testDoAppendWhenNotStartedDoesNotAppend() {
        TestAppender appender = new TestAppender();
        // appender is *not* started
        appender.doAppend("event1");
        assertEquals(0, appender.getAppendInvocations());
        assertTrue(appender.getEvents().isEmpty());
    }

    @Test
    public void testDoAppendFilteredOut() {
        TestAppender appender = new TestAppender();
        appender.start();
        appender.addFilter(new StubFilter(FilterReply.DENY));

        appender.doAppend("event2");
        // append must not be invoked because filter denies
        assertEquals(0, appender.getAppendInvocations());
        assertTrue(appender.getEvents().isEmpty());
    }

    @Test
    public void testDoAppendSuccessfulPath() {
        TestAppender appender = new TestAppender();
        appender.start(); // mark as started
        appender.doAppend("okEvent");

        assertEquals(1, appender.getAppendInvocations());
        assertEquals(1, appender.getEvents().size());
        assertEquals("okEvent", appender.getEvents().get(0));
    }

    @Test
    public void testDoAppendExceptionIsCaughtAndDoesNotPropagate() {
        TestAppender appender = new TestAppender();
        appender.start();
        appender.throwException = true; // force append to throw

        // first call – exception should be swallowed
        appender.doAppend("badEvent");
        // append was attempted (counter incremented) but the exception did not escape
        assertEquals(1, appender.getAppendInvocations());

        // second call – ensure the appender still works after the previous failure
        appender.throwException = false;
        appender.doAppend("goodEvent");
        assertEquals(2, appender.getAppendInvocations());
        assertEquals("goodEvent", appender.getEvents().get(0));
    }

    @Test
    public void testGuardPreventsReentry() {
        TestAppender appender = new TestAppender();
        appender.start();
        appender.reenter = true; // append will call doAppend again

        appender.doAppend("recursiveEvent");

        // The guard should have prevented the second (recursive) call,
        // therefore only one invocation of append is recorded.
        assertEquals(1, appender.getAppendInvocations());
        assertEquals(1, appender.getEvents().size());
        assertEquals("recursiveEvent", appender.getEvents().get(0));
    }
}
