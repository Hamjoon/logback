package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Unit tests for {@link ListAppender}.
 *
 * The tests cover:
 * <ul>
 *   <li>initial state of a newly created appender</li>
 *   <li>the LifeCycle contract (start / stop / isStarted)</li>
 *   <li>name handling (setName / getName)</li>
 *   <li>the core {@code doAppend} behaviour – elements are stored in {@code list}</li>
 *   <li>that {@code doAppend} is ignored when the appender is not started</li>
 * </ul>
 *
 * Only the public API that is visible from the supplied source code and its
 * declared dependencies is used – no mocking or subclassing of library
 * abstract classes or interfaces.
 */
public class ListAppenderTest {

    /**
     * Verify that a freshly constructed ListAppender has an empty list,
     * is not started and has no name.
     */
    @Test
    public void testInitialState() {
        ListAppender<String> appender = new ListAppender<>();

        // the public list field must be empty
        assertTrue("list should be empty on construction", appender.list.isEmpty());

        // LifeCycle state
        assertFalse("appender should not be started initially", appender.isStarted());

        // name is null by default
        assertNull("name should be null before setName is called", appender.getName());
    }

    /**
     * Exercise the LifeCycle methods {@code start()}, {@code stop()} and
     * {@code isStarted()}.
     */
    @Test
    public void testStartStopLifecycle() {
        ListAppender<String> appender = new ListAppender<>();

        // start the appender
        appender.start();
        assertTrue("appender should be started after start()", appender.isStarted());

        // stop the appender
        appender.stop();
        assertFalse("appender should not be started after stop()", appender.isStarted());
    }

    /**
     * Verify that {@code setName} and {@code getName} work as expected.
     */
    @Test
    public void testNameHandling() {
        ListAppender<String> appender = new ListAppender<>();

        String expectedName = "myListAppender";
        appender.setName(expectedName);
        assertEquals("getName should return the name set via setName", expectedName, appender.getName());
    }

    /**
     * When the appender is started, {@code doAppend} must delegate to the
     * protected {@code append} method which adds the event to the public list.
     */
    @Test
    public void testDoAppendAddsElementsWhenStarted() {
        ListAppender<String> appender = new ListAppender<>();

        // start the appender so that doAppend is active
        appender.start();
        assertTrue(appender.isStarted());

        // append a few distinct events
        appender.doAppend("first");
        appender.doAppend("second");
        appender.doAppend("third");

        // verify order and contents
        List<String> recorded = appender.list;
        assertEquals("list should contain exactly three elements", 3, recorded.size());
        assertEquals("first element should be 'first'", "first", recorded.get(0));
        assertEquals("second element should be 'second'", "second", recorded.get(1));
        assertEquals("third element should be 'third'", "third", recorded.get(2));
    }

    /**
     * If the appender is not started, {@code doAppend} must not add the event
     * to the list. This behaviour follows the contract of {@link AppenderBase#doAppend(Object)}.
     */
    @Test
    public void testDoAppendIgnoredWhenNotStarted() {
        ListAppender<String> appender = new ListAppender<>();

        // Ensure the appender is in the stopped state
        assertFalse("precondition: appender must be stopped", appender.isStarted());

        // Attempt to append an event
        appender.doAppend("shouldBeIgnored");

        // The public list must remain empty
        assertTrue("list must stay empty when doAppend is called while stopped", appender.list.isEmpty());
    }

    /**
     * A combined scenario: start → append → stop → append → start → append.
     * This confirms that the appender respects its lifecycle across multiple
     * start/stop cycles.
     */
    @Test
    public void testLifecycleMultipleCycles() {
        ListAppender<Integer> appender = new ListAppender<>();

        // First cycle: start and append
        appender.start();
        appender.doAppend(1);
        appender.doAppend(2);
        appender.stop();

        // Second cycle: stopped – append should be ignored
        appender.doAppend(3);
        assertEquals("Only two elements should be recorded after first stop", 2, appender.list.size());

        // Third cycle: start again and append
        appender.start();
        appender.doAppend(4);
        assertEquals("Three elements should be recorded after second start", 3, appender.list.size());

        // Verify the exact sequence
        assertEquals(Integer.valueOf(1), appender.list.get(0));
        assertEquals(Integer.valueOf(2), appender.list.get(1));
        assertEquals(Integer.valueOf(4), appender.list.get(2));
    }
}
