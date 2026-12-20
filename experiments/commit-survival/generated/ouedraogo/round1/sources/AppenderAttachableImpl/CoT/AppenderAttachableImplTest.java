package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.LogbackException;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.util.Iterator;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AppenderAttachableImplTest {

    private AppenderAttachableImpl<String> attachable;

    @Before
    public void setUp() {
        attachable = new AppenderAttachableImpl<>();
    }

    @After
    public void tearDown() {
        // ensure no lingering appenders interfere with other tests
        attachable.detachAndStopAllAppenders();
    }

    /** Helper to create a mock Appender with a given name */
    private Appender<String> mockAppender(String name) {
        @SuppressWarnings("unchecked")
        Appender<String> app = Mockito.mock(Appender.class);
        Mockito.when(app.getName()).thenReturn(name);
        return app;
    }

    /* ---------------------------------------------------------------------- */
    /*  Public method signatures (extracted for reference)                  */
    /* ---------------------------------------------------------------------- */
    // void addAppender(Appender<E> newAppender)
    // int appendLoopOnAppenders(E e)
    // Iterator<Appender<E>> iteratorForAppenders()
    // Appender<E> getAppender(String name)
    // boolean isAttached(Appender<E> appender)
    // void detachAndStopAllAppenders()
    // boolean detachAppender(Appender<E> appender)
    // boolean detachAppender(String name)

    /* ---------------------------------------------------------------------- */
    /*  Basic functionality tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAddAppender_NullArgumentThrows() {
        try {
            attachable.addAppender(null);
            fail("Expected IllegalArgumentException for null appender");
        } catch (IllegalArgumentException e) {
            assertEquals("Null argument disallowed", e.getMessage());
        }
    }

    @Test
    public void testAddAppender_DuplicateIsIgnored() {
        Appender<String> a = mockAppender("A");
        attachable.addAppender(a);
        attachable.addAppender(a); // duplicate

        Iterator<Appender<String>> it = attachable.iteratorForAppenders();
        assertTrue(it.hasNext());
        assertSame(a, it.next());
        assertFalse(it.hasNext()); // only one instance
    }

    @Test
    public void testAppendLoopOnAppenders_InvokesDoAppendAndReturnsCount() throws LogbackException {
        Appender<String> a1 = mockAppender("first");
        Appender<String> a2 = mockAppender("second");
        attachable.addAppender(a1);
        attachable.addAppender(a2);

        String event = "test-event";
        int count = attachable.appendLoopOnAppenders(event);

        assertEquals(2, count);
        Mockito.verify(a1).doAppend(event);
        Mockito.verify(a2).doAppend(event);
    }

    @Test
    public void testIteratorForAppenders_Empty() {
        Iterator<Appender<String>> it = attachable.iteratorForAppenders();
        assertNotNull(it);
        assertFalse(it.hasNext());
    }

    @Test
    public void testIteratorForAppenders_NonEmpty() {
        Appender<String> a = mockAppender("only");
        attachable.addAppender(a);
        Iterator<Appender<String>> it = attachable.iteratorForAppenders();
        assertTrue(it.hasNext());
        assertSame(a, it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testGetAppender_ByName() {
        Appender<String> a = mockAppender("myAppender");
        attachable.addAppender(a);

        assertSame(a, attachable.getAppender("myAppender"));
        assertNull(attachable.getAppender("nonExisting"));
        assertNull(attachable.getAppender(null));
    }

    @Test
    public void testIsAttached_VariousScenarios() {
        Appender<String> a = mockAppender("A");
        Appender<String> b = mockAppender("B");
        attachable.addAppender(a);

        assertTrue(attachable.isAttached(a));
        assertFalse(attachable.isAttached(b));
        assertFalse(attachable.isAttached(null));
    }

    @Test
    public void testDetachAppender_ByObject_SuccessAndFailure() {
        Appender<String> a = mockAppender("A");
        attachable.addAppender(a);

        // successful removal
        assertTrue(attachable.detachAppender(a));
        assertFalse(attachable.isAttached(a));

        // attempt to remove again – should return false
        assertFalse(attachable.detachAppender(a));

        // null argument
        assertFalse(attachable.detachAppender(null));
    }

    @Test
    public void testDetachAppender_ByName_SuccessAndFailure() {
        Appender<String> a = mockAppender("A");
        Appender<String> b = mockAppender("B");
        attachable.addAppender(a);
        attachable.addAppender(b);

        // successful removal by name
        assertTrue(attachable.detachAppender("A"));
        assertNull(attachable.getAppender("A"));
        assertTrue(attachable.isAttached(b));

        // non‑existing name
        assertFalse(attachable.detachAppender("C"));

        // null name
        assertFalse(attachable.detachAppender((String) null));
    }

    @Test
    public void testDetachAndStopAllAppenders_StopsAndClears() {
        Appender<String> a1 = mockAppender("first");
        Appender<String> a2 = mockAppender("second");
        attachable.addAppender(a1);
        attachable.addAppender(a2);

        attachable.detachAndStopAllAppenders();

        // verify stop() called on each appender (LifeCycle.stop)
        InOrder inOrder = Mockito.inOrder(a1, a2);
        inOrder.verify(a1).stop();
        inOrder.verify(a2).stop();

        // list must be empty afterwards
        assertFalse(attachable.iteratorForAppenders().hasNext());
    }

    @Test
    public void testDetachAndStopAllAppenders_WhenEmpty_NoException() {
        // should be a no‑op and not throw
        attachable.detachAndStopAllAppenders();
        // still empty
        assertFalse(attachable.iteratorForAppenders().hasNext());
    }

    /* ---------------------------------------------------------------------- */
    /*  Edge‑case and exception handling tests                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAddAppender_MultipleDistinctAppenders() {
        Appender<String> a1 = mockAppender("A1");
        Appender<String> a2 = mockAppender("A2");
        Appender<String> a3 = mockAppender("A3");

        attachable.addAppender(a1);
        attachable.addAppender(a2);
        attachable.addAppender(a3);

        // verify order of iteration matches insertion order
        Iterator<Appender<String>> it = attachable.iteratorForAppenders();
        assertEquals(a1, it.next());
        assertEquals(a2, it.next());
        assertEquals(a3, it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testAppendLoopOnAppenders_WithNoAppendersReturnsZero() {
        int count = attachable.appendLoopOnAppenders("event");
        assertEquals(0, count);
    }

    @Test
    public void testDetachAppender_ByName_RemovesOnlyFirstMatch() {
        // create two appenders with the same name (possible if user mis‑uses)
        Appender<String> a1 = mockAppender("duplicate");
        Appender<String> a2 = mockAppender("duplicate");
        attachable.addAppender(a1);
        attachable.addAppender(a2);

        // detach by name should remove the first encountered only
        assertTrue(attachable.detachAppender("duplicate"));
        // one of them still remains
        assertEquals(1, attachable.appendLoopOnAppenders("x"));
        // the remaining appender is still attached
        assertTrue(attachable.isAttached(a2) ^ attachable.isAttached(a1));
    }

    @Test
    public void testGetAppender_CaseSensitivity() {
        Appender<String> a = mockAppender("CaseTest");
        attachable.addAppender(a);
        // exact case
        assertSame(a, attachable.getAppender("CaseTest"));
        // different case should not match
        assertNull(attachable.getAppender("casetest"));
    }
}
