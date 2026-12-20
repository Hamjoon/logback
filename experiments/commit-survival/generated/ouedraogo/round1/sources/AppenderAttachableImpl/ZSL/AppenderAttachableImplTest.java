package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.util.COWArrayList;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.LogbackException;
import org.junit.Test;
import org.junit.Before;
import java.util.Iterator;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link AppenderAttachableImpl}.
 *
 * The tests use real {@link AppenderAttachableImpl} instances and Mockito
 * mocks for {@link Appender} objects.  All public methods are exercised,
 * including edge‑cases such as null arguments and duplicate add operations.
 */
public class AppenderAttachableImplTest {

    private AppenderAttachableImpl<String> attachable;

    @Before
    public void setUp() {
        attachable = new AppenderAttachableImpl<>();
    }

    /* -------------------------------------------------------------
     *  addAppender()
     * ------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void addAppender_nullArgument_throwsException() {
        attachable.addAppender(null);
    }

    @Test
    public void addAppender_addsAppenderOnce_evenIfDuplicate() {
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = mock(Appender.class);
        when(mockAppender.getName()).thenReturn("A1");

        attachable.addAppender(mockAppender);
        attachable.addAppender(mockAppender); // duplicate

        Iterator<Appender<String>> it = attachable.iteratorForAppenders();
        assertTrue(it.hasNext());
        assertSame(mockAppender, it.next());
        assertFalse(it.hasNext()); // only one instance should be present
    }

    /* -------------------------------------------------------------
     *  iteratorForAppenders()
     * ------------------------------------------------------------- */

    @Test
    public void iteratorForAppenders_returnsAllAttachedAppenders() {
        Appender<String> a1 = mock(Appender.class);
        Appender<String> a2 = mock(Appender.class);
        when(a1.getName()).thenReturn("A1");
        when(a2.getName()).thenReturn("A2");

        attachable.addAppender(a1);
        attachable.addAppender(a2);

        Iterator<Appender<String>> it = attachable.iteratorForAppenders();
        assertThat(it, notNullValue());
        assertTrue(it.hasNext());
        assertThat(it.next(), anyOf(is(a1), is(a2)));
        assertTrue(it.hasNext());
        assertThat(it.next(), anyOf(is(a1), is(a2)));
        assertFalse(it.hasNext());
    }

    /* -------------------------------------------------------------
     *  getAppender(String)
     * ------------------------------------------------------------- */

    @Test
    public void getAppender_returnsAppenderWithMatchingName() {
        Appender<String> a1 = mock(Appender.class);
        Appender<String> a2 = mock(Appender.class);
        when(a1.getName()).thenReturn("first");
        when(a2.getName()).thenReturn("second");

        attachable.addAppender(a1);
        attachable.addAppender(a2);

        assertSame(a1, attachable.getAppender("first"));
        assertSame(a2, attachable.getAppender("second"));
    }

    @Test
    public void getAppender_unknownOrNullName_returnsNull() {
        Appender<String> a = mock(Appender.class);
        when(a.getName()).thenReturn("only");
        attachable.addAppender(a);

        assertNull(attachable.getAppender("nonexistent"));
        assertNull(attachable.getAppender(null));
    }

    /* -------------------------------------------------------------
     *  isAttached(Appender)
     * ------------------------------------------------------------- */

    @Test
    public void isAttached_identifiesPresenceCorrectly() {
        Appender<String> a = mock(Appender.class);
        when(a.getName()).thenReturn("app");
        attachable.addAppender(a);

        assertTrue(attachable.isAttached(a));
        assertFalse(attachable.isAttached(mock(Appender.class)));
        assertFalse(attachable.isAttached(null));
    }

    /* -------------------------------------------------------------
     *  appendLoopOnAppenders(E)
     * ------------------------------------------------------------- */

    @Test
    public void appendLoopOnAppenders_callsDoAppendOnAllAppenders_andReturnsCount() {
        Appender<String> a1 = mock(Appender.class);
        Appender<String> a2 = mock(Appender.class);
        when(a1.getName()).thenReturn("A1");
        when(a2.getName()).thenReturn("A2");

        attachable.addAppender(a1);
        attachable.addAppender(a2);

        int count = attachable.appendLoopOnAppenders("event");
        assertEquals(2, count);
        verify(a1, times(1)).doAppend("event");
        verify(a2, times(1)).doAppend("event");
    }

    /* -------------------------------------------------------------
     *  detachAppender(Appender)
     * ------------------------------------------------------------- */

    @Test
    public void detachAppender_byInstance_removesWhenPresent() {
        Appender<String> a = mock(Appender.class);
        when(a.getName()).thenReturn("toRemove");
        attachable.addAppender(a);

        boolean result = attachable.detachAppender(a);
        assertTrue(result);
        assertFalse(attachable.isAttached(a));
        assertNull(attachable.getAppender("toRemove"));
    }

    @Test
    public void detachAppender_byInstance_returnsFalseWhenAbsentOrNull() {
        Appender<String> a = mock(Appender.class);
        when(a.getName()).thenReturn("missing");

        // not added yet
        assertFalse(attachable.detachAppender(a));

        // null argument
        assertFalse(attachable.detachAppender(null));
    }

    /* -------------------------------------------------------------
     *  detachAppender(String)
     * ------------------------------------------------------------- */

    @Test
    public void detachAppender_byName_removesCorrectAppender() {
        Appender<String> a1 = mock(Appender.class);
        Appender<String> a2 = mock(Appender.class);
        when(a1.getName()).thenReturn("first");
        when(a2.getName()).thenReturn("second");

        attachable.addAppender(a1);
        attachable.addAppender(a2);

        boolean removed = attachable.detachAppender("first");
        assertTrue(removed);
        assertFalse(attachable.isAttached(a1));
        assertTrue(attachable.isAttached(a2));
        assertNull(attachable.getAppender("first"));
    }

    @Test
    public void detachAppender_byName_returnsFalseWhenNotFoundOrNull() {
        Appender<String> a = mock(Appender.class);
        when(a.getName()).thenReturn("existing");
        attachable.addAppender(a);

        // name not present
        assertFalse(attachable.detachAppender("unknown"));

        // null name
        assertFalse(attachable.detachAppender(null));
    }

    /* -------------------------------------------------------------
     *  detachAndStopAllAppenders()
     * ------------------------------------------------------------- */

    @Test
    public void detachAndStopAllAppenders_stopsAllAndClearsList() {
        Appender<String> a1 = mock(Appender.class);
        Appender<String> a2 = mock(Appender.class);
        when(a1.getName()).thenReturn("A1");
        when(a2.getName()).thenReturn("A2");

        attachable.addAppender(a1);
        attachable.addAppender(a2);

        attachable.detachAndStopAllAppenders();

        // verify stop() was called on each appender
        verify(a1, times(1)).stop();
        verify(a2, times(1)).stop();

        // after stopping, list must be empty
        assertFalse(attachable.iteratorForAppenders().hasNext());
        assertFalse(attachable.isAttached(a1));
        assertFalse(attachable.isAttached(a2));
    }
}
