package ch.qos.logback.core.helpers;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class NOPAppenderTest {

    /**
     * Simple concrete Filter implementation used for the tests.
     */
    private static class SimpleFilter extends Filter<Object> {
        private final FilterReply reply;

        SimpleFilter(FilterReply reply) {
            this.reply = reply;
        }

        @Override
        public FilterReply decide(Object event) {
            return reply;
        }
    }

    @Test
    public void testSetAndGetName() {
        NOPAppender<String> appender = new NOPAppender<>();
        assertNull("Initial name should be null", appender.getName());

        String name = "MyNOPAppender";
        appender.setName(name);
        assertEquals(name, appender.getName());
    }

    @Test
    public void testLifecycle() {
        NOPAppender<Integer> appender = new NOPAppender<>();
        assertFalse("Appender should not be started initially", appender.isStarted());

        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        appender.stop();
        assertFalse("Appender should not be started after stop()", appender.isStarted());
    }

    @Test
    public void testDoAppendDoesNotThrow() {
        NOPAppender<String> appender = new NOPAppender<>();
        appender.start(); // start the appender to be in a normal state
        // The append method is a no‑op, so we only verify that no exception is thrown.
        appender.doAppend("test event");
    }

    @Test
    public void testDoAppendWithNullEvent() {
        NOPAppender<Object> appender = new NOPAppender<>();
        appender.start();
        // Passing null should also be safe – the method should simply return.
        appender.doAppend(null);
    }

    @Test
    public void testAddAndRetrieveFilters() {
        NOPAppender<String> appender = new NOPAppender<>();
        Filter<String> denyFilter = new SimpleFilter(FilterReply.DENY);
        Filter<String> neutralFilter = new SimpleFilter(FilterReply.NEUTRAL);

        appender.addFilter(denyFilter);
        appender.addFilter(neutralFilter);

        List<Filter<String>> attached = appender.getCopyOfAttachedFiltersList();
        assertEquals("Two filters should be attached", 2, attached.size());
        assertTrue("First filter should be the deny filter", attached.contains(denyFilter));
        assertTrue("Second filter should be the neutral filter", attached.contains(neutralFilter));
    }

    @Test
    public void testClearAllFilters() {
        NOPAppender<String> appender = new NOPAppender<>();
        appender.addFilter(new SimpleFilter(FilterReply.ACCEPT));
        appender.addFilter(new SimpleFilter(FilterReply.DENY));

        assertFalse("Filter list should not be empty before clearing", appender.getCopyOfAttachedFiltersList().isEmpty());

        appender.clearAllFilters();
        assertTrue("Filter list should be empty after clearAllFilters()", appender.getCopyOfAttachedFiltersList().isEmpty());
    }

    @Test
    public void testFilterChainDecision() {
        NOPAppender<String> appender = new NOPAppender<>();
        Filter<String> denyFilter = new SimpleFilter(FilterReply.DENY);
        Filter<String> acceptFilter = new SimpleFilter(FilterReply.ACCEPT);

        // When the first filter returns DENY, the chain decision must be DENY
        appender.addFilter(denyFilter);
        appender.addFilter(acceptFilter);
        appender.start();

        FilterReply decision = appender.getFilterChainDecision("any event");
        assertEquals("Filter chain should stop at first DENY", FilterReply.DENY, decision);
    }

    @Test
    public void testToStringContainsName() {
        NOPAppender<String> appender = new NOPAppender<>();
        String name = "AppenderForToString";
        appender.setName(name);
        String description = appender.toString();
        assertNotNull("toString should not return null", description);
        assertTrue("toString should contain the appender name", description.contains(name));
    }

    @Test
    public void testContextAwareMethodsDoNotFail() {
        NOPAppender<String> appender = new NOPAppender<>();

        // The following calls are part of ContextAwareBase; they should not throw.
        appender.addInfo("info message");
        appender.addInfo("info with exception", new RuntimeException("test"));
        appender.addWarn("warn message");
        appender.addWarn("warn with exception", new IllegalStateException("test"));
        appender.addError("error message");
        appender.addError("error with exception", new AssertionError("test"));

        // Context can be null; the setter/getter should accept null.
        appender.setContext(null);
        assertNull(appender.getContext());

        // StatusManager can also be null.
        assertNull(appender.getStatusManager());

        // Adding a status should not throw even if the internal manager is null.
        appender.addStatus(new Status() {
            @Override
            public Level getLevel() {
                return Level.INFO;
            }

            @Override
            public String getMessage() {
                return "test status";
            }

            @Override
            public Throwable getThrowable() {
                return null;
            }

            @Override
            public long getTimeStamp() {
                return System.currentTimeMillis();
            }

            @Override
            public void setOrigin(Object origin) {
                // no‑op
            }

            @Override
            public Object getOrigin() {
                return null;
            }

            @Override
            public void add(Status status) {
                // no‑op
            }

            @Override
            public List<Status> getCopyOfStatusList() {
                return null;
            }

            @Override
            public void setContext(Context context) {
                // no‑op
            }

            @Override
            public Context getContext() {
                return null;
            }
        });
    }
}
