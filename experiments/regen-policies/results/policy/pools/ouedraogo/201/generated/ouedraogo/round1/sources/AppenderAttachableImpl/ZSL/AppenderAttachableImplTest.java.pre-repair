package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;

import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;

import static org.junit.Assert.*;

public class AppenderAttachableImplTest {

    /**
     * Simple concrete Appender used for testing. It records the events it receives,
     * its name and whether {@link #stop()} has been called.
     */
    private static class TestAppender implements Appender<String> {
        private String name;
        private final List<String> received = new ArrayList<>();
        private boolean stopped = false;

        TestAppender(String name) {
            this.name = name;
        }

        // ----- Appender -------------------------------------------------------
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

        // ----- LifeCycle -------------------------------------------------------
        @Override
        public void start() {
            // no‑op for test
        }

        @Override
        public void stop() {
            stopped = true;
        }

        @Override
        public boolean isStarted() {
            return !stopped;
        }

        // ----- ContextAware ----------------------------------------------------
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
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
        }

        @Override
        public void addWarn(String msg) {
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
        }

        @Override
        public void addError(String msg) {
        }

        @Override
        public void addError(String msg, Throwable ex) {
        }

        // ----- FilterAttachable -------------------------------------------------
        @Override
        public void addFilter(ch.qos.logback.core.filter.Filter<String> newFilter) {
        }

        @Override
        public void clearAllFilters() {
        }

        @Override
        public java.util.List<ch.qos.logback.core.filter.Filter<String>> getCopyOfAttachedFiltersList() {
            return new ArrayList<>();
        }

        @Override
        public boolean isAttached(ch.qos.logback.core.filter.Filter<String> filter) {
            return false;
        }

        @Override
        public boolean detachFilter(ch.qos.logback.core.filter.Filter<String> filter) {
            return false;
        }

        // ----- Helpers for assertions -----------------------------------------
        boolean isStopped() {
            return stopped;
        }

        List<String> getReceived() {
            return received;
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void addAppender_nullArgumentThrows() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        attachable.addAppender(null);
    }

    @Test
    public void addAppender_preventsDuplicate() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        TestAppender appender = new TestAppender("A1");

        attachable.addAppender(appender);
        attachable.addAppender(appender); // duplicate

        // iterator should contain exactly one element
        Iterator<Appender<String>> it = attachable.iteratorForAppenders();
        assertTrue(it.hasNext());
        assertSame(appender, it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void iteratorForAppenders_reflectsCurrentState() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        TestAppender a1 = new TestAppender("A1");
        TestAppender a2 = new TestAppender("A2");

        attachable.addAppender(a1);
        attachable.addAppender(a2);

        Iterator<Appender<String>> it = attachable.iteratorForAppenders();
        List<Appender<String>> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }
        assertEquals(2, collected.size());
        assertTrue(collected.contains(a1));
        assertTrue(collected.contains(a2));
    }

    @Test
    public void getAppender_byNameReturnsCorrectAppenderOrNull() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        TestAppender a1 = new TestAppender("first");
        TestAppender a2 = new TestAppender("second");

        attachable.addAppender(a1);
        attachable.addAppender(a2);

        assertSame(a1, attachable.getAppender("first"));
        assertSame(a2, attachable.getAppender("second"));
        assertNull(attachable.getAppender("nonexistent"));
        assertNull(attachable.getAppender(null));
    }

    @Test
    public void isAttached_behaviour() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        TestAppender a1 = new TestAppender("A1");
        TestAppender a2 = new TestAppender("A2");

        attachable.addAppender(a1);
        assertTrue(attachable.isAttached(a1));
        assertFalse(attachable.isAttached(a2));
        assertFalse(attachable.isAttached(null));
    }

    @Test
    public void detachAppender_byInstance_successAndFailure() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        TestAppender a1 = new TestAppender("A1");
        TestAppender a2 = new TestAppender("A2");

        attachable.addAppender(a1);
        // successful removal
        assertTrue(attachable.detachAppender(a1));
        assertFalse(attachable.isAttached(a1));

        // trying to remove again yields false
        assertFalse(attachable.detachAppender(a1));

        // null argument returns false
        assertFalse(attachable.detachAppender(null));

        // removing an appender that was never added
        assertFalse(attachable.detachAppender(a2));
    }

    @Test
    public void detachAppender_byName_successAndFailure() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        TestAppender a1 = new TestAppender("A1");
        TestAppender a2 = new TestAppender("A2");

        attachable.addAppender(a1);
        attachable.addAppender(a2);

        // successful removal by name
        assertTrue(attachable.detachAppender("A1"));
        assertNull(attachable.getAppender("A1"));
        assertFalse(attachable.isAttached(a1));

        // trying to remove again returns false
        assertFalse(attachable.detachAppender("A1"));

        // null name returns false
        assertFalse(attachable.detachAppender(null));

        // non‑existent name returns false
        assertFalse(attachable.detachAppender("nonexistent"));
    }

    @Test
    public void detachAndStopAllAppenders_stopsAllAndClearsList() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        TestAppender a1 = new TestAppender("A1");
        TestAppender a2 = new TestAppender("A2");

        attachable.addAppender(a1);
        attachable.addAppender(a2);

        attachable.detachAndStopAllAppenders();

        // both appenders should have been stopped
        assertTrue(a1.isStopped());
        assertTrue(a2.isStopped());

        // the internal list must be empty
        assertFalse(attachable.iteratorForAppenders().hasNext());
    }

    @Test
    public void appendLoopOnAppenders_callsAllAppendersAndReturnsCount() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        TestAppender a1 = new TestAppender("A1");
        TestAppender a2 = new TestAppender("A2");
        TestAppender a3 = new TestAppender("A3");

        attachable.addAppender(a1);
        attachable.addAppender(a2);
        attachable.addAppender(a3);

        String event = "test-event";
        int count = attachable.appendLoopOnAppenders(event);

        assertEquals(3, count);
        assertEquals(1, a1.getReceived().size());
        assertEquals(event, a1.getReceived().get(0));
        assertEquals(1, a2.getReceived().size());
        assertEquals(event, a2.getReceived().get(0));
        assertEquals(1, a3.getReceived().size());
        assertEquals(event, a3.getReceived().get(0));
    }
}
