package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.LogbackException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link ListAppender}.
 *
 * The tests verify:
 * <ul>
 *   <li>Initial state of a newly created appender.</li>
 *   <li>Lifecycle handling (start / stop) and its impact on {@code doAppend}.</li>
 *   <li>Correct handling of {@code null} events.</li>
 *   <li>Preservation of element order.</li>
 *   <li>Public {@code list} field behaviour (direct manipulation).</li>
 *   <li>Name handling via {@code setName}/{@code getName}.</li>
 *   <li>Idempotence of {@code start()} and {@code stop()}.</li>
 * </ul>
 *
 * No external mocking frameworks are used; only real objects from the
 * public API are instantiated.
 */
public class ListAppenderTest {

    @Test
    public void testInitialState() {
        ListAppender<String> appender = new ListAppender<>();

        // The appender is not started immediately.
        assertFalse("Appender should not be started after construction", appender.isStarted());

        // The internal list must be non‑null and empty.
        assertNotNull("Internal list must be instantiated", appender.list);
        assertTrue("Internal list must be empty initially", appender.list.isEmpty());

        // Name is null by default.
        assertNull("Appender name should be null before being set", appender.getName());
    }

    @Test
    public void testStartAndStopLifecycle() {
        ListAppender<Integer> appender = new ListAppender<>();

        // Starting the appender should set the started flag.
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Starting again must not change the state (idempotent).
        appender.start();
        assertTrue("Appender should remain started after second start()", appender.isStarted());

        // Stopping the appender clears the started flag.
        appender.stop();
        assertFalse("Appender should be stopped after stop()", appender.isStarted());

        // Stopping again must keep it stopped (idempotent).
        appender.stop();
        assertFalse("Appender should remain stopped after second stop()", appender.isStarted());
    }

    @Test
    public void testDoAppendWhenStarted() {
        ListAppender<String> appender = new ListAppender<>();
        appender.start();

        appender.doAppend("first");
        appender.doAppend("second");
        appender.doAppend(null); // explicit null event

        List<String> captured = appender.list;
        assertEquals("List should contain three elements after three appends", 3, captured.size());
        assertEquals("first", captured.get(0));
        assertEquals("second", captured.get(1));
        assertNull("Third element should be the null event", captured.get(2));
    }

    @Test
    public void testDoAppendWhenNotStarted() {
        ListAppender<String> appender = new ListAppender<>();

        // Append attempts before the appender is started must be ignored.
        appender.doAppend("ignored");
        appender.doAppend(null);
        assertTrue("List must stay empty when appender is not started", appender.list.isEmpty());

        // After starting, events are recorded.
        appender.start();
        appender.doAppend("accepted");
        assertEquals(1, appender.list.size());
        assertEquals("accepted", appender.list.get(0));

        // After stopping, further appends are ignored again.
        appender.stop();
        appender.doAppend("laterIgnored");
        assertEquals("List size must stay unchanged after stop()", 1, appender.list.size());
    }

    @Test
    public void testDirectListManipulation() {
        ListAppender<String> appender = new ListAppender<>();
        appender.start();

        // Directly add an element to the public list.
        appender.list.add("direct");
        assertEquals(1, appender.list.size());
        assertEquals("direct", appender.list.get(0));

        // Subsequent doAppend calls must preserve order.
        appender.doAppend("viaAppender");
        assertEquals(2, appender.list.size());
        assertEquals("direct", appender.list.get(0));
        assertEquals("viaAppender", appender.list.get(1));
    }

    @Test
    public void testNameProperty() {
        ListAppender<Object> appender = new ListAppender<>();

        // Default name is null.
        assertNull(appender.getName());

        // Set a name and verify getter.
        String expectedName = "myListAppender";
        appender.setName(expectedName);
        assertEquals(expectedName, appender.getName());

        // Changing the name works as well.
        String newName = "anotherName";
        appender.setName(newName);
        assertEquals(newName, appender.getName());
    }

    @Test
    public void testFilterRelatedMethodsDoNotAffectAppendBehaviour() {
        // ListAppender does not override any filter handling; we only verify that
        // the inherited methods are callable and do not throw.
        ListAppender<String> appender = new ListAppender<>();
        appender.start();

        // The filter list should be initially empty.
        assertTrue("Initially there should be no attached filters", appender.getCopyOfAttachedFiltersList().isEmpty());

        // Adding a dummy filter (no-op implementation) should be allowed.
        Filter<String> dummyFilter = new Filter<String>() {
            @Override
            public FilterReply decide(Object event) {
                return FilterReply.NEUTRAL;
            }
        };
        appender.addFilter(dummyFilter);
        assertEquals(1, appender.getCopyOfAttachedFiltersList().size());

        // Clear filters and verify.
        appender.clearAllFilters();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty());

        // The presence of filters does not change the basic list‑appending behaviour.
        appender.doAppend("test");
        assertEquals(1, appender.list.size());
        assertEquals("test", appender.list.get(0));
    }

    @Test
    public void testToStringContainsClassNameAndName() {
        ListAppender<String> appender = new ListAppender<>();
        appender.setName("myAppender");
        String description = appender.toString();

        assertNotNull("toString must not return null", description);
        assertThat(description, org.hamcrest.Matchers.containsString(ListAppender.class.getSimpleName()));
        assertThat(description, org.hamcrest.Matchers.containsString("myAppender"));
    }
}
