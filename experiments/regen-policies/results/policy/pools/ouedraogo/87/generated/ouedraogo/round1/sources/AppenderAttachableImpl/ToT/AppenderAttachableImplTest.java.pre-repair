package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link AppenderAttachableImpl}.
 *
 * The tests use a tiny concrete implementation of {@link Appender}
 * (named {@code SimpleAppender}) that records the events it receives
 * and whether {@code stop()} has been invoked.  No external mocking
 * framework is used – only the public API that appears in the supplied
 * source files.
 */
public class AppenderAttachableImplTest {

    /** Simple concrete Appender used for all tests. */
    private static class SimpleAppender implements Appender<String> {
        private String name;
        private final List<String> received = new ArrayList<>();
        private boolean stopped = false;

        SimpleAppender(String name) {
            this.name = name;
        }

        @Override public String getName() { return name; }

        @Override public void setName(String name) { this.name = name; }

        @Override public void doAppend(String event) {
            received.add(event);
        }

        @Override public void start() { /* no‑op */ }

        @Override public void stop() { stopped = true; }

        // LifeCycle methods other than stop/start are not required for the tests.
        // ContextAware & FilterAttachable methods are also no‑ops.
        @Override public void setContext(Object context) { }
        @Override public Object getContext() { return null; }
        @Override public void addInfo(String msg) { }
        @Override public void addInfo(String msg, Throwable ex) { }
        @Override public void addWarn(String msg) { }
        @Override public void addWarn(String msg, Throwable ex) { }
        @Override public void addError(String msg) { }
        @Override public void addError(String msg, Throwable ex) { }

        @Override public void addFilter(Object filter) { }
        @Override public void clearAllFilters() { }
        @Override public boolean isStarted() { return true; }

        /** Helper for assertions. */
        boolean isStopped() { return stopped; }

        List<String> getReceived() { return received; }
    }

    /* --------------------------------------------------------------
     *  addAppender()
     * -------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void addAppender_nullArgument_throws() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        attachable.addAppender(null);
    }

    @Test
    public void addAppender_preventsDuplicates() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        SimpleAppender a = new SimpleAppender("A");
        attachable.addAppender(a);
        attachable.addAppender(a); // duplicate

        Iterator<Appender<String>> it = attachable.iteratorForAppenders();
        int count = 0;
        while (it.hasNext()) {
            it.next();
            count++;
        }
        assertEquals("Duplicate appender should not be added", 1, count);
    }

    /* --------------------------------------------------------------
     *  appendLoopOnAppenders()
     * -------------------------------------------------------------- */
    @Test
    public void appendLoopOnAppenders_callsAllAppenders_andReturnsCount() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        SimpleAppender a1 = new SimpleAppender("A1");
        SimpleAppender a2 = new SimpleAppender("A2");
        attachable.addAppender(a1);
        attachable.addAppender(a2);

        int count = attachable.appendLoopOnAppenders("event");
        assertEquals(2, count);
        assertEquals(1, a1.getReceived().size());
        assertEquals(1, a2.getReceived().size());
        assertEquals("event", a1.getReceived().get(0));
        assertEquals("event", a2.getReceived().get(0));
    }

    @Test
    public void appendLoopOnAppenders_noAppenders_returnsZero() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        int count = attachable.appendLoopOnAppenders("nothing");
        assertEquals(0, count);
    }

    /* --------------------------------------------------------------
     *  iteratorForAppenders()
     * -------------------------------------------------------------- */
    @Test
    public void iteratorForAppenders_initiallyEmpty() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        assertFalse(attachable.iteratorForAppenders().hasNext());
    }

    @Test
    public void iteratorForAppenders_reflectsAddedAppenders() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        SimpleAppender a = new SimpleAppender("X");
        attachable.addAppender(a);
        Iterator<Appender<String>> it = attachable.iteratorForAppenders();
        assertTrue(it.hasNext());
        assertSame(a, it.next());
        assertFalse(it.hasNext());
    }

    /* --------------------------------------------------------------
     *  getAppender(String)
     * -------------------------------------------------------------- */
    @Test
    public void getAppender_byName_returnsCorrectAppender() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        SimpleAppender a = new SimpleAppender("myAppender");
        attachable.addAppender(a);

        Appender<String> result = attachable.getAppender("myAppender");
        assertSame(a, result);
    }

    @Test
    public void getAppender_unknownName_returnsNull() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        attachable.addAppender(new SimpleAppender("known"));
        assertNull(attachable.getAppender("unknown"));
    }

    @Test
    public void getAppender_nullName_returnsNull() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        attachable.addAppender(new SimpleAppender("any"));
        assertNull(attachable.getAppender(null));
    }

    /* --------------------------------------------------------------
     *  isAttached(Appender)
     * -------------------------------------------------------------- */
    @Test
    public void isAttached_trueWhenPresent() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        SimpleAppender a = new SimpleAppender("present");
        attachable.addAppender(a);
        assertTrue(attachable.isAttached(a));
    }

    @Test
    public void isAttached_falseWhenAbsent() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        SimpleAppender a = new SimpleAppender("absent");
        assertFalse(attachable.isAttached(a));
    }

    @Test
    public void isAttached_nullArgument_returnsFalse() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        assertFalse(attachable.isAttached(null));
    }

    /* --------------------------------------------------------------
     *  detachAndStopAllAppenders()
     * -------------------------------------------------------------- */
    @Test
    public void detachAndStopAllAppenders_stopsEachAppender_andClearsList() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        SimpleAppender a1 = new SimpleAppender("A1");
        SimpleAppender a2 = new SimpleAppender("A2");
        attachable.addAppender(a1);
        attachable.addAppender(a2);

        attachable.detachAndStopAllAppenders();

        assertTrue(a1.isStopped());
        assertTrue(a2.isStopped());
        assertFalse(attachable.iteratorForAppenders().hasNext());
    }

    @Test
    public void detachAndStopAllAppenders_whenEmpty_isNoOp() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        // Should not throw any exception
        attachable.detachAndStopAllAppenders();
        assertFalse(attachable.iteratorForAppenders().hasNext());
    }

    /* --------------------------------------------------------------
     *  detachAppender(Appender)
     * -------------------------------------------------------------- */
    @Test
    public void detachAppender_byReference_successfulRemoval() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        SimpleAppender a = new SimpleAppender("toRemove");
        attachable.addAppender(a);
        assertTrue(attachable.detachAppender(a));
        assertFalse(attachable.isAttached(a));
    }

    @Test
    public void detachAppender_byReference_notPresent_returnsFalse() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        SimpleAppender a = new SimpleAppender("notThere");
        assertFalse(attachable.detachAppender(a));
    }

    @Test
    public void detachAppender_byReference_nullArgument_returnsFalse() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        assertFalse(attachable.detachAppender(null));
    }

    /* --------------------------------------------------------------
     *  detachAppender(String)
     * -------------------------------------------------------------- */
    @Test
    public void detachAppender_byName_successfulRemoval() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        SimpleAppender a = new SimpleAppender("named");
        attachable.addAppender(a);
        assertTrue(attachable.detachAppender("named"));
        assertFalse(attachable.isAttached(a));
    }

    @Test
    public void detachAppender_byName_notFound_returnsFalse() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        attachable.addAppender(new SimpleAppender("foo"));
        assertFalse(attachable.detachAppender("bar"));
    }

    @Test
    public void detachAppender_byName_nullArgument_returnsFalse() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        assertFalse(attachable.detachAppender((String) null));
    }

    @Test
    public void detachAppender_byName_removesOnlyFirstMatchWhenNamesDuplicate() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        SimpleAppender first = new SimpleAppender("dup");
        SimpleAppender second = new SimpleAppender("dup");
        attachable.addAppender(first);
        attachable.addAppender(second);

        assertTrue(attachable.detachAppender("dup"));
        // first should be gone, second should stay attached
        assertFalse(attachable.isAttached(first));
        assertTrue(attachable.isAttached(second));
    }

    /* --------------------------------------------------------------
     *  Integration scenario: combine several operations
     * -------------------------------------------------------------- */
    @Test
    public void combinedOperations_behaveConsistently() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        SimpleAppender a1 = new SimpleAppender("A1");
        SimpleAppender a2 = new SimpleAppender("A2");
        SimpleAppender a3 = new SimpleAppender("A3");

        // add
        attachable.addAppender(a1);
        attachable.addAppender(a2);
        attachable.addAppender(a3);

        // detach one by name
        assertTrue(attachable.detachAppender("A2"));
        assertFalse(attachable.isAttached(a2));

        // append to remaining
        int count = attachable.appendLoopOnAppenders("msg");
        assertEquals(2, count);
        assertEquals(1, a1.getReceived().size());
        assertEquals(1, a3.getReceived().size());

        // stop everything
        attachable.detachAndStopAllAppenders();
        assertTrue(a1.isStopped());
        assertTrue(a3.isStopped());
        assertFalse(attachable.iteratorForAppenders().hasNext());
    }
}
