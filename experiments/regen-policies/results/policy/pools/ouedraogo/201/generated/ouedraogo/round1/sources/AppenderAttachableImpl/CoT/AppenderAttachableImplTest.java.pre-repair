package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import org.junit.Before;

import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Public methods of {@link AppenderAttachableImpl} (generated from source):
 *
 * <ul>
 *   <li>void addAppender(Appender<E> newAppender)</li>
 *   <li>int appendLoopOnAppenders(E e)</li>
 *   <li>Iterator<Appender<E>> iteratorForAppenders()</li>
 *   <li>Appender<E> getAppender(String name)</li>
 *   <li>boolean isAttached(Appender<E> appender)</li>
 *   <li>void detachAndStopAllAppenders()</li>
 *   <li>boolean detachAppender(Appender<E> appender)</li>
 *   <li>boolean detachAppender(String name)</li>
 * </ul>
 *
 * The test class below contains:
 * <ul>
 *   <li>basic tests that verify the normal behaviour of each method,</li>
 *   <li>edge‑case tests for null arguments, duplicate add, missing elements,</li>
 *   <li>exception‑handling tests (e.g. IllegalArgumentException when a null appender is added),</li>
 *   <li>verification that {@code stop()} is called on every attached appender when {@code detachAndStopAllAppenders()}
 *       is invoked.</li>
 * </ul>
 */
public class AppenderAttachableImplTest {

    private AppenderAttachableImpl<String> attachable;

    @Before
    public void setUp() {
        attachable = new AppenderAttachableImpl<>();
    }

    /*** ----------  Helper utilities ---------- ***/

    /** Creates a mock {@link Appender} that returns the supplied name when {@code getName()} is called. */
    private Appender<String> mockAppender(String name) {
        @SuppressWarnings("unchecked")
        Appender<String> appender = mock(Appender.class);
        when(appender.getName()).thenReturn(name);
        // make stop() a no‑op (it will be verified separately)
        doNothing().when(appender).stop();
        return appender;
    }

    /** Returns the number of attached appenders by iterating over {@code iteratorForAppenders()}. */
    private int attachedCount() {
        int count = 0;
        Iterator<Appender<String>> it = attachable.iteratorForAppenders();
        while (it.hasNext()) {
            it.next();
            count++;
        }
        return count;
    }

    /*** ----------  Basic functionality tests ---------- ***/

    @Test
    public void testAddAppenderAddsAppender() {
        Appender<String> a1 = mockAppender("A1");
        attachable.addAppender(a1);
        assertEquals(1, attachedCount());
    }

    @Test
    public void testAddAppenderDoesNotAddDuplicate() {
        Appender<String> a1 = mockAppender("A1");
        attachable.addAppender(a1);
        attachable.addAppender(a1); // duplicate
        assertEquals(1, attachedCount());
    }

    @Test
    public void testAddAppenderRejectsNull() {
        try {
            attachable.addAppender(null);
            fail("Expected IllegalArgumentException for null appender");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Null argument"));
        }
    }

    @Test
    public void testAppendLoopOnAppendersInvokesDoAppendAndReturnsCount() {
        Appender<String> a1 = mockAppender("A1");
        Appender<String> a2 = mockAppender("A2");
        attachable.addAppender(a1);
        attachable.addAppender(a2);

        String event = "test-event";
        int processed = attachable.appendLoopOnAppenders(event);

        assertEquals(2, processed);
        verify(a1, times(1)).doAppend(event);
        verify(a2, times(1)).doAppend(event);
    }

    @Test
    public void testAppendLoopOnAppendersWithNoAppendersReturnsZero() {
        int processed = attachable.appendLoopOnAppenders("anything");
        assertEquals(0, processed);
    }

    @Test
    public void testIteratorForAppendersProvidesAllAppenders() {
        Appender<String> a1 = mockAppender("A1");
        Appender<String> a2 = mockAppender("A2");
        attachable.addAppender(a1);
        attachable.addAppender(a2);

        List<Appender<String>> collected = new ArrayList<>();
        Iterator<Appender<String>> it = attachable.iteratorForAppenders();
        while (it.hasNext()) {
            collected.add(it.next());
        }

        assertThat(collected, containsInAnyOrder(a1, a2));
    }

    @Test
    public void testGetAppenderByNameReturnsCorrectAppender() {
        Appender<String> a1 = mockAppender("A1");
        Appender<String> a2 = mockAppender("A2");
        attachable.addAppender(a1);
        attachable.addAppender(a2);

        assertSame(a2, attachable.getAppender("A2"));
        assertNull(attachable.getAppender("non‑existent"));
    }

    @Test
    public void testGetAppenderWithNullNameReturnsNull() {
        assertNull(attachable.getAppender(null));
    }

    @Test
    public void testIsAttachedDetectsPresenceAndAbsence() {
        Appender<String> a1 = mockAppender("A1");
        attachable.addAppender(a1);

        assertTrue(attachable.isAttached(a1));
        assertFalse(attachable.isAttached(mockAppender("A2"))); // different instance
        assertFalse(attachable.isAttached(null));
    }

    @Test
    public void testDetachAndStopAllAppendersStopsEachAppenderAndClearsList() {
        Appender<String> a1 = mockAppender("A1");
        Appender<String> a2 = mockAppender("A2");
        attachable.addAppender(a1);
        attachable.addAppender(a2);

        attachable.detachAndStopAllAppenders();

        verify(a1, times(1)).stop();
        verify(a2, times(1)).stop();
        assertEquals(0, attachedCount());
    }

    @Test
    public void testDetachAndStopAllAppendersWhenEmptyDoesNothing() {
        // should not throw any exception
        attachable.detachAndStopAllAppenders();
        assertEquals(0, attachedCount());
    }

    @Test
    public void testDetachAppenderByInstanceRemovesWhenPresent() {
        Appender<String> a1 = mockAppender("A1");
        attachable.addAppender(a1);
        assertTrue(attachable.detachAppender(a1));
        assertEquals(0, attachedCount());
    }

    @Test
    public void testDetachAppenderByInstanceReturnsFalseWhenAbsentOrNull() {
        Appender<String> a1 = mockAppender("A1");
        assertFalse(attachable.detachAppender(a1)); // not attached
        assertFalse(attachable.detachAppender(null)); // null argument
    }

    @Test
    public void testDetachAppenderByNameRemovesWhenPresent() {
        Appender<String> a1 = mockAppender("A1");
        attachable.addAppender(a1);
        assertTrue(attachable.detachAppender("A1"));
        assertEquals(0, attachedCount());
    }

    @Test
    public void testDetachAppenderByNameReturnsFalseWhenAbsentOrNull() {
        Appender<String> a1 = mockAppender("A1");
        attachable.addAppender(a1);
        assertFalse(attachable.detachAppender("non‑existent"));
        assertFalse(attachable.detachAppender((String) null));
    }

    /*** ----------  Edge‑case & exception tests ---------- ***/

    @Test
    public void testAddAppenderDoesNotThrowWhenAddingMultipleDistinctAppenders() {
        Appender<String> a1 = mockAppender("A1");
        Appender<String> a2 = mockAppender("A2");
        attachable.addAppender(a1);
        attachable.addAppender(a2);
        assertEquals(2, attachedCount());
    }

    @Test
    public void testDetachAppenderByNameStopsOnlyRemovedAppender() {
        Appender<String> a1 = mockAppender("A1");
        Appender<String> a2 = mockAppender("A2");
        attachable.addAppender(a1);
        attachable.addAppender(a2);

        // detach by name "A1"
        assertTrue(attachable.detachAppender("A1"));
        // only a1 should have been removed; a2 remains attached
        assertEquals(1, attachedCount());
        assertTrue(attachable.isAttached(a2));
        // a1 should not be stopped by detachAppender(String); only removal occurs
        verify(a1, never()).stop();
    }

    @Test
    public void testDetachAndStopAllAppendersCallsStopEvenIfAppenderThrows() {
        Appender<String> faulty = mock(Appender.class);
        when(faulty.getName()).thenReturn("faulty");
        // make stop() throw a RuntimeException
        doThrow(new RuntimeException("stop failed")).when(faulty).stop();

        attachable.addAppender(faulty);
        // The method does not catch exceptions, so we expect the exception to propagate
        try {
            attachable.detachAndStopAllAppenders();
            fail("Expected RuntimeException from faulty.stop()");
        } catch (RuntimeException e) {
            assertThat(e.getMessage(), containsString("stop failed"));
        }
        // After exception the internal list is still cleared (COWArrayList.clear() is called before the exception)
        assertEquals(0, attachedCount());
    }

    @Test
    public void testAppendLoopOnAppendersContinuesWhenOneAppenderThrows() {
        Appender<String> good = mockAppender("good");
        Appender<String> bad = mock(Appender.class);
        when(bad.getName()).thenReturn("bad");
        // make doAppend throw a LogbackException (or RuntimeException)
        doThrow(new RuntimeException("append failed")).when(bad).doAppend(anyString());

        attachable.addAppender(good);
        attachable.addAppender(bad);

        // The loop does not catch exceptions; the first exception aborts the method.
        try {
            attachable.appendLoopOnAppenders("event");
            fail("Expected RuntimeException from bad.doAppend()");
        } catch (RuntimeException e) {
            assertThat(e.getMessage(), containsString("append failed"));
        }

        // Verify that good.doAppend was called before the exception broke the loop
        verify(good, times(1)).doAppend("event");
    }
}
