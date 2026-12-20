package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.util.COWArrayList;
import ch.qos.logback.core.LogbackException;
import org.junit.Test;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;

public class AppenderAttachableImplTest {

    /**
     * Simple concrete Appender implementation used only for testing.
     * It records the events it receives, its name and whether {@code stop()}
     * was called.
     */
    private static class TestAppender implements Appender<String>, LifeCycle, ContextAware, FilterAttachable<String> {
        private String name;
        private final List<String> received = new ArrayList<>();
        private boolean stopped = false;

        TestAppender(String name) {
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
        public void doAppend(String event) throws LogbackException {
            received.add(event);
        }

        @Override
        public void start() {
            // no‑op for tests
        }

        @Override
        public void stop() {
            stopped = true;
        }

        @Override
        public boolean isStarted() {
            return !stopped;
        }

        @Override
        public void setContext(ch.qos.logback.core.Context context) {
            // no‑op
        }

        @Override
        public ch.qos.logback.core.Context getContext() {
            return null;
        }

        @Override
        public void addFilter(ch.qos.logback.core.filter.Filter<String> newFilter) {
            // no‑op
        }

        @Override
        public void clearAllFilters() {
            // no‑op
        }

        @Override
        public List<ch.qos.logback.core.filter.Filter<String>> getCopyOfAttachedFiltersList() {
            return new ArrayList<>();
        }

        boolean isStopped() {
            return stopped;
        }

        List<String> getReceived() {
            return received;
        }
    }

    /* --------------------------------------------------------------------- */
    /* 1. addAppender(Appender)                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddAppenderAddsSuccessfully() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        TestAppender appender = new TestAppender("A1");
        attachable.addAppender(appender);

        Iterator<Appender<String>> it = attachable.iteratorForAppenders();
        assertTrue(it.hasNext());
        assertEquals(appender, it.next());
        assertFalse(it.hasNext());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddAppenderRejectsNull() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        attachable.addAppender(null); // should throw
    }

    @Test
    public void testAddAppenderDoesNotDuplicate() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        TestAppender appender = new TestAppender("dup");
        attachable.addAppender(appender);
        attachable.addAppender(appender); // second add – should be ignored

        // count elements via iterator
        int count = 0;
        for (Iterator<Appender<String>> it = attachable.iteratorForAppenders(); it.hasNext(); ) {
            it.next();
            count++;
        }
        assertEquals(1, count);
    }

    /* --------------------------------------------------------------------- */
    /* 2. appendLoopOnAppenders(E)                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAppendLoopOnAppendersInvokesAllAppenders() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        TestAppender a1 = new TestAppender("A1");
        TestAppender a2 = new TestAppender("A2");
        attachable.addAppender(a1);
        attachable.addAppender(a2);

        int processed = attachable.appendLoopOnAppenders("msg");
        assertEquals(2, processed);
        assertEquals(1, a1.getReceived().size());
        assertEquals("msg", a1.getReceived().get(0));
        assertEquals(1, a2.getReceived().size());
        assertEquals("msg", a2.getReceived().get(0));
    }

    @Test
    public void testAppendLoopOnAppendersWithNoAppendersReturnsZero() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        int processed = attachable.appendLoopOnAppenders("nothing");
        assertEquals(0, processed);
    }

    /* --------------------------------------------------------------------- */
    /* 3. iteratorForAppenders()                                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIteratorForAppendersReflectsCurrentState() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        TestAppender a1 = new TestAppender("first");
        TestAppender a2 = new TestAppender("second");
        attachable.addAppender(a1);
        attachable.addAppender(a2);

        Iterator<Appender<String>> it = attachable.iteratorForAppenders();
        assertTrue(it.hasNext());
        assertEquals(a1, it.next());
        assertTrue(it.hasNext());
        assertEquals(a2, it.next());
        assertFalse(it.hasNext());

        // detach one and verify iterator updates
        attachable.detachAppender(a1);
        it = attachable.iteratorForAppenders();
        assertTrue(it.hasNext());
        assertEquals(a2, it.next());
        assertFalse(it.hasNext());
    }

    /* --------------------------------------------------------------------- */
    /* 4. getAppender(String)                                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetAppenderByNameReturnsCorrectAppender() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        TestAppender a1 = new TestAppender("alpha");
        TestAppender a2 = new TestAppender("beta");
        attachable.addAppender(a1);
        attachable.addAppender(a2);

        assertEquals(a1, attachable.getAppender("alpha"));
        assertEquals(a2, attachable.getAppender("beta"));
        assertNull(attachable.getAppender("gamma"));
    }

    @Test
    public void testGetAppenderWithNullNameReturnsNull() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        assertNull(attachable.getAppender(null));
    }

    /* --------------------------------------------------------------------- */
    /* 5. isAttached(Appender)                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsAttachedDetectsPresence() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        TestAppender a = new TestAppender("present");
        attachable.addAppender(a);
        assertTrue(attachable.isAttached(a));
        assertFalse(attachable.isAttached(new TestAppender("other")));
    }

    @Test
    public void testIsAttachedWithNullReturnsFalse() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        assertFalse(attachable.isAttached(null));
    }

    /* --------------------------------------------------------------------- */
    /* 6. detachAndStopAllAppenders()                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDetachAndStopAllAppendersStopsEachAndClearsList() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        TestAppender a1 = new TestAppender("A1");
        TestAppender a2 = new TestAppender("A2");
        attachable.addAppender(a1);
        attachable.addAppender(a2);

        attachable.detachAndStopAllAppenders();

        assertTrue(a1.isStopped());
        assertTrue(a2.isStopped());

        // after clearing, iterator should be empty
        Iterator<Appender<String>> it = attachable.iteratorForAppenders();
        assertFalse(it.hasNext());
    }

    /* --------------------------------------------------------------------- */
    /* 7. detachAppender(Appender)                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDetachAppenderByReferenceRemovesAndReturnsTrue() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        TestAppender a = new TestAppender("toRemove");
        attachable.addAppender(a);

        boolean result = attachable.detachAppender(a);
        assertTrue(result);
        assertFalse(attachable.isAttached(a));
    }

    @Test
    public void testDetachAppenderByReferenceReturnsFalseWhenAbsent() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        TestAppender a = new TestAppender("missing");
        boolean result = attachable.detachAppender(a);
        assertFalse(result);
    }

    @Test
    public void testDetachAppenderByReferenceWithNullReturnsFalse() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        assertFalse(attachable.detachAppender(null));
    }

    /* --------------------------------------------------------------------- */
    /* 8. detachAppender(String)                                             */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDetachAppenderByNameRemovesFirstMatchAndReturnsTrue() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        TestAppender a1 = new TestAppender("dup");
        TestAppender a2 = new TestAppender("dup"); // same name, different instance
        attachable.addAppender(a1);
        attachable.addAppender(a2);

        boolean removed = attachable.detachAppender("dup");
        assertTrue(removed);
        // exactly one should remain
        int count = 0;
        for (Iterator<Appender<String>> it = attachable.iteratorForAppenders(); it.hasNext(); ) {
            it.next();
            count++;
        }
        assertEquals(1, count);
        // the remaining one should be a2 (the second added)
        assertTrue(attachable.isAttached(a2));
        assertFalse(attachable.isAttached(a1));
    }

    @Test
    public void testDetachAppenderByNameReturnsFalseWhenNameNotFound() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        attachable.addAppender(new TestAppender("existent"));
        assertFalse(attachable.detachAppender("nonexistent"));
    }

    @Test
    public void testDetachAppenderByNameWithNullReturnsFalse() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        assertFalse(attachable.detachAppender((String) null));
    }

    /* --------------------------------------------------------------------- */
    /* 9. Edge case: mixing null and valid operations                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testMixedOperationsMaintainConsistency() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        // add a valid appender
        TestAppender a = new TestAppender("valid");
        attachable.addAppender(a);
        assertTrue(attachable.isAttached(a));

        // try to detach null – should be harmless
        assertFalse(attachable.detachAppender((Appender<String>) null));
        assertTrue(attachable.isAttached(a));

        // try to get by null name – should return null and not affect state
        assertNull(attachable.getAppender(null));
        assertTrue(attachable.isAttached(a));

        // finally detach by name correctly
        assertTrue(attachable.detachAppender("valid"));
        assertFalse(attachable.isAttached(a));
    }
}
