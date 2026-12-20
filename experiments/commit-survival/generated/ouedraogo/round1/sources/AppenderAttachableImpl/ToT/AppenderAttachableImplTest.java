package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.util.COWArrayList;
import org.junit.Before;
import org.junit.Test;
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

    /*** Helper to create a mock Appender with a given name ***/
    private Appender<String> mockAppender(String name) {
        @SuppressWarnings("unchecked")
        Appender<String> appender = (Appender<String>) Mockito.mock(Appender.class);
        Mockito.when(appender.getName()).thenReturn(name);
        return appender;
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for addAppender                                                */
    /* --------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void addAppenderShouldThrowWhenNull() {
        attachable.addAppender(null);
    }

    @Test
    public void addAppenderShouldAddOnlyOnceWhenSameAppenderAddedTwice() {
        Appender<String> a1 = mockAppender("A1");
        attachable.addAppender(a1);
        attachable.addAppender(a1); // duplicate

        // iterator should contain exactly one element
        Iterator<Appender<String>> it = attachable.iteratorForAppenders();
        assertTrue(it.hasNext());
        assertSame(a1, it.next());
        assertFalse(it.hasNext());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for appendLoopOnAppenders                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void appendLoopOnAppendersShouldInvokeDoAppendOnAllAndReturnCount() {
        Appender<String> a1 = mockAppender("A1");
        Appender<String> a2 = mockAppender("A2");
        attachable.addAppender(a1);
        attachable.addAppender(a2);

        String event = "event";
        int count = attachable.appendLoopOnAppenders(event);

        assertEquals(2, count);
        Mockito.verify(a1).doAppend(event);
        Mockito.verify(a2).doAppend(event);
    }

    @Test
    public void appendLoopOnAppendersWithNoAppenderReturnsZero() {
        int count = attachable.appendLoopOnAppenders("nothing");
        assertEquals(0, count);
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for iteratorForAppenders                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void iteratorForAppendersShouldIterateInInsertionOrder() {
        Appender<String> a1 = mockAppender("A1");
        Appender<String> a2 = mockAppender("A2");
        Appender<String> a3 = mockAppender("A3");
        attachable.addAppender(a1);
        attachable.addAppender(a2);
        attachable.addAppender(a3);

        Iterator<Appender<String>> it = attachable.iteratorForAppenders();
        assertThat(it, notNullValue());
        assertEquals(a1, it.next());
        assertEquals(a2, it.next());
        assertEquals(a3, it.next());
        assertFalse(it.hasNext());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for getAppender                                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void getAppenderShouldReturnNullWhenNameIsNull() {
        assertNull(attachable.getAppender(null));
    }

    @Test
    public void getAppenderShouldReturnCorrectAppenderWhenPresent() {
        Appender<String> a1 = mockAppender("A1");
        Appender<String> a2 = mockAppender("A2");
        attachable.addAppender(a1);
        attachable.addAppender(a2);

        assertSame(a2, attachable.getAppender("A2"));
        assertSame(a1, attachable.getAppender("A1"));
    }

    @Test
    public void getAppenderShouldReturnNullWhenNoAppenderMatches() {
        Appender<String> a1 = mockAppender("A1");
        attachable.addAppender(a1);
        assertNull(attachable.getAppender("NON_EXISTENT"));
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for isAttached                                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void isAttachedShouldReturnFalseForNull() {
        assertFalse(attachable.isAttached(null));
    }

    @Test
    public void isAttachedShouldDetectAttachedAppender() {
        Appender<String> a1 = mockAppender("A1");
        attachable.addAppender(a1);
        assertTrue(attachable.isAttached(a1));
    }

    @Test
    public void isAttachedShouldReturnFalseWhenAppenderNotInList() {
        Appender<String> a1 = mockAppender("A1");
        Appender<String> a2 = mockAppender("A2");
        attachable.addAppender(a1);
        assertFalse(attachable.isAttached(a2));
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for detachAndStopAllAppenders                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void detachAndStopAllAppendersShouldStopAllAndClearList() {
        Appender<String> a1 = mockAppender("A1");
        Appender<String> a2 = mockAppender("A2");
        attachable.addAppender(a1);
        attachable.addAppender(a2);

        attachable.detachAndStopAllAppenders();

        // verify stop() called on each appender
        Mockito.verify(a1).stop();
        Mockito.verify(a2).stop();

        // after clearing, iterator should have no elements
        assertFalse(attachable.iteratorForAppenders().hasNext());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for detachAppender(Appender)                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void detachAppenderByInstanceShouldReturnFalseWhenNull() {
        assertFalse(attachable.detachAppender(null));
    }

    @Test
    public void detachAppenderByInstanceShouldReturnFalseWhenNotPresent() {
        Appender<String> a1 = mockAppender("A1");
        assertFalse(attachable.detachAppender(a1));
    }

    @Test
    public void detachAppenderByInstanceShouldRemoveAndReturnTrueWhenPresent() {
        Appender<String> a1 = mockAppender("A1");
        Appender<String> a2 = mockAppender("A2");
        attachable.addAppender(a1);
        attachable.addAppender(a2);

        boolean result = attachable.detachAppender(a1);
        assertTrue(result);

        // a1 should no longer be attached, a2 still present
        assertFalse(attachable.isAttached(a1));
        assertTrue(attachable.isAttached(a2));
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for detachAppender(String)                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void detachAppenderByNameShouldReturnFalseWhenNullName() {
        assertFalse(attachable.detachAppender((String) null));
    }

    @Test
    public void detachAppenderByNameShouldReturnFalseWhenNameNotFound() {
        Appender<String> a1 = mockAppender("A1");
        attachable.addAppender(a1);
        assertFalse(attachable.detachAppender("NON_EXISTENT"));
    }

    @Test
    public void detachAppenderByNameShouldRemoveCorrectAppenderAndReturnTrue() {
        Appender<String> a1 = mockAppender("A1");
        Appender<String> a2 = mockAppender("A2");
        attachable.addAppender(a1);
        attachable.addAppender(a2);

        boolean removed = attachable.detachAppender("A2");
        assertTrue(removed);
        assertTrue(attachable.isAttached(a1));
        assertFalse(attachable.isAttached(a2));
    }

    @Test
    public void detachAppenderByNameShouldOnlyRemoveFirstMatchWhenDuplicatesExist() {
        // Even though addAppender prevents duplicates, we simulate a scenario
        // where two different instances share the same name (possible via
        // direct manipulation of the underlying list – not part of public API).
        Appender<String> a1 = mockAppender("DUP");
        Appender<String> a2 = mockAppender("DUP");
        // Bypass addAppender to force both in the list (using reflection)
        try {
            java.lang.reflect.Field field = AppenderAttachableImpl.class.getDeclaredField("appenderList");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            COWArrayList<Appender<String>> list = (COWArrayList<Appender<String>>) field.get(attachable);
            list.add(a1);
            list.add(a2);
        } catch (Exception e) {
            fail("Reflection setup failed: " + e);
        }

        boolean removed = attachable.detachAppender("DUP");
        assertTrue(removed);
        // One of the two should still be present
        int remaining = 0;
        for (Iterator<Appender<String>> it = attachable.iteratorForAppenders(); it.hasNext(); ) {
            it.next();
            remaining++;
        }
        assertEquals(1, remaining);
    }
}
