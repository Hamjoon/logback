package ch.qos.logback.core.helpers;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NOPAppenderTest {

    /**
     * Helper subclass that records whether {@code append} was invoked.
     */
    private static class RecordingNOPAppender<E> extends NOPAppender<E> {
        private boolean appendCalled = false;
        private E lastEvent = null;

        @Override
        protected void append(E eventObject) {
            appendCalled = true;
            lastEvent = eventObject;
        }

        boolean isAppendCalled() {
            return appendCalled;
        }

        E getLastEvent() {
            return lastEvent;
        }

        void reset() {
            appendCalled = false;
            lastEvent = null;
        }
    }

    @Test
    public void testNameSetAndGet() {
        NOPAppender<String> appender = new NOPAppender<>();
        assertNull("Default name should be null", appender.getName());

        String testName = "MyNOPAppender";
        appender.setName(testName);
        assertEquals("Name should be set correctly", testName, appender.getName());
    }

    @Test
    public void testLifecycleStartStop() {
        NOPAppender<String> appender = new NOPAppender<>();

        // initially stopped
        assertFalse("Appender should not be started initially", appender.isStarted());

        // start it
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // stop it
        appender.stop();
        assertFalse("Appender should be stopped after stop()", appender.isStarted());
    }

    @Test
    public void testDoAppendWhenNotStartedDoesNotCallAppend() {
        RecordingNOPAppender<String> appender = new RecordingNOPAppender<>();
        // Ensure appender is not started
        assertFalse(appender.isStarted());

        // Call doAppend – should be a no‑op and must not invoke append()
        appender.doAppend("event");
        assertFalse("append() must not be called when appender is not started", appender.isAppendCalled());
    }

    @Test
    public void testDoAppendWhenStartedInvokesAppend() {
        RecordingNOPAppender<Integer> appender = new RecordingNOPAppender<>();
        appender.start();
        assertTrue(appender.isStarted());

        Integer event = 42;
        appender.doAppend(event);

        assertTrue("append() should be invoked when appender is started", appender.isAppendCalled());
        assertEquals("The event passed to append() should be the same as the one given to doAppend()", event, appender.getLastEvent());
    }

    @Test
    public void testDoAppendAfterStopDoesNotInvokeAppend() {
        RecordingNOPAppender<String> appender = new RecordingNOPAppender<>();
        appender.start();
        appender.stop();
        assertFalse(appender.isStarted());

        appender.reset();
        appender.doAppend("anotherEvent");
        assertFalse("append() must not be called after the appender has been stopped", appender.isAppendCalled());
    }

    @Test
    public void testFilterListManagement() {
        NOPAppender<String> appender = new NOPAppender<>();

        // Initially, the filter list should be empty
        assertThat("Initial filter list should be empty",
                appender.getCopyOfAttachedFiltersList(), is(empty()));

        // clearAllFilters on an already empty list should not cause any problem
        appender.clearAllFilters();
        assertThat("Filter list should still be empty after clearAllFilters()",
                appender.getCopyOfAttachedFiltersList(), is(empty()));
    }

    @Test
    public void testToStringContainsNameIfSet() {
        NOPAppender<String> appender = new NOPAppender<>();
        String name = "StringNOP";
        appender.setName(name);
        appender.start(); // to make toString more meaningful in typical implementations

        String description = appender.toString();
        assertNotNull("toString() must never return null", description);
        assertThat("toString() should contain the appender name", description, containsString(name));
    }
}
