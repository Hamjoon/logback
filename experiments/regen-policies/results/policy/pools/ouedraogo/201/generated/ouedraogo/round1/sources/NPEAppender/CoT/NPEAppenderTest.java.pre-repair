package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.FilterAttachable;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.hamcrest.MatcherAssert;

/**
 * JUnit‑4 test suite for {@link NPEAppender}.
 *
 * The test class follows the requested steps:
 *
 * 1. **Public API extraction** – listed in the Javadoc of the class {@code NPEAppenderPublicApi}.
 * 2. **Basic functional tests** – verify that the inherited public methods work as expected
 *    (e.g. name handling, lifecycle, filter list handling).
 * 3. **Edge‑case & exception tests** – focus on the overridden {@code append} method that
 *    always throws {@link NullPointerException}.  The tests cover:
 *      • calling {@code doAppend} when the appender is started,
 *      • calling {@code doAppend} when the appender is *not* started,
 *      • passing a {@code null} event object,
 *      • verifying that the exception is indeed a {@code NullPointerException}.
 *
 * No mocking frameworks are used; only real objects constructed via public constructors.
 */
public class NPEAppenderTest {

    /**
     * Helper class that merely documents the public API of {@link NPEAppender}.
     * (The methods are inherited from {@link AppenderBase} and the various
     *  super‑interfaces.)
     */
    private static final class NPEAppenderPublicApi {
        // From Appender<E>
        public String getName() {}
        public void setName(String name) {}
        public void doAppend(Object event) {}

        // From LifeCycle (via AppenderBase)
        public void start() {}
        public void stop() {}
        public boolean isStarted() {}

        // From ContextAwareBase (via AppenderBase)
        public void setContext(Context context) {}
        public Context getContext() {}
        public StatusManager getStatusManager() {}
        public void addInfo(String msg) {}
        public void addInfo(String msg, Throwable ex) {}
        public void addWarn(String msg) {}
        public void addWarn(String msg, Throwable ex) {}
        public void addError(String msg) {}
        public void addError(String msg, Throwable ex) {}
        public void addStatus(Status status) {}

        // From FilterAttachable<E>
        public void addFilter(Filter<Object> newFilter) {}
        public void clearAllFilters() {}
        public java.util.List<Filter<Object>> getCopyOfAttachedFiltersList() { return null; }
        public FilterReply getFilterChainDecision(Object event) { return null; }

        // From Object
        public String toString() { return null; }
    }

    /* --------------------------------------------------------------------- */
    /* --------------------------- BASIC TESTS --------------------------- */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetAndGetName() {
        NPEAppender<String> appender = new NPEAppender<>();
        assertNull("Initial name should be null", appender.getName());

        String testName = "myNPEAppender";
        appender.setName(testName);
        assertEquals("Name should be stored correctly", testName, appender.getName());

        // toString() of AppenderBase typically returns the name; verify it contains the name
        assertThat(appender.toString(), containsString(testName));
    }

    @Test
    public void testLifecycleStartStop() {
        NPEAppender<Integer> appender = new NPEAppender<>();

        // initially not started
        assertFalse("Appender should not be started initially", appender.isStarted());

        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        appender.stop();
        assertFalse("Appender should not be started after stop()", appender.isStarted());
    }

    @Test
    public void testFilterListInitiallyEmpty() {
        NPEAppender<Object> appender = new NPEAppender<>();
        assertTrue("Filter list should be empty initially",
                appender.getCopyOfAttachedFiltersList().isEmpty());

        // Adding and then clearing a dummy filter should behave normally
        Filter<Object> dummyFilter = new Filter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                return FilterReply.NEUTRAL;
            }
        };
        appender.addFilter(dummyFilter);
        assertEquals("Filter list size after adding one filter", 1,
                appender.getCopyOfAttachedFiltersList().size());

        appender.clearAllFilters();
        assertTrue("Filter list should be empty after clearAllFilters()", 
                appender.getCopyOfAttachedFiltersList().isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /* ---------------------- EDGE CASE & EXCEPTION TESTS ----------------- */
    /* --------------------------------------------------------------------- */

    /**
     * The core behaviour of {@link NPEAppender} is that its {@code append}
     * implementation always throws {@link NullPointerException}.  When the
     * appender is **started**, {@code doAppend} delegates to {@code append},
     * therefore the NPE should be propagated.
     */
    @Test(expected = NullPointerException.class)
    public void testDoAppendThrowsNPEWhenStarted() {
        NPEAppender<String> appender = new NPEAppender<>();
        appender.start();               // make the appender active
        appender.doAppend("any event"); // should throw NPE
    }

    /**
     * When the appender has **not** been started, {@code AppenderBase#doAppend}
     * normally discards the event without invoking {@code append}.  Consequently
     * no {@link NullPointerException} is expected.
     */
    @Test
    public void testDoAppendDoesNotThrowWhenNotStarted() {
        NPEAppender<String> appender = new NPEAppender<>();
        // appender is *not* started here
        try {
            appender.doAppend("event that should be ignored");
        } catch (Exception e) {
            fail("doAppend should not throw when the appender is not started, but got: " + e);
        }
    }

    /**
     * Passing a {@code null} event to {@code doAppend} while the appender is
     * started should still result in the NPE coming from the overridden
     * {@code append} method.
     */
    @Test(expected = NullPointerException.class)
    public void testDoAppendWithNullEventThrowsNPE() {
        NPEAppender<Object> appender = new NPEAppender<>();
        appender.start();
        appender.doAppend(null); // NPE expected
    }

    /**
     * Verify that the exception thrown is exactly a {@link NullPointerException}
     * and not some other subclass.  This test captures the exception and
     * asserts its type.
     */
    @Test
    public void testDoAppendExceptionIsExactlyNPE() {
        NPEAppender<Integer> appender = new NPEAppender<>();
        appender.start();

        try {
            appender.doAppend(42);
            fail("Expected NullPointerException to be thrown");
        } catch (Exception e) {
            assertTrue("Exception should be a NullPointerException", e instanceof NullPointerException);
            // Optional: check the message is null (as the NPE is thrown without a message)
            assertNull("NPE message should be null", e.getMessage());
        }
    }

    /**
     * The filter chain decision method should safely handle a {@code null}
     * event (the default implementation in {@code AppenderBase} returns
     * {@link FilterReply#NEUTRAL}).  This test confirms that behaviour does not
     * interfere with the NPE‑throwing logic of {@code append}.
     */
    @Test
    public void testGetFilterChainDecisionWithNullEvent() {
        NPEAppender<String> appender = new NPEAppender<>();
        FilterReply reply = appender.getFilterChainDecision(null);
        assertEquals("Default filter chain decision should be NEUTRAL",
                FilterReply.NEUTRAL, reply);
    }
}
