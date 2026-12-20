package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.LogbackException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * JUnit‑4 test suite for {@link ListAppender}.
 *
 * The tests cover:
 * <ul>
 *   <li>initial state of a freshly created appender</li>
 *   <li>life‑cycle handling (start / stop / isStarted)</li>
 *   <li>name handling (setName / getName)</li>
 *   <li>the {@code doAppend} delegation to {@code append}</li>
 *   <li>multiple appends and the public {@code list} field</li>
 *   <li>the {@code toString} contract (must not throw)</li>
 * </ul>
 *
 * Only public APIs that appear in the supplied source code or in the
 * documented dependency signatures are used – no additional Logback classes
 * are referenced and no mocking framework is employed.
 */
public class ListAppenderTest {

    /**
     * Verify that a newly instantiated ListAppender has the expected default state:
     * <ul>
     *   <li>the internal list is empty</li>
     *   <li>the appender is not started</li>
     *   <li>the name is {@code null}</li>
     * </ul>
     */
    @Test
    public void testInitialState() {
        ListAppender<String> appender = new ListAppender<>();

        // The backing list is public and should be empty initially.
        assertTrue("list should be empty on construction", appender.list.isEmpty());

        // Life‑cycle state.
        assertFalse("appender should not be started before start()", appender.isStarted());

        // Name handling.
        assertNull("name should be null before it is set", appender.getName());
    }

    /**
     * The {@code start()} method must put the appender into the started state,
     * and {@code stop()} must revert it.
     */
    @Test
    public void testStartStopLifecycle() {
        ListAppender<Integer> appender = new ListAppender<>();

        // Initially not started.
        assertFalse(appender.isStarted());

        // After start it must be started.
        appender.start();
        assertTrue(appender.isStarted());

        // After stop it must be not started.
        appender.stop();
        assertFalse(appender.isStarted());
    }

    /**
     * Verify that {@code setName()} and {@code getName()} work as a simple
     * property pair.
     */
    @Test
    public void testNameProperty() {
        ListAppender<Object> appender = new ListAppender<>();

        // Default name is null.
        assertNull(appender.getName());

        // Set a name and read it back.
        String expectedName = "myListAppender";
        appender.setName(expectedName);
        assertEquals(expectedName, appender.getName());

        // Changing the name again works as well.
        String otherName = "otherName";
        appender.setName(otherName);
        assertEquals(otherName, appender.getName());
    }

    /**
     * The core behaviour of {@code ListAppender} is that {@code doAppend}
     * delegates to {@code append}, which stores the event in the public list.
     * This test exercises that contract.
     */
    @Test
    public void testDoAppendAddsToList() {
        ListAppender<String> appender = new ListAppender<>();

        // The appender must be started for a typical Logback appender to accept events.
        // If the implementation silently discards events when stopped, the test would
        // still be valid because we start it explicitly.
        appender.start();
        assertTrue(appender.isStarted());

        String first = "first event";
        String second = "second event";

        // Append first event.
        appender.doAppend(first);
        assertEquals(1, appender.list.size());
        assertEquals(first, appender.list.get(0));

        // Append second event.
        appender.doAppend(second);
        assertEquals(2, appender.list.size());
        assertEquals(second, appender.list.get(1));
    }

    /**
     * Verify that the public {@code list} field is a mutable collection that
     * reflects all events appended via {@code doAppend} and also that external
     * modifications are reflected inside the appender (because the list is
     * exposed directly).
     */
    @Test
    public void testListMutability() {
        ListAppender<Integer> appender = new ListAppender<>();
        appender.start();

        // Append some numbers.
        appender.doAppend(10);
        appender.doAppend(20);
        appender.doAppend(30);

        // The list should contain exactly those three numbers in order.
        assertThat(appender.list, Matchers.contains(10, 20, 30));

        // Remove the middle element directly via the public list.
        appender.list.remove(Integer.valueOf(20));
        assertThat(appender.list, Matchers.contains(10, 30));

        // Add a new element directly.
        appender.list.add(40);
        assertThat(appender.list, Matchers.contains(10, 30, 40));
    }

    /**
     * {@code toString()} must not throw an exception and should return a
     * non‑null string. The concrete format is not defined by the contract,
     * therefore we only assert basic properties.
     */
    @Test
    public void testToStringIsNonNull() {
        ListAppender<Object> appender = new ListAppender<>();
        String description = appender.toString();

        assertNotNull("toString() must not return null", description);
        // The description should contain the simple class name at a minimum.
        assertTrue("toString() should contain class name",
                description.contains(ListAppender.class.getSimpleName()));
    }

    /**
     * Ensure that calling {@code doAppend} when the appender is not started
     * does not add the event to the list.  This behaviour matches the typical
     * Logback contract: an appender that is not started must ignore events.
     */
    @Test
    public void testDoAppendWhenNotStarted() {
        ListAppender<String> appender = new ListAppender<>();

        // Appender is deliberately left stopped.
        assertFalse(appender.isStarted());

        // Attempt to append an event.
        appender.doAppend("event while stopped");

        // The list must remain empty because the appender is not started.
        assertTrue("list must stay empty when appender is not started", appender.list.isEmpty());
    }

    /**
     * The {@code getCopyOfAttachedFiltersList()} method should return an
     * independent list (modifications to the returned list must not affect the
     * internal filter collection).  Because we cannot create a concrete
     * {@code Filter} implementation without pulling in extra Logback classes,
     * this test focuses on the copy‑semantics of the returned list.
     */
    @Test
    public void testFilterListCopySemantics() {
        ListAppender<String> appender = new ListAppender<>();
        appender.start();

        // Initially the filter list is empty.
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());

        // The returned list must be a copy – modifying it should not affect the appender.
        java.util.List<Filter<String>> copy = appender.getCopyOfAttachedFiltersList();
        copy.add(new DummyFilter<>());
        assertTrue("original filter list must stay unchanged after modifying the copy",
                appender.getCopyOfAttachedFiltersList().isEmpty());
    }

    /**
     * A minimal concrete {@code Filter} implementation used only for the
     * {@code testFilterListCopySemantics} test.  It simply accepts every event.
     *
     * @param <E> the type of event
     */
    private static class DummyFilter<E> extends Filter<E> {
        @Override
        public FilterReply decide(E event) {
            return FilterReply.NEUTRAL;
        }
    }
}
