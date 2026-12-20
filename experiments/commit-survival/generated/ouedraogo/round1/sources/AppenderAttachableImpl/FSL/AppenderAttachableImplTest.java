package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link AppenderAttachableImpl}.
 *
 * The tests use a minimal concrete implementation of {@link Appender}
 * (named {@code SimpleAppender}) that records the events it receives and
 * whether its {@code stop()} method was invoked.  No external Logback
 * classes are mocked or subclassed – only the public APIs that appear in the
 * supplied source code are used.
 */
public class AppenderAttachableImplTest {

    /**
     * Very small concrete Appender implementation used only for testing.
     */
    private static class SimpleAppender implements Appender<String> {
        private String name;
        private final List<String> received = new ArrayList<>();
        private boolean stopped = false;

        SimpleAppender(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public void setName(String name) {
            this.name = name;
        }

        @Override
        public void doAppend(String event) {
            received.add(event);
        }

        @Override
        public void start() {
            // No‑op for the test
        }

        @Override
        public void stop() {
            stopped = true;
        }

        @Override
        public boolean isStarted() {
            return !stopped;
        }

        // ----- ContextAware (no‑op) -----
        @Override
        public void setContext(Object context) { }

        @Override
        public void addInfo(String msg) { }

        @Override
        public void addInfo(String msg, Throwable ex) { }

        @Override
        public void addWarn(String msg) { }

        @Override
        public void addWarn(String msg, Throwable ex) { }

        @Override
        public void addError(String msg) { }

        @Override
        public void addError(String msg, Throwable ex) { }

        // ----- FilterAttachable (no‑op) -----
        @Override
        public void addFilter(Object filter) { }

        @Override
        public void clearAllFilters() { }

        @Override
        public java.util.List<Object> getCopyOfAttachedFiltersList() {
            return java.util.Collections.emptyList();
        }

        // ----- Helper methods for assertions -----
        List<String> getReceivedEvents() {
            return received;
        }

        boolean isStopped() {
            return stopped;
        }
    }

    /* --------------------------------------------------------------------- */
    /*  addAppender()                                                       */
    /* --------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void addAppender_nullArgument_throws() {
        AppenderAttachableImpl<String> impl = new AppenderAttachableImpl<>();
        impl.addAppender(null);
    }

    @Test
    public void addAppender_addsOnlyOnceWhenDuplicate() {
        AppenderAttachableImpl<String> impl = new AppenderAttachableImpl<>();
        SimpleAppender a1 = new SimpleAppender("A1");
        impl.addAppender(a1);
        impl.addAppender(a1);                     // duplicate

        // iterator should contain exactly one element
        Iterator<Appender<String>> it = impl.iteratorForAppenders();
        assertTrue(it.hasNext());
        assertSame(a1, it.next());
        assertFalse(it.hasNext());
    }

    /* --------------------------------------------------------------------- */
    /*  iteratorForAppenders()                                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void iteratorForAppenders_returnsAllAttached() {
        AppenderAttachableImpl<String> impl = new AppenderAttachableImpl<>();
        SimpleAppender a1 = new SimpleAppender("A1");
        SimpleAppender a2 = new SimpleAppender("A2");
        impl.addAppender(a1);
        impl.addAppender(a2);

        Iterator<Appender<String>> it = impl.iteratorForAppenders();
        List<Appender<String>> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }
        assertEquals(2, collected.size());
        assertTrue(collected.contains(a1));
        assertTrue(collected.contains(a2));
    }

    /* --------------------------------------------------------------------- */
    /*  getAppender(String)                                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void getAppender_nullName_returnsNull() {
        AppenderAttachableImpl<String> impl = new AppenderAttachableImpl<>();
        assertNull(impl.getAppender(null));
    }

    @Test
    public void getAppender_nameNotPresent_returnsNull() {
        AppenderAttachableImpl<String> impl = new AppenderAttachableImpl<>();
        impl.addAppender(new SimpleAppender("exists"));
        assertNull(impl.getAppender("missing"));
    }

    @Test
    public void getAppender_namePresent_returnsAppender() {
        AppenderAttachableImpl<String> impl = new AppenderAttachableImpl<>();
        SimpleAppender a = new SimpleAppender("myAppender");
        impl.addAppender(a);
        assertSame(a, impl.getAppender("myAppender"));
    }

    /* --------------------------------------------------------------------- */
    /*  isAttached(Appender)                                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void isAttached_null_returnsFalse() {
        AppenderAttachableImpl<String> impl = new AppenderAttachableImpl<>();
        assertFalse(impl.isAttached(null));
    }

    @Test
    public void isAttached_whenAttached_returnsTrue() {
        AppenderAttachableImpl<String> impl = new AppenderAttachableImpl<>();
        SimpleAppender a = new SimpleAppender("A");
        impl.addAppender(a);
        assertTrue(impl.isAttached(a));
    }

    @Test
    public void isAttached_whenNotAttached_returnsFalse() {
        AppenderAttachableImpl<String> impl = new AppenderAttachableImpl<>();
        SimpleAppender a = new SimpleAppender("A");
        assertFalse(impl.isAttached(a));
    }

    /* --------------------------------------------------------------------- */
    /*  appendLoopOnAppenders(E)                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void appendLoopOnAppenders_callsDoAppendOnEachAppender_andReturnsCount() {
        AppenderAttachableImpl<String> impl = new AppenderAttachableImpl<>();
        SimpleAppender a1 = new SimpleAppender("A1");
        SimpleAppender a2 = new SimpleAppender("A2");
        impl.addAppender(a1);
        impl.addAppender(a2);

        int count = impl.appendLoopOnAppenders("event");
        assertEquals(2, count);
        assertEquals(1, a1.getReceivedEvents().size());
        assertEquals("event", a1.getReceivedEvents().get(0));
        assertEquals(1, a2.getReceivedEvents().size());
        assertEquals("event", a2.getReceivedEvents().get(0));
    }

    @Test
    public void appendLoopOnAppenders_withNoAppender_returnsZero() {
        AppenderAttachableImpl<String> impl = new AppenderAttachableImpl<>();
        int count = impl.appendLoopOnAppenders("nothing");
        assertEquals(0, count);
    }

    /* --------------------------------------------------------------------- */
    /*  detachAppender(Appender)                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void detachAppender_null_returnsFalse() {
        AppenderAttachableImpl<String> impl = new AppenderAttachableImpl<>();
        assertFalse(impl.detachAppender((Appender<String>) null));
    }

    @Test
    public void detachAppender_existing_returnsTrueAndRemoves() {
        AppenderAttachableImpl<String> impl = new AppenderAttachableImpl<>();
        SimpleAppender a = new SimpleAppender("toRemove");
        impl.addAppender(a);
        assertTrue(impl.detachAppender(a));

        // after removal the iterator should be empty
        assertFalse(impl.iteratorForAppenders().hasNext());
    }

    @Test
    public void detachAppender_notExisting_returnsFalse() {
        AppenderAttachableImpl<String> impl = new AppenderAttachableImpl<>();
        SimpleAppender a1 = new SimpleAppender("A1");
        impl.addAppender(a1);
        SimpleAppender a2 = new SimpleAppender("A2"); // never added
        assertFalse(impl.detachAppender(a2));
    }

    /* --------------------------------------------------------------------- */
    /*  detachAppender(String)                                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void detachAppenderByName_null_returnsFalse() {
        AppenderAttachableImpl<String> impl = new AppenderAttachableImpl<>();
        assertFalse(impl.detachAppender((String) null));
    }

    @Test
    public void detachAppenderByName_notFound_returnsFalse() {
        AppenderAttachableImpl<String> impl = new AppenderAttachableImpl<>();
        impl.addAppender(new SimpleAppender("present"));
        assertFalse(impl.detachAppender("absent"));
    }

    @Test
    public void detachAppenderByName_found_returnsTrueAndRemoves() {
        AppenderAttachableImpl<String> impl = new AppenderAttachableImpl<>();
        SimpleAppender a = new SimpleAppender("removeMe");
        impl.addAppender(a);
        assertTrue(impl.detachAppender("removeMe"));
        assertNull(impl.getAppender("removeMe"));
    }

    /* --------------------------------------------------------------------- */
    /*  detachAndStopAllAppenders()                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void detachAndStopAllAppenders_stopsEachAppender_andClearsList() {
        AppenderAttachableImpl<String> impl = new AppenderAttachableImpl<>();
        SimpleAppender a1 = new SimpleAppender("A1");
        SimpleAppender a2 = new SimpleAppender("A2");
        impl.addAppender(a1);
        impl.addAppender(a2);

        impl.detachAndStopAllAppenders();

        // both appenders must have received stop()
        assertTrue(a1.isStopped());
        assertTrue(a2.isStopped());

        // the internal list must be empty
        assertFalse(impl.iteratorForAppenders().hasNext());
    }

    /* --------------------------------------------------------------------- */
    /*  Integration style test – add, use, detach, reuse                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void fullLifecycle_addUseDetachReuse_behavesCorrectly() {
        AppenderAttachableImpl<String> impl = new AppenderAttachableImpl<>();

        SimpleAppender a = new SimpleAppender("first");
        impl.addAppender(a);
        impl.appendLoopOnAppenders("msg1");
        assertEquals(1, a.getReceivedEvents().size());

        // detach by name
        assertTrue(impl.detachAppender("first"));
        assertFalse(impl.isAttached(a));

        // re‑add same instance – should be possible again
        impl.addAppender(a);
        impl.appendLoopOnAppenders("msg2");
        assertEquals(2, a.getReceivedEvents().size());

        // finally detach all and ensure stop is called once more
        impl.detachAndStopAllAppenders();
        assertTrue(a.isStopped());
    }
}
