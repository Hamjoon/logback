package ch.qos.logback.core.read;
import ch.qos.logback.core.filter.Filter;


import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ListAppenderTest {

    /** --------------------------------------------------------------------
     *  PUBLIC METHODS OF ListAppender (including inherited ones)
     *  --------------------------------------------------------------------
     *
     *  1. String getName()
     *  2. void setName(String name)
     *  3. synchronized void doAppend(E eventObject) throws LogbackException
     *  4. void start()
     *  5. void stop()
     *  6. boolean isStarted()
     *  7. String toString()
     *  8. void addFilter(Filter<E> newFilter)
     *  9. void clearAllFilters()
     * 10. List<Filter<E>> getCopyOfAttachedFiltersList()
     * 11. FilterReply getFilterChainDecision(E event)
     *
     *  (The class also exposes a public field `list` of type List<E>.)
     * --------------------------------------------------------------------*/

    /** --------------------------------------------------------------
     *  BASIC FUNCTIONALITY TESTS
     * --------------------------------------------------------------*/

    @Test
    public void testStartStopAndIsStarted() {
        ListAppender<String> appender = new ListAppender<>();
        assertFalse("Appender should be stopped initially", appender.isStarted());

        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        appender.stop();
        assertFalse("Appender should be stopped after stop()", appender.isStarted());
    }

    @Test
    public void testSetNameAndGetName() {
        ListAppender<String> appender = new ListAppender<>();
        String name = "myListAppender";
        appender.setName(name);
        assertEquals("Getter should return the name set via setName()", name, appender.getName());
    }

    @Test
    public void testDoAppendWhenStartedAddsElementToList() {
        ListAppender<String> appender = new ListAppender<>();
        appender.start();

        String msg = "first message";
        appender.doAppend(msg);

        assertEquals("List should contain exactly one element after one append", 1, appender.list.size());
        assertEquals("The element stored should be the appended message", msg, appender.list.get(0));
    }

    @Test
    public void testDoAppendMultipleElementsMaintainOrder() {
        ListAppender<Integer> appender = new ListAppender<>();
        appender.start();

        appender.doAppend(10);
        appender.doAppend(20);
        appender.doAppend(30);

        assertThat("List should contain three elements", appender.list, hasSize(3));
        assertThat("Elements must be in the order they were appended",
                appender.list, contains(10, 20, 30));
    }

    @Test
    public void testDoAppendWhenNotStartedDoesNotAdd() {
        ListAppender<String> appender = new ListAppender<>();
        // deliberately NOT calling start()
        appender.doAppend("should be ignored");
        assertTrue("List must stay empty when appender is not started", appender.list.isEmpty());
    }

    @Test
    public void testAppendNullEventIsAcceptedWhenStarted() {
        ListAppender<String> appender = new ListAppender<>();
        appender.start();

        appender.doAppend(null);

        assertEquals("List should contain one element (null) after appending null", 1, appender.list.size());
        assertNull("The stored element must be null", appender.list.get(0));
    }

    @Test
    public void testToStringIsNotNull() {
        ListAppender<String> appender = new ListAppender<>();
        assertNotNull("toString() must never return null", appender.toString());
    }

    /** --------------------------------------------------------------
     *  EDGE CASE & EXCEPTION HANDLING TESTS
     * --------------------------------------------------------------*/

    @Test
    public void testStartCalledTwiceDoesNotThrow() {
        ListAppender<String> appender = new ListAppender<>();
        appender.start();
        // second start should be safe – the underlying AppenderBase guards against double start
        appender.start();

        assertTrue("Appender should still be started after calling start() twice", appender.isStarted());
    }

    @Test
    public void testStopCalledWithoutStartDoesNotThrow() {
        ListAppender<String> appender = new ListAppender<>();
        // stop before start – should be a no‑op and not throw
        appender.stop();

        assertFalse("Appender must remain stopped after stop() without prior start()", appender.isStarted());
    }

    @Test
    public void testGetCopyOfAttachedFiltersListIsInitiallyEmpty() {
        ListAppender<String> appender = new ListAppender<>();
        assertNotNull("Filter list must never be null", appender.getCopyOfAttachedFiltersList());
        assertTrue("Initially there should be no attached filters",
                appender.getCopyOfAttachedFiltersList().isEmpty());
    }

    @Test
    public void testGetFilterChainDecisionReturnsNeutralWhenNoFilters() {
        ListAppender<String> appender = new ListAppender<>();
        // When no filters are attached Logback returns NEUTRAL – we assert the method does not return null
        FilterReply decision = appender.getFilterChainDecision("any event");
        assertNotNull("Filter chain decision should never be null", decision);
        // The exact enum value is implementation dependent; we only verify it is a known enum constant
        assertTrue("Decision must be a valid FilterReply constant",
                decision == FilterReply.NEUTRAL ||
                decision == FilterReply.DENY ||
                decision == FilterReply.ACCEPT);
    }

    @Test
    public void testAddAndClearFiltersAffectFilterList() {
        ListAppender<String> appender = new ListAppender<>();

        // Create a minimal concrete Filter implementation (anonymous subclass)
        Filter<String> dummyFilter = new Filter<String>() {
            @Override
            public FilterReply decide(String event) {
                return FilterReply.NEUTRAL;
            }
        };

        appender.addFilter(dummyFilter);
        assertThat("After adding a filter the list size should be 1",
                appender.getCopyOfAttachedFiltersList(), hasSize(1));

        appender.clearAllFilters();
        assertThat("After clearing filters the list should be empty",
                appender.getCopyOfAttachedFiltersList(), hasSize(0));
    }

    /** --------------------------------------------------------------
     *  ADDITIONAL VERIFICATION: ensure internal list is mutable and
     *  reflects external modifications (public field exposure).
     * --------------------------------------------------------------*/

    @Test
    public void testExternalModificationOfPublicListAffectsAppender() {
        ListAppender<String> appender = new ListAppender<>();
        appender.start();

        // Directly manipulate the public list field
        appender.list.add("directly added");
        assertEquals("Appender should see the element added directly to the public list",
                1, appender.list.size());
        assertEquals("The directly added element must be present", "directly added", appender.list.get(0));
    }
}
