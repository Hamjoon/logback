package ch.qos.logback.core.testUtil;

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
 * Comprehensive JUnit‑4 test suite for {@link NPEAppender}.
 *
 * <p>The suite covers:
 * <ul>
 *   <li>Public API inherited from {@link AppenderBase} (name handling, lifecycle, {@code doAppend})</li>
 *   <li>Normal usage – the appender is started and {@code doAppend} is invoked.</li>
 *   <li>Edge cases – {@code null} events, invoking {@code doAppend} before the appender is started.</li>
 *   <li>Verification that the overridden {@code append} method always throws {@link NullPointerException}.</li>
 * </ul>
 *
 * <p>Only classes, constructors and methods that appear in the supplied source or in the
 * listed dependency signatures are used – no additional mocking or subclassing of library
 * types is performed.</p>
 */
public class NPEAppenderTest {

    /**
     * Helper method to create a fresh {@link NPEAppender} instance.
     *
     * @param <E> the event type
     * @return a new, not‑started {@code NPEAppender}
     */
    private <E> NPEAppender<E> newAppender() {
        return new NPEAppender<E>();
    }

    // -------------------------------------------------------------------------
    // 1. Basic lifecycle tests (start / stop / isStarted)
    // -------------------------------------------------------------------------

    @Test
    public void testLifecycleStartStop() {
        NPEAppender<String> appender = newAppender();

        // initially not started
        assertFalse("Appender should not be started initially", appender.isStarted());

        // start -> should be started
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // stop -> should not be started
        appender.stop();
        assertFalse("Appender should not be started after stop()", appender.isStarted());
    }

    // -------------------------------------------------------------------------
    // 2. Name handling (setName / getName)
    // -------------------------------------------------------------------------

    @Test
    public void testSetAndGetName() {
        NPEAppender<Integer> appender = newAppender();

        String name = "myNPEAppender";
        appender.setName(name);
        assertEquals("Appender name must be the one that was set", name, appender.getName());

        // Change the name and verify again
        String newName = "anotherName";
        appender.setName(newName);
        assertEquals("Appender name must reflect the latest setName call", newName, appender.getName());
    }

    // -------------------------------------------------------------------------
    // 3. toString() should never throw and must contain the class name
    // -------------------------------------------------------------------------

    @Test
    public void testToStringDoesNotThrow() {
        NPEAppender<Object> appender = newAppender();
        String s = appender.toString();
        assertNotNull("toString() must not return null", s);
        assertThat("toString() should contain the simple class name", s, Matchers.containsString("NPEAppender"));
    }

    // -------------------------------------------------------------------------
    // 4. Normal usage – start the appender and invoke doAppend()
    //    The overridden append() always throws NullPointerException.
    // -------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testDoAppendThrowsNPEWhenStarted() {
        NPEAppender<String> appender = newAppender();
        appender.start();               // put the appender into the started state
        appender.doAppend("anyEvent");  // should delegate to append() → NPE
    }

    // -------------------------------------------------------------------------
    // 5. Edge case – passing a null event object
    // -------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testDoAppendWithNullEventThrowsNPE() {
        NPEAppender<Object> appender = newAppender();
        appender.start();
        appender.doAppend(null); // append() ignores the argument and throws NPE
    }

    // -------------------------------------------------------------------------
    // 6. Edge case – invoking doAppend() before the appender is started.
    //    According to AppenderBase contract, doAppend() should silently ignore
    //    the call when the appender is not started, therefore no NPE is expected.
    // -------------------------------------------------------------------------

    @Test
    public void testDoAppendWhenNotStartedDoesNotThrow() {
        NPEAppender<String> appender = newAppender();

        // Appender is *not* started here.
        try {
            appender.doAppend("event");
        } catch (NullPointerException npe) {
            fail("doAppend() should not invoke append() when the appender is not started; NPE was thrown");
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }

        // Also verify that calling with null does not throw in the not‑started state.
        try {
            appender.doAppend(null);
        } catch (NullPointerException npe) {
            fail("doAppend() with null should also be ignored when not started");
        }
    }

    // -------------------------------------------------------------------------
    // 7. Verify filter‑related API does not interfere with the NPE behaviour.
    //    We use a minimal concrete Filter implementation that always returns
    //    {@link FilterReply#NEUTRAL}. The presence of a filter must not prevent
    //    the NullPointerException from being thrown when the appender is started.
    // -------------------------------------------------------------------------

    private static class NeutralFilter<E> extends Filter<E> {
        @Override
        public FilterReply decide(E event) {
            return FilterReply.NEUTRAL;
        }
    }

    @Test(expected = NullPointerException.class)
    public void testDoAppendWithFilterStillThrowsNPE() {
        NPEAppender<String> appender = newAppender();
        appender.addFilter(new NeutralFilter<String>());
        appender.start();
        appender.doAppend("test");
    }

    // -------------------------------------------------------------------------
    // 8. Confirm that the attached filter list reflects additions.
    // -------------------------------------------------------------------------

    @Test
    public void testFilterListManagement() {
        NPEAppender<Integer> appender = newAppender();

        // Initially the list should be empty
        assertTrue("Filter list must be empty initially", appender.getCopyOfAttachedFiltersList().isEmpty());

        // Add a filter and verify the list size
        NeutralFilter<Integer> filter = new NeutralFilter<Integer>();
        appender.addFilter(filter);
        assertEquals("Filter list size must be 1 after adding a filter",
                     1, appender.getCopyOfAttachedFiltersList().size());

        // Clear filters and verify the list is empty again
        appender.clearAllFilters();
        assertTrue("Filter list must be empty after clearAllFilters()", appender.getCopyOfAttachedFiltersList().isEmpty());
    }
}
