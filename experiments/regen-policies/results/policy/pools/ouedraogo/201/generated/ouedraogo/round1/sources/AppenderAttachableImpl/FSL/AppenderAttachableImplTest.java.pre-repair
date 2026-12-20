package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.LogbackException;
import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link AppenderAttachableImpl}.
 *
 * The tests use a simple concrete {@link Appender} implementation that records
 * the events it receives and whether it has been stopped. This avoids the need
 * for external library classes while still exercising the real behaviour of
 * {@code AppenderAttachableImpl}.
 */
public class AppenderAttachableImplTest {

    /**
     * Minimal concrete {@link Appender} implementation used only for testing.
     *
     * @param <E> the type of event the appender handles
     */
    private static class TestAppender<E> implements Appender<E>, LifeCycle, ContextAware, FilterAttachable<E> {
        private String name;
        private final List<E> received = new ArrayList<>();
        private boolean stopped = false;

        TestAppender(String name) {
            this.name = name;
        }

        // ---------- Appender ----------
        @Override
        public String getName() {
            return name;
        }

        @Override
        public void setName(String name) {
            this.name = name;
        }

        @Override
        public void doAppend(E event) throws LogbackException {
            received.add(event);
        }

        // ---------- LifeCycle ----------
        @Override
        public void start() {
            // No‑op for tests
        }

        @Override
        public void stop() {
            stopped = true;
        }

        @Override
        public boolean isStarted() {
            return !stopped;
        }

        // ---------- ContextAware ----------
        @Override
        public void setContext(Object context) {
            // No‑op for tests
        }

        @Override
        public Object getContext() {
            return null;
        }

        @Override
        public void addInfo(String msg) {
            // No‑op for tests
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // No‑op for tests
        }

        @Override
        public void addWarn(String msg) {
            // No‑op for tests
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // No‑op for tests
        }

        @Override
        public void addError(String msg) {
            // No‑op for tests
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // No‑op for tests
        }

        // ---------- FilterAttachable ----------
        @Override
        public void addFilter(Object filter) {
            // No‑op for tests
        }

        @Override
        public void clearAllFilters() {
            // No‑op for tests
        }

        // Helper methods for assertions
        List<E> getReceived() {
            return received;
        }

        boolean isStopped() {
            return stopped;
        }
    }

    @Test
    public void testAddAppenderRejectsNull() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        try {
            attachable.addAppender(null);
            fail("Expected IllegalArgumentException for null appender");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    @Test
    public void testAddAppenderAndDuplicateBehaviour() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        TestAppender<String> a1 = new TestAppender<>("A1");
        attachable.addAppender(a1);
        // Adding the same instance again must not create a duplicate
        attachable.addAppender(a1);
        // iterator should contain exactly one element
        Iterator<Appender<String>> it = attachable.iteratorForAppenders();
        assertTrue(it.hasNext());
        assertSame(a1, it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testIteratorAndGetAppender() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        TestAppender<String> a1 = new TestAppender<>("first");
        TestAppender<String> a2 = new TestAppender<>("second");
        attachable.addAppender(a1);
        attachable.addAppender(a2);

        // iterator order must be insertion order
        Iterator<Appender<String>> it = attachable.iteratorForAppenders();
        assertTrue(it.hasNext());
        assertSame(a1, it.next());
        assertTrue(it.hasNext());
        assertSame(a2, it.next());
        assertFalse(it.hasNext());

        // getAppender by name
        assertSame(a1, attachable.getAppender("first"));
        assertSame(a2, attachable.getAppender("second"));
        assertNull(attachable.getAppender("nonexistent"));
        assertNull(attachable.getAppender(null));
    }

    @Test
    public void testIsAttached() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        TestAppender<String> a1 = new TestAppender<>("A1");
        TestAppender<String> a2 = new TestAppender<>("A2");
        attachable.addAppender(a1);
        assertTrue(attachable.isAttached(a1));
        assertFalse(attachable.isAttached(a2));
        assertFalse(attachable.isAttached((Appender<String>) null));
    }

    @Test
    public void testAppendLoopOnAppenders() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        TestAppender<String> a1 = new TestAppender<>("A1");
        TestAppender<String> a2 = new TestAppender<>("A2");
        attachable.addAppender(a1);
        attachable.addAppender(a2);

        int count = attachable.appendLoopOnAppenders("event1");
        assertEquals(2, count);
        assertEquals(1, a1.getReceived().size());
        assertEquals("event1", a1.getReceived().get(0));
        assertEquals(1, a2.getReceived().size());
        assertEquals("event1", a2.getReceived().get(0));

        // second call with a different event
        count = attachable.appendLoopOnAppenders("event2");
        assertEquals(2, count);
        assertEquals(2, a1.getReceived().size());
        assertEquals("event2", a1.getReceived().get(1));
        assertEquals(2, a2.getReceived().size());
        assertEquals("event2", a2.getReceived().get(1));
    }

    @Test
    public void testDetachAppenderByReference() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        TestAppender<String> a1 = new TestAppender<>("A1");
        TestAppender<String> a2 = new TestAppender<>("A2");
        attachable.addAppender(a1);
        attachable.addAppender(a2);

        // detach a1
        assertTrue(attachable.detachAppender(a1));
        // a1 should no longer be attached
        assertFalse(attachable.isAttached(a1));
        assertTrue(attachable.isAttached(a2));

        // trying to detach a1 again returns false
        assertFalse(attachable.detachAppender(a1));

        // null argument returns false
        assertFalse(attachable.detachAppender((Appender<String>) null));
    }

    @Test
    public void testDetachAppenderByName() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        TestAppender<String> a1 = new TestAppender<>("alpha");
        TestAppender<String> a2 = new TestAppender<>("beta");
        attachable.addAppender(a1);
        attachable.addAppender(a2);

        // successful removal by name
        assertTrue(attachable.detachAppender("alpha"));
        assertNull(attachable.getAppender("alpha"));
        assertTrue(attachable.isAttached(a2));

        // remove non‑existing name
        assertFalse(attachable.detachAppender("gamma"));

        // null name
        assertFalse(attachable.detachAppender((String) null));
    }

    @Test
    public void testDetachAndStopAllAppenders() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        TestAppender<String> a1 = new TestAppender<>("A1");
        TestAppender<String> a2 = new TestAppender<>("A2");
        attachable.addAppender(a1);
        attachable.addAppender(a2);

        // ensure they are attached
        assertTrue(attachable.isAttached(a1));
        assertTrue(attachable.isAttached(a2));

        // invoke stop‑all
        attachable.detachAndStopAllAppenders();

        // both appenders must have been stopped
        assertTrue(a1.isStopped());
        assertTrue(a2.isStopped());

        // and the internal list must be empty
        assertFalse(attachable.iteratorForAppenders().hasNext());
    }

    @Test
    public void testComplexSequence() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        // create three appenders
        TestAppender<String> a1 = new TestAppender<>("one");
        TestAppender<String> a2 = new TestAppender<>("two");
        TestAppender<String> a3 = new TestAppender<>("three");

        // add in order
        attachable.addAppender(a1);
        attachable.addAppender(a2);
        attachable.addAppender(a3);

        // verify order via iterator
        Iterator<Appender<String>> it = attachable.iteratorForAppenders();
        assertSame(a1, it.next());
        assertSame(a2, it.next());
        assertSame(a3, it.next());
        assertFalse(it.hasNext());

        // remove middle appender by name
        assertTrue(attachable.detachAppender("two"));
        assertFalse(attachable.isAttached(a2));

        // remaining appenders should still receive events
        attachable.appendLoopOnAppenders("payload");
        assertEquals(1, a1.getReceived().size());
        assertEquals("payload", a1.getReceived().get(0));
        assertEquals(1, a3.getReceived().size());
        assertEquals("payload", a3.getReceived().get(0));
        assertEquals(0, a2.getReceived().size());

        // finally clear everything
        attachable.detachAndStopAllAppenders();
        assertTrue(a1.isStopped());
        assertTrue(a3.isStopped());
        assertFalse(attachable.iteratorForAppenders().hasNext());
    }
}
