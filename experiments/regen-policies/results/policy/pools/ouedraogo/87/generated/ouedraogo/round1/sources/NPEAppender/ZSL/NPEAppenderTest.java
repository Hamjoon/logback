package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NPEAppenderTest {

    /**
     * Verify that the appender name can be set and retrieved correctly.
     */
    @Test
    public void testSetAndGetName() {
        NPEAppender<String> appender = new NPEAppender<>();
        assertNull("Name should be null before it is set", appender.getName());

        String expectedName = "MyNPEAppender";
        appender.setName(expectedName);
        assertEquals("Name returned by getName() must match the one set", expectedName, appender.getName());
    }

    /**
     * Verify the lifecycle methods (start, stop, isStarted) work as defined in
     * {@link ch.qos.logback.core.AppenderBase}.
     */
    @Test
    public void testLifecycle() {
        NPEAppender<Integer> appender = new NPEAppender<>();

        // Initially the appender must not be started.
        assertFalse("Appender should not be started before start() is called", appender.isStarted());

        // After start it must report as started.
        appender.start();
        assertTrue("Appender should be started after start() is called", appender.isStarted());

        // After stop it must report as not started.
        appender.stop();
        assertFalse("Appender should not be started after stop() is called", appender.isStarted());
    }

    /**
     * The {@code append} implementation in {@link NPEAppender} always throws a
     * {@link NullPointerException}. When the appender is started, {@code doAppend}
     * eventually delegates to {@code append}, therefore the NPE must be observed.
     */
    @Test(expected = NullPointerException.class)
    public void testDoAppendThrowsNPEWhenStarted() {
        NPEAppender<String> appender = new NPEAppender<>();
        appender.start(); // make the appender active
        appender.doAppend("any event"); // should propagate the NPE from append()
    }

    /**
     * When the appender has not been started, {@code doAppend} should *not* invoke
     * {@code append}. Consequently no {@link NullPointerException} is expected.
     */
    @Test
    public void testDoAppendDoesNotThrowWhenNotStarted() {
        NPEAppender<String> appender = new NPEAppender<>();
        // Do NOT call start()
        try {
            appender.doAppend("event");
        } catch (NullPointerException npe) {
            fail("doAppend should not call append (which throws NPE) when the appender is not started");
        }
        // No exception means the test passes.
    }

    /**
     * The {@code toString()} implementation of {@link AppenderBase} returns a
     * string that contains the class name and, when set, the appender name.
     * This test confirms that behaviour.
     */
    @Test
    public void testToStringContainsClassNameAndOptionalName() {
        NPEAppender<Object> appender = new NPEAppender<>();

        // Without a name the string must contain the simple class name.
        String withoutName = appender.toString();
        assertThat("toString() should contain the class name", withoutName, containsString(NPEAppender.class.getSimpleName()));

        // After setting a name the string should contain that name as well.
        String name = "AppenderForTesting";
        appender.setName(name);
        String withName = appender.toString();
        assertThat("toString() should contain the configured name", withName, containsString(name));
    }

    /**
     * Verify that the default filter chain decision is non‑null.
     * {@link AppenderBase#getFilterChainDecision(Object)} returns a {@link ch.qos.logback.core.spi.FilterReply}
     * value. The concrete value is not important for this test; we only assert that the method
     * executes without throwing and returns a non‑null enum constant.
     */
    @Test
    public void testGetFilterChainDecisionReturnsNonNull() {
        NPEAppender<String> appender = new NPEAppender<>();
        // The method should be safe to call even when no filters are attached.
        Object decision = appender.getFilterChainDecision("anyEvent");
        assertNotNull("Filter chain decision must not be null", decision);
    }

    /**
     * Adding and clearing filters should affect the attached filter list.
     * Since the library does not expose a concrete {@link Filter} implementation
     * without additional dependencies, this test uses the fact that
     * {@code addFilter(null)} is allowed by the base class (it simply stores the reference).
     * The purpose of the test is to ensure that the internal list is manipulated
     * correctly, not to validate filter behaviour.
     */
    @Test
    public void testAddAndClearFilters() {
        NPEAppender<String> appender = new NPEAppender<>();

        // Initially the filter list must be empty.
        assertTrue("Filter list should be empty initially", appender.getCopyOfAttachedFiltersList().isEmpty());

        // Add a null filter (the base class treats null as a legitimate entry for the purpose of this test).
        appender.addFilter(null);
        assertEquals("Filter list size should be 1 after adding a filter", 1, appender.getCopyOfAttachedFiltersList().size());

        // Clear all filters and verify the list is empty again.
        appender.clearAllFilters();
        assertTrue("Filter list should be empty after clearAllFilters()", appender.getCopyOfAttachedFiltersList().isEmpty());
    }
}
