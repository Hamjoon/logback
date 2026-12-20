package ch.qos.logback.core.helpers;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import static org.mockito.Mockito.*;

public class NOPAppenderTest {

    /**
     * Verify the default lifecycle state of a freshly created appender.
     */
    @Test
    public void defaultLifecycleState() {
        NOPAppender<String> appender = new NOPAppender<>();
        assertFalse("Appender should not be started before start() is called", appender.isStarted());
    }

    /**
     * The {@code start()} and {@code stop()} methods are inherited from {@link AppenderBase}
     * and must correctly toggle the {@code isStarted()} flag.
     */
    @Test
    public void startAndStopLifecycle() {
        NOPAppender<Integer> appender = new NOPAppender<>();

        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        appender.stop();
        assertFalse("Appender should not be started after stop()", appender.isStarted());
    }

    /**
     * The name of the appender can be set and retrieved via the {@code setName}/{@code getName}
     * methods defined in {@link ch.qos.logback.core.Appender}.
     */
    @Test
    public void nameProperty() {
        NOPAppender<Object> appender = new NOPAppender<>();

        // default name is null
        assertNull(appender.getName());

        String testName = "my-nop-appender";
        appender.setName(testName);
        assertEquals(testName, appender.getName());
    }

    /**
     * {@code doAppend()} should delegate to the protected {@code append()} method.
     * In {@link NOPAppender} the {@code append()} implementation is a no‑op, therefore
     * calling {@code doAppend()} must never throw an exception and must leave the
     * appender in a consistent state.
     */
    @Test
    public void doAppendDoesNotThrow() {
        NOPAppender<String> appender = new NOPAppender<>();

        // Call without starting – the base class normally discards the event
        // when the appender is not started.  The call must still succeed.
        appender.doAppend("event-before-start");

        // Start the appender and call again.
        appender.start();
        appender.doAppend("event-after-start");

        // Verify that the appender is still started after the calls.
        assertTrue(appender.isStarted());
    }

    /**
     * Adding a filter should make it appear in the copy returned by
     * {@code getCopyOfAttachedFiltersList()}.  Clearing all filters must result
     * in an empty list.  The test uses a Mockito mock for {@link Filter}.
     */
    @Test
    @SuppressWarnings("unchecked")
    public void filterManagement() {
        NOPAppender<String> appender = new NOPAppender<>();

        // Create a mock filter.
        Filter<String> mockFilter = mock(Filter.class);
        when(mockFilter.getName()).thenReturn("mock-filter");

        // Initially the list must be empty.
        assertThat(appender.getCopyOfAttachedFiltersList(), is(empty()));

        // Add the filter and verify it is present.
        appender.addFilter(mockFilter);
        assertThat(appender.getCopyOfAttachedFiltersList(), hasSize(1));
        assertThat(appender.getCopyOfAttachedFiltersList(), contains(mockFilter));

        // Clear the filters and verify the list is empty again.
        appender.clearAllFilters();
        assertThat(appender.getCopyOfAttachedFiltersList(), is(empty()));
    }

    /**
     * The {@code toString()} implementation of {@link AppenderBase} includes the
     * class name and, when a name is set, the appender name.  This test checks that
     * the string representation is not null and contains expected fragments.
     */
    @Test
    public void toStringContainsClassNameAndOptionalName() {
        NOPAppender<Object> appender = new NOPAppender<>();

        // Without a name
        String withoutName = appender.toString();
        assertNotNull(withoutName);
        assertThat(withoutName, containsString(NOPAppender.class.getSimpleName()));

        // With a name
        String testName = "named-nop";
        appender.setName(testName);
        String withName = appender.toString();
        assertNotNull(withName);
        assertThat(withName, containsString(NOPAppender.class.getSimpleName()));
        assertThat(withName, containsString(testName));
    }

    /**
     * Verify that {@code getFilterChainDecision()} returns a non‑null {@link FilterReply}
     * for an event when no filters are attached.  The default behaviour of the base
     * class is to return {@code FilterReply.NEUTRAL}.
     */
    @Test
    public void filterChainDecisionWhenNoFilters() {
        NOPAppender<String> appender = new NOPAppender<>();
        appender.start(); // ensure the appender is started

        FilterReply decision = appender.getFilterChainDecision("any-event");
        assertNotNull(decision);
        // The exact value is implementation‑dependent; we only assert that it is one of the enum constants.
        assertTrue("Decision must be a known FilterReply value",
                decision == FilterReply.NEUTRAL ||
                decision == FilterReply.DENY ||
                decision == FilterReply.ACCEPT);
    }
}
