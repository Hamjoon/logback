package ch.qos.logback.core.read;
import ch.qos.logback.core.filter.Filter;


import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ListAppenderTest {

    private ListAppender<String> appender;

    @Before
    public void setUp() {
        appender = new ListAppender<>();
    }

    @After
    public void tearDown() {
        // Ensure the appender is stopped after each test to avoid side‑effects
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Verify the initial state of a freshly created ListAppender.
     */
    @Test
    public void testInitialState() {
        // The internal list must be empty
        assertThat(appender.list, is(empty()));
        // The appender must not be started automatically
        assertFalse(appender.isStarted());
        // Name is null by default
        assertNull(appender.getName());
    }

    /**
     * A started appender should accept events via doAppend and store them
     * in the public {@code list} field.
     */
    @Test
    public void testStartAndAppend() {
        appender.start();
        assertTrue(appender.isStarted());

        appender.doAppend("first");
        assertThat(appender.list, hasSize(1));
        assertEquals("first", appender.list.get(0));
    }

    /**
     * Multiple calls to {@code doAppend} must preserve ordering.
     */
    @Test
    public void testAppendMultipleEvents() {
        appender.start();

        appender.doAppend("one");
        appender.doAppend("two");
        appender.doAppend("three");

        assertThat(appender.list, contains("one", "two", "three"));
    }

    /**
     * Edge case: appending {@code null}. The base implementation of
     * {@code AppenderBase.doAppend} does not forbid null values, therefore
     * the ListAppender should store the null element.
     */
    @Test
    public void testAppendNullEvent() {
        appender.start();

        appender.doAppend(null);
        assertThat(appender.list, hasSize(1));
        assertNull(appender.list.get(0));
    }

    /**
     * After the appender is stopped, further calls to {@code doAppend}
     * must **not** add new elements to the list. This is the behaviour
     * defined by {@code AppenderBase.doAppend} (it checks {@code isStarted()}).
     */
    @Test
    public void testAppendAfterStop() {
        appender.start();
        appender.doAppend("before-stop");
        assertThat(appender.list, hasSize(1));

        appender.stop();
        assertFalse(appender.isStarted());

        // Attempt to append after stop – list must stay unchanged
        appender.doAppend("after-stop");
        assertThat(appender.list, hasSize(1));
        assertEquals("before-stop", appender.list.get(0));
    }

    /**
     * Verify that the name setters/getters inherited from {@code AppenderBase}
     * work as expected.
     */
    @Test
    public void testSetAndGetName() {
        String name = "myListAppender";
        appender.setName(name);
        assertEquals(name, appender.getName());
    }

    /**
     * Ensure that the filter‑related methods inherited from {@code AppenderBase}
     * do not throw unexpected exceptions when used with a fresh ListAppender.
     * (The concrete filter logic is not part of this class, we only verify that
     * the calls succeed.)
     */
    @Test
    public void testFilterChainMethodsDoNotFail() {
        appender.start();

        // No filters are attached, so the list should be empty
        List<Filter<String>> filters = appender.getCopyOfAttachedFiltersList();
        assertThat(filters, is(empty()));

        // Adding a dummy filter (using an anonymous subclass) should be safe
        Filter<String> dummyFilter = new Filter<String>() {
            @Override
            public FilterReply decide(String event) {
                return FilterReply.NEUTRAL;
            }
        };
        appender.addFilter(dummyFilter);
        assertThat(appender.getCopyOfAttachedFiltersList(), contains(dummyFilter));

        // Clearing filters must leave the list empty again
        appender.clearAllFilters();
        assertThat(appender.getCopyOfAttachedFiltersList(), is(empty()));
    }

    /**
     * Verify that {@code toString()} returns a non‑null representation.
     * The concrete format is not defined, but it must not be {@code null}.
     */
    @Test
    public void testToStringNotNull() {
        assertNotNull(appender.toString());
    }
}
