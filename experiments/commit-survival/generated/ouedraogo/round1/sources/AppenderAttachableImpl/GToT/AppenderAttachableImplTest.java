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

public class AppenderAttachableImplTest {

    private AppenderAttachableImpl<String> attachable;
    private Appender<String> appenderA;
    private Appender<String> appenderB;

    @Before
    public void setUp() {
        attachable = new AppenderAttachableImpl<>();
        appenderA = mock(Appender.class);
        when(appenderA.getName()).thenReturn("A");
        appenderB = mock(Appender.class);
        when(appenderB.getName()).thenReturn("B");
    }

    /***  addAppender  ***/
    @Test(expected = IllegalArgumentException.class)
    public void addAppender_nullArgument_throwsException() {
        attachable.addAppender(null);
    }

    @Test
    public void addAppender_singleAppender_isAdded() {
        attachable.addAppender(appenderA);
        Iterator<Appender<String>> it = attachable.iteratorForAppenders();
        assertTrue(it.hasNext());
        assertSame(appenderA, it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void addAppender_duplicateAppender_isIgnored() {
        attachable.addAppender(appenderA);
        attachable.addAppender(appenderA); // duplicate
        // iterator should contain only one element
        List<Appender<String>> list = toList(attachable.iteratorForAppenders());
        assertThat(list, hasSize(1));
        assertThat(list, contains(appenderA));
    }

    /***  appendLoopOnAppenders  ***/
    @Test
    public void appendLoopOnAppenders_callsDoAppendOnAllAppenders() {
        attachable.addAppender(appenderA);
        attachable.addAppender(appenderB);
        String event = "test-event";

        int count = attachable.appendLoopOnAppenders(event);

        assertEquals(2, count);
        verify(appenderA, times(1)).doAppend(event);
        verify(appenderB, times(1)).doAppend(event);
    }

    @Test
    public void appendLoopOnAppenders_noAppenders_returnsZero() {
        int count = attachable.appendLoopOnAppenders("any");
        assertEquals(0, count);
    }

    /***  iteratorForAppenders  ***/
    @Test
    public void iteratorForAppenders_returnsAllAttachedAppenders() {
        attachable.addAppender(appenderA);
        attachable.addAppender(appenderB);

        List<Appender<String>> list = toList(attachable.iteratorForAppenders());

        assertThat(list, containsInAnyOrder(appenderA, appenderB));
    }

    /***  getAppender  ***/
    @Test
    public void getAppender_nullName_returnsNull() {
        assertNull(attachable.getAppender(null));
    }

    @Test
    public void getAppender_unknownName_returnsNull() {
        attachable.addAppender(appenderA);
        assertNull(attachable.getAppender("unknown"));
    }

    @Test
    public void getAppender_knownName_returnsAppender() {
        attachable.addAppender(appenderA);
        attachable.addAppender(appenderB);
        assertSame(appenderB, attachable.getAppender("B"));
    }

    /***  isAttached  ***/
    @Test
    public void isAttached_null_returnsFalse() {
        assertFalse(attachable.isAttached(null));
    }

    @Test
    public void isAttached_notPresent_returnsFalse() {
        assertFalse(attachable.isAttached(appenderA));
    }

    @Test
    public void isAttached_present_returnsTrue() {
        attachable.addAppender(appenderA);
        assertTrue(attachable.isAttached(appenderA));
    }

    /***  detachAndStopAllAppenders  ***/
    @Test
    public void detachAndStopAllAppenders_stopsEachAppenderAndClearsList() {
        attachable.addAppender(appenderA);
        attachable.addAppender(appenderB);

        attachable.detachAndStopAllAppenders();

        verify(appenderA, times(1)).stop();
        verify(appenderB, times(1)).stop();

        // after detaching, iterator should be empty
        assertFalse(attachable.iteratorForAppenders().hasNext());
    }

    /***  detachAppender(Appender)  ***/
    @Test
    public void detachAppender_nullArgument_returnsFalse() {
        assertFalse(attachable.detachAppender((Appender<String>) null));
    }

    @Test
    public void detachAppender_notPresent_returnsFalse() {
        assertFalse(attachable.detachAppender(appenderA));
    }

    @Test
    public void detachAppender_present_returnsTrueAndRemoves() {
        attachable.addAppender(appenderA);
        boolean result = attachable.detachAppender(appenderA);
        assertTrue(result);
        assertFalse(attachable.isAttached(appenderA));
    }

    /***  detachAppender(String)  ***/
    @Test
    public void detachAppenderByName_nullArgument_returnsFalse() {
        assertFalse(attachable.detachAppender((String) null));
    }

    @Test
    public void detachAppenderByName_unknownName_returnsFalse() {
        attachable.addAppender(appenderA);
        assertFalse(attachable.detachAppender("unknown"));
        // still attached
        assertTrue(attachable.isAttached(appenderA));
    }

    @Test
    public void detachAppenderByName_knownName_returnsTrueAndRemoves() {
        attachable.addAppender(appenderA);
        attachable.addAppender(appenderB);

        boolean removed = attachable.detachAppender("A");
        assertTrue(removed);
        assertFalse(attachable.isAttached(appenderA));
        assertTrue(attachable.isAttached(appenderB));
    }

    /***  Helper method to convert iterator to list ***/
    private <T> List<T> toList(Iterator<T> iterator) {
        List<T> list = new ArrayList<>();
        while (iterator.hasNext()) {
            list.add(iterator.next());
        }
        return list;
    }
}
