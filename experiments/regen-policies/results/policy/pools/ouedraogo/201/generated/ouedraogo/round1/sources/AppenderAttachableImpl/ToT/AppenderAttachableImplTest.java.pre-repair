package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import org.junit.Before;
import org.mockito.InOrder;

import java.util.Iterator;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class AppenderAttachableImplTest {

    private AppenderAttachableImpl<String> attachable;

    @Before
    public void setUp() {
        attachable = new AppenderAttachableImpl<>();
    }

    /*** addAppender ***/
    @Test(expected = IllegalArgumentException.class)
    public void addAppender_ShouldThrow_WhenNull() {
        attachable.addAppender(null);
    }

    @Test
    public void addAppender_ShouldAddOnlyOnce_WhenSameAppenderAddedTwice() {
        @SuppressWarnings("unchecked")
        Appender<String> appender = mock(Appender.class);
        attachable.addAppender(appender);
        attachable.addAppender(appender); // second add – should be ignored

        Iterator<Appender<String>> it = attachable.iteratorForAppenders();
        assertTrue(it.hasNext());
        assertSame(appender, it.next());
        assertFalse(it.hasNext()); // only one instance present
    }

    /*** appendLoopOnAppenders ***/
    @Test
    public void appendLoopOnAppenders_ShouldReturnZero_WhenNoAppender() {
        int count = attachable.appendLoopOnAppenders("event");
        assertEquals(0, count);
    }

    @Test
    public void appendLoopOnAppenders_ShouldInvokeDoAppend_OnAllAppenders() {
        @SuppressWarnings("unchecked")
        Appender<String> a1 = mock(Appender.class);
        Appender<String> a2 = mock(Appender.class);
        attachable.addAppender(a1);
        attachable.addAppender(a2);

        String event = "myEvent";
        int count = attachable.appendLoopOnAppenders(event);
        assertEquals(2, count);

        // verify order and that each appender received exactly one call
        InOrder inOrder = inOrder(a1, a2);
        inOrder.verify(a1).doAppend(event);
        inOrder.verify(a2).doAppend(event);
        verifyNoMoreInteractions(a1, a2);
    }

    /*** iteratorForAppenders ***/
    @Test
    public void iteratorForAppenders_ShouldIterateInInsertionOrder() {
        @SuppressWarnings("unchecked")
        Appender<String> a1 = mock(Appender.class);
        Appender<String> a2 = mock(Appender.class);
        attachable.addAppender(a1);
        attachable.addAppender(a2);

        Iterator<Appender<String>> it = attachable.iteratorForAppenders();
        assertTrue(it.hasNext());
        assertSame(a1, it.next());
        assertTrue(it.hasNext());
        assertSame(a2, it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void iteratorForAppenders_ShouldBeEmpty_WhenNoAppender() {
        Iterator<Appender<String>> it = attachable.iteratorForAppenders();
        assertFalse(it.hasNext());
    }

    /*** getAppender ***/
    @Test
    public void getAppender_ShouldReturnNull_WhenNameIsNull() {
        assertNull(attachable.getAppender(null));
    }

    @Test
    public void getAppender_ShouldReturnNull_WhenNotFound() {
        @SuppressWarnings("unchecked")
        Appender<String> a = mock(Appender.class);
        when(a.getName()).thenReturn("app1");
        attachable.addAppender(a);

        assertNull(attachable.getAppender("unknown"));
    }

    @Test
    public void getAppender_ShouldReturnAppender_WhenNameMatches() {
        @SuppressWarnings("unchecked")
        Appender<String> a = mock(Appender.class);
        when(a.getName()).thenReturn("myAppender");
        attachable.addAppender(a);

        Appender<String> result = attachable.getAppender("myAppender");
        assertSame(a, result);
    }

    /*** isAttached ***/
    @Test
    public void isAttached_ShouldReturnFalse_WhenArgumentIsNull() {
        assertFalse(attachable.isAttached(null));
    }

    @Test
    public void isAttached_ShouldReturnFalse_WhenAppenderNotPresent() {
        @SuppressWarnings("unchecked")
        Appender<String> a = mock(Appender.class);
        assertFalse(attachable.isAttached(a));
    }

    @Test
    public void isAttached_ShouldReturnTrue_WhenAppenderIsPresent() {
        @SuppressWarnings("unchecked")
        Appender<String> a = mock(Appender.class);
        attachable.addAppender(a);
        assertTrue(attachable.isAttached(a));
    }

    /*** detachAndStopAllAppenders ***/
    @Test
    public void detachAndStopAllAppenders_ShouldStopEachAppenderAndClearList() {
        @SuppressWarnings("unchecked")
        Appender<String> a1 = mock(Appender.class);
        Appender<String> a2 = mock(Appender.class);
        attachable.addAppender(a1);
        attachable.addAppender(a2);

        attachable.detachAndStopAllAppenders();

        // verify stop called on each
        verify(a1).stop();
        verify(a2).stop();

        // after detach, iterator should be empty
        assertFalse(attachable.iteratorForAppenders().hasNext());
    }

    /*** detachAppender(Appender) ***/
    @Test
    public void detachAppender_ByInstance_ShouldReturnFalse_WhenNull() {
        assertFalse(attachable.detachAppender((Appender<String>) null));
    }

    @Test
    public void detachAppender_ByInstance_ShouldReturnFalse_WhenNotAttached() {
        @SuppressWarnings("unchecked")
        Appender<String> a = mock(Appender.class);
        assertFalse(attachable.detachAppender(a));
    }

    @Test
    public void detachAppender_ByInstance_ShouldReturnTrue_AndRemove_WhenAttached() {
        @SuppressWarnings("unchecked")
        Appender<String> a = mock(Appender.class);
        attachable.addAppender(a);
        assertTrue(attachable.detachAppender(a));

        // verify it is no longer attached
        assertFalse(attachable.isAttached(a));
        assertFalse(attachable.iteratorForAppenders().hasNext());
    }

    /*** detachAppender(String) ***/
    @Test
    public void detachAppender_ByName_ShouldReturnFalse_WhenNullName() {
        assertFalse(attachable.detachAppender((String) null));
    }

    @Test
    public void detachAppender_ByName_ShouldReturnFalse_WhenNameNotFound() {
        @SuppressWarnings("unchecked")
        Appender<String> a = mock(Appender.class);
        when(a.getName()).thenReturn("app1");
        attachable.addAppender(a);
        assertFalse(attachable.detachAppender("nonExisting"));
        // ensure original appender still present
        assertTrue(attachable.isAttached(a));
    }

    @Test
    public void detachAppender_ByName_ShouldReturnTrue_AndRemove_WhenFound() {
        @SuppressWarnings("unchecked")
        Appender<String> a = mock(Appender.class);
        when(a.getName()).thenReturn("target");
        attachable.addAppender(a);
        assertTrue(attachable.detachAppender("target"));

        // verify removal
        assertFalse(attachable.isAttached(a));
        assertFalse(attachable.iteratorForAppenders().hasNext());
    }

    /*** Comprehensive scenario combining multiple operations ***/
    @Test
    public void combinedOperations_ShouldMaintainConsistentState() {
        @SuppressWarnings("unchecked")
        Appender<String> a1 = mock(Appender.class);
        Appender<String> a2 = mock(Appender.class);
        when(a1.getName()).thenReturn("A1");
        when(a2.getName()).thenReturn("A2");

        // add both
        attachable.addAppender(a1);
        attachable.addAppender(a2);
        assertTrue(attachable.isAttached(a1));
        assertTrue(attachable.isAttached(a2));
        assertEquals(2, attachable.appendLoopOnAppenders("event"));

        // detach by name
        assertTrue(attachable.detachAppender("A1"));
        assertFalse(attachable.isAttached(a1));
        assertTrue(attachable.isAttached(a2));

        // detach remaining by instance
        assertTrue(attachable.detachAppender(a2));
        assertFalse(attachable.isAttached(a2));

        // finally, ensure stop is not called inadvertently
        verify(a1, never()).stop();
        verify(a2, never()).stop();

        // now call detachAndStopAllAppenders on an empty list – should be harmless
        attachable.detachAndStopAllAppenders(); // no exception
    }
}
