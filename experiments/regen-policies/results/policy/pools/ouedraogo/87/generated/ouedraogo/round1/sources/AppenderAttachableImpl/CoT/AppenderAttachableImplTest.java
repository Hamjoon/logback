package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.LogbackException;
import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import static org.junit.Assert.*;

public class AppenderAttachableImplTest {

    /**
     * Simple concrete Appender implementation used for testing.
     * It records the events passed to {@code doAppend} and tracks whether {@code stop}
     * has been called.
     */
    private static class SimpleAppender implements Appender<String>, LifeCycle, ContextAware, FilterAttachable<String> {
        private String name;
        private boolean started = false;
        private boolean stopped = false;
        private final StringBuilder received = new StringBuilder();

        SimpleAppender(String name) {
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
        public void doAppend(String event) throws LogbackException {
            // Record the received event (including a possible null)
            received.append(event == null ? "null" : event);
        }

        // ---------- LifeCycle ----------
        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            stopped = true;
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        // ---------- ContextAware ----------
        @Override
        public void setContext(ch.qos.logback.core.Context context) {
            // no‑op for test
        }

        @Override
        public ch.qos.logback.core.Context getContext() {
            return null;
        }

        @Override
        public void addInfo(String msg) {
            // no‑op for test
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op for test
        }

        @Override
        public void addWarn(String msg) {
            // no‑op for test
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op for test
        }

        @Override
        public void addError(String msg) {
            // no‑op for test
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op for test
        }

        // ---------- FilterAttachable ----------
        @Override
        public void addFilter(ch.qos.logback.core.filter.Filter<String> newFilter) {
            // no‑op for test
        }

        @Override
        public void clearAllFilters() {
            // no‑op for test
        }

        @Override
        public List<ch.qos.logback.core.filter.Filter<String>> getCopyOfAttachedFiltersList() {
            return Collections.emptyList();
        }

        // Helper methods for assertions
        boolean isStopped() {
            return stopped;
        }

        String getReceived() {
            return received.toString();
        }
    }

    // ------------------------------------------------------------------------
    // 1. List of public methods (extracted from AppenderAttachableImpl)
    // ------------------------------------------------------------------------
    // public void addAppender(Appender<E> newAppender)
    // public int appendLoopOnAppenders(E e)
    // public Iterator<Appender<E>> iteratorForAppenders()
    // public Appender<E> getAppender(String name)
    // public boolean isAttached(Appender<E> appender)
    // public void detachAndStopAllAppenders()
    // public boolean detachAppender(Appender<E> appender)
    // public boolean detachAppender(String name)

    // ------------------------------------------------------------------------
    // Basic functionality tests
    // ------------------------------------------------------------------------

    @Test
    public void testAddAppenderAddsAppender() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        SimpleAppender appender = new SimpleAppender("A1");

        attachable.addAppender(appender);
        Iterator<Appender<String>> it = attachable.iteratorForAppenders();
        assertTrue(it.hasNext());
        assertSame(appender, it.next());
        assertFalse(it.hasNext());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddAppenderRejectsNull() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        attachable.addAppender(null); // should throw
    }

    @Test
    public void testAddAppenderDoesNotAddDuplicates() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        SimpleAppender appender = new SimpleAppender("dup");

        attachable.addAppender(appender);
        attachable.addAppender(appender); // duplicate – should be ignored

        // Count the appenders via iterator
        int count = 0;
        for (Iterator<Appender<String>> it = attachable.iteratorForAppenders(); it.hasNext(); ) {
            it.next();
            count++;
        }
        assertEquals(1, count);
    }

    @Test
    public void testAppendLoopOnAppendersInvokesDoAppendAndReturnsCount() throws Exception {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        SimpleAppender a1 = new SimpleAppender("A1");
        SimpleAppender a2 = new SimpleAppender("A2");

        attachable.addAppender(a1);
        attachable.addAppender(a2);

        int processed = attachable.appendLoopOnAppenders("msg");
        assertEquals(2, processed);
        assertEquals("msgmsg", a1.getReceived() + a2.getReceived());
    }

    @Test
    public void testAppendLoopOnAppendersWithNoAppendersReturnsZero() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        int processed = attachable.appendLoopOnAppenders("any");
        assertEquals(0, processed);
    }

    @Test
    public void testAppendLoopOnAppendersPassesNullEvent() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        SimpleAppender appender = new SimpleAppender("A");
        attachable.addAppender(appender);

        int processed = attachable.appendLoopOnAppenders(null);
        assertEquals(1, processed);
        assertEquals("null", appender.getReceived());
    }

    @Test
    public void testIteratorForAppendersProvidesAllAppenders() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        SimpleAppender a1 = new SimpleAppender("A1");
        SimpleAppender a2 = new SimpleAppender("A2");
        attachable.addAppender(a1);
        attachable.addAppender(a2);

        Iterator<Appender<String>> it = attachable.iteratorForAppenders();
        assertTrue(it.hasNext());
        assertTrue(it.next() == a1 || it.next() == a2); // order is not guaranteed
    }

    @Test
    public void testGetAppenderByNameReturnsCorrectAppender() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        SimpleAppender a1 = new SimpleAppender("first");
        SimpleAppender a2 = new SimpleAppender("second");
        attachable.addAppender(a1);
        attachable.addAppender(a2);

        assertSame(a2, attachable.getAppender("second"));
        assertNull(attachable.getAppender("nonexistent"));
        assertNull(attachable.getAppender(null));
    }

    @Test
    public void testIsAttachedBehaviour() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        SimpleAppender a1 = new SimpleAppender("A1");
        SimpleAppender a2 = new SimpleAppender("A2");
        attachable.addAppender(a1);

        assertTrue(attachable.isAttached(a1));
        assertFalse(attachable.isAttached(a2));
        assertFalse(attachable.isAttached(null));
    }

    @Test
    public void testDetachAppenderByObjectRemovesWhenPresent() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        SimpleAppender a1 = new SimpleAppender("A1");
        attachable.addAppender(a1);

        boolean removed = attachable.detachAppender(a1);
        assertTrue(removed);
        assertFalse(attachable.isAttached(a1));

        // Trying to remove again should return false
        assertFalse(attachable.detachAppender(a1));
    }

    @Test
    public void testDetachAppenderByObjectWithNullReturnsFalse() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        assertFalse(attachable.detachAppender(null));
    }

    @Test
    public void testDetachAppenderByNameRemovesWhenPresent() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        SimpleAppender a1 = new SimpleAppender("toRemove");
        SimpleAppender a2 = new SimpleAppender("stay");
        attachable.addAppender(a1);
        attachable.addAppender(a2);

        boolean removed = attachable.detachAppender("toRemove");
        assertTrue(removed);
        assertNull(attachable.getAppender("toRemove"));
        assertTrue(attachable.isAttached(a2));

        // Removing a name that does not exist returns false
        assertFalse(attachable.detachAppender("unknown"));
    }

    @Test
    public void testDetachAppenderByNameWithNullReturnsFalse() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        assertFalse(attachable.detachAppender((String) null));
    }

    @Test
    public void testDetachAndStopAllAppendersStopsEachAppenderAndClearsList() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        SimpleAppender a1 = new SimpleAppender("A1");
        SimpleAppender a2 = new SimpleAppender("A2");
        attachable.addAppender(a1);
        attachable.addAppender(a2);

        attachable.detachAndStopAllAppenders();

        assertTrue(a1.isStopped());
        assertTrue(a2.isStopped());

        // After detaching, iterator should be empty
        assertFalse(attachable.iteratorForAppenders().hasNext());
    }

    @Test
    public void testDetachAndStopAllAppendersWhenNoAppendersDoesNotThrow() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        // Should simply complete without exception
        attachable.detachAndStopAllAppenders();
    }
}
