package ch.qos.logback.core.testUtil;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link NPEAppender}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API inherited from {@link AppenderBase} (name handling, lifecycle, {@code toString}).</li>
 *   <li>Normal operation of {@code doAppend} when the appender is not started.</li>
 *   <li>Verification that {@code doAppend} ultimately delegates to {@code append} which always throws
 *       {@link NullPointerException}.</li>
 *   <li>Edge‑case scenarios such as invoking {@code doAppend} with {@code null} events,
 *       invoking it before/after {@code start()}, and invoking it after {@code stop()}.</li>
 * </ul>
 *
 * No mocking frameworks are used – all objects are real instances created via their public constructors.
 */
public class NPEAppenderTest {

    /**
     * Helper to create a fresh, non‑started NPEAppender instance.
     */
    private NPEAppender<Object> createAppender() {
        return new NPEAppender<>();
    }

    /** -----------------------------------------------------------------------
     *  1.  Name handling (getName / setName)
     *  -----------------------------------------------------------------------
     */
    @Test
    public void testNameGetterSetter() {
        NPEAppender<Object> appender = createAppender();
        assertNull("Initial name should be null", appender.getName());

        String testName = "myNPEAppender";
        appender.setName(testName);
        assertEquals("Name after setName should match", testName, appender.getName());
    }

    /** -----------------------------------------------------------------------
     *  2.  Lifecycle (start, stop, isStarted)
     *  -----------------------------------------------------------------------
     */
    @Test
    public void testLifecycleStartStop() {
        NPEAppender<Object> appender = createAppender();

        // initially not started
        assertFalse("Appender should not be started initially", appender.isStarted());

        // start
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // start again – should stay started and not throw
        appender.start();
        assertTrue("Appender should remain started after a second start()", appender.isStarted());

        // stop
        appender.stop();
        assertFalse("Appender should not be started after stop()", appender.isStarted());

        // stop again – should stay stopped and not throw
        appender.stop();
        assertFalse("Appender should remain stopped after a second stop()", appender.isStarted());
    }

    /** -----------------------------------------------------------------------
     *  3.  toString() – should contain the appender name if one is set
     *  -----------------------------------------------------------------------
     */
    @Test
    public void testToStringContainsName() {
        NPEAppender<Object> appender = createAppender();
        String name = "awesomeAppender";
        appender.setName(name);
        String description = appender.toString();
        assertNotNull("toString() must not return null", description);
        assertTrue("toString() should contain the appender name", description.contains(name));
    }

    /** -----------------------------------------------------------------------
     *  4.  doAppend when the appender is NOT started – should NOT invoke append()
     *      (and therefore must NOT throw NullPointerException)
     *  -----------------------------------------------------------------------
     */
    @Test
    public void testDoAppendWhenNotStartedDoesNotThrow() {
        NPEAppender<Object> appender = createAppender();
        // appender is not started – calling doAppend should be a no‑op, regardless of the event value
        appender.doAppend(new Object());   // should not throw
        appender.doAppend(null);           // should also not throw
    }

    /** -----------------------------------------------------------------------
     *  5.  doAppend when the appender IS started – should delegate to append()
     *      which always throws NullPointerException
     *  -----------------------------------------------------------------------
     */
    @Test(expected = NullPointerException.class)
    public void testDoAppendWhenStartedThrowsNPE() {
        NPEAppender<Object> appender = createAppender();
        appender.start();                  // now the appender is started
        appender.doAppend(new Object());   // should trigger NPE from append()
    }

    /** -----------------------------------------------------------------------
     *  6.  doAppend with a null event when started – still triggers NPE
     *  -----------------------------------------------------------------------
     */
    @Test(expected = NullPointerException.class)
    public void testDoAppendNullEventWhenStartedThrowsNPE() {
        NPEAppender<Object> appender = createAppender();
        appender.start();
        appender.doAppend(null);           // append() ignores the argument and throws NPE
    }

    /** -----------------------------------------------------------------------
     *  7.  doAppend after the appender has been stopped – must NOT throw NPE
     *  -----------------------------------------------------------------------
     */
    @Test
    public void testDoAppendAfterStopDoesNotThrow() {
        NPEAppender<Object> appender = createAppender();
        appender.start();
        // Verify that it throws while started
        try {
            appender.doAppend(new Object());
            fail("Expected NullPointerException while appender is started");
        } catch (NullPointerException expected) {
            // expected – ignore
        }

        // Stop the appender and call doAppend again; this time it should be a no‑op
        appender.stop();
        appender.doAppend(new Object());   // should not throw
        appender.doAppend(null);           // should not throw
    }

    /** -----------------------------------------------------------------------
     *  8.  Filter handling – basic sanity checks (no exception expected)
     *      We use the concrete Filter API only to ensure that the inherited
     *      methods can be called without blowing up.  A minimal anonymous
     *      Filter implementation is provided.
     *  -----------------------------------------------------------------------
     */
    @Test
    public void testFilterManagementDoesNotThrow() {
        NPEAppender<Object> appender = createAppender();

        // The filter list should be empty initially
        assertTrue("Filter list should be empty initially",
                appender.getCopyOfAttachedFiltersList().isEmpty());

        // Add a dummy filter
        Filter<Object> dummyFilter = new Filter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                // For the purpose of this test we simply accept everything
                return FilterReply.NEUTRAL;
            }
        };
        appender.addFilter(dummyFilter);
        assertEquals("Filter list size after adding one filter", 1,
                appender.getCopyOfAttachedFiltersList().size());

        // Clear filters and verify the list is empty again
        appender.clearAllFilters();
        assertTrue("Filter list should be empty after clearAllFilters()", 
                appender.getCopyOfAttachedFiltersList().isEmpty());

        // getFilterChainDecision should return NEUTRAL for any event when no filters are present
        assertEquals("Filter decision with no filters should be NEUTRAL",
                FilterReply.NEUTRAL, appender.getFilterChainDecision(new Object()));
    }

    /** -----------------------------------------------------------------------
     *  9.  Context handling – ensure the inherited ContextAware methods work.
     *  -----------------------------------------------------------------------
     */
    @Test
    public void testContextAwareMethods() {
        NPEAppender<Object> appender = createAppender();

        // The default context is null
        assertNull("Initial context should be null", appender.getContext());

        // Set a dummy context and verify retrieval
        Context dummyContext = new Context() {
            // Minimal stub implementation – all methods are no‑ops
            @Override public void setName(String name) {}
            @Override public String getName() { return "dummy"; }
            @Override public void putObject(String key, Object value) {}
            @Override public Object getObject(String key) { return null; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void addStatusListener(StatusListener listener) {}
            @Override public void removeStatusListener(StatusListener listener) {}
            @Override public List<Status> getCopyOfStatusList() { return null; }
            @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
            @Override public boolean isPackagingDataEnabled() { return false; }
            @Override public void setMaximumCallerDataDepth(int maxDepth) {}
            @Override public int getMaximumCallerDataDepth() { return 0; }
            @Override public void setContextName(String name) {}
            @Override public String getContextName() { return "dummy"; }
        };
        appender.setContext(dummyContext);
        assertSame("Context retrieved should be the same instance that was set", dummyContext, appender.getContext());

        // Verify that adding an info message does not throw
        appender.addInfo("test info message");
    }
}
