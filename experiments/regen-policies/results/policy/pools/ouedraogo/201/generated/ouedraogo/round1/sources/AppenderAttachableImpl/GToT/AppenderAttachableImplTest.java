package ch.qos.logback.core.spi;
import ch.qos.logback.core.filter.Filter;


import ch.qos.logback.core.Appender;
import ch.qos.logback.core.util.COWArrayList;
import ch.qos.logback.core.LogbackException;
import org.junit.Test;
import org.junit.Before;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AppenderAttachableImplTest {

    private AppenderAttachableImpl<String> attachable;

    @Before
    public void setUp() {
        attachable = new AppenderAttachableImpl<>();
    }

    /**
     * Simple concrete Appender implementation used for the tests.
     */
    private static class SimpleAppender implements Appender<String>, LifeCycle, ContextAware, FilterAttachable<String> {

        private String name;
        private final List<String> received = new ArrayList<>();
        private boolean started = false;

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
            received.add(event);
        }

        // ---------- LifeCycle ----------
        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        // ---------- ContextAware ----------
        @Override
        public void setContext(Context context) {
            // no‑op for test
        }

        @Override
        public Context getContext() {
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
        public void addFilter(Filter<String> newFilter) {
            // no‑op for test
        }

        @Override
        public void clearAllFilters() {
            // no‑op for test
        }

        @Override
        public List<Filter<String>> getCopyOfAttachedFiltersList() {
            return new ArrayList<>();
        }

        // Helper for assertions
        List<String> getReceived() {
            return received;
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  1. addAppender                                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void addAppenderAddsAppender() {
        SimpleAppender a1 = new SimpleAppender("A1");
        attachable.addAppender(a1);
        assertThat(attachable.iteratorForAppenders(), notNullValue());
        assertTrue(attachable.isAttached(a1));
    }

    @Test(expected = IllegalArgumentException.class)
    public void addAppenderRejectsNull() {
        attachable.addAppender(null);
    }

    @Test
    public void addAppenderIgnoresDuplicate() {
        SimpleAppender a1 = new SimpleAppender("dup");
        attachable.addAppender(a1);
        attachable.addAppender(a1); // second attempt – should be ignored
        int count = 0;
        for (Iterator<Appender<String>> it = attachable.iteratorForAppenders(); it.hasNext(); ) {
            it.next();
            count++;
        }
        assertEquals(1, count);
    }

    /* ---------------------------------------------------------------------- */
    /*  2. appendLoopOnAppenders                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void appendLoopOnAppendersInvokesAllAppenders() throws Exception {
        SimpleAppender a1 = new SimpleAppender("A1");
        SimpleAppender a2 = new SimpleAppender("A2");
        attachable.addAppender(a1);
        attachable.addAppender(a2);

        int processed = attachable.appendLoopOnAppenders("event");
        assertEquals(2, processed);
        assertEquals(1, a1.getReceived().size());
        assertEquals(1, a2.getReceived().size());
        assertEquals("event", a1.getReceived().get(0));
        assertEquals("event", a2.getReceived().get(0));
    }

    @Test
    public void appendLoopOnAppendersHandlesNullEvent() {
        SimpleAppender a1 = new SimpleAppender("A1");
        attachable.addAppender(a1);
        int processed = attachable.appendLoopOnAppenders(null);
        assertEquals(1, processed);
        assertEquals(1, a1.getReceived().size());
        assertNull(a1.getReceived().get(0));
    }

    /* ---------------------------------------------------------------------- */
    /*  3. iteratorForAppenders                                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void iteratorForAppendersReturnsAllAppenders() {
        SimpleAppender a1 = new SimpleAppender("A1");
        SimpleAppender a2 = new SimpleAppender("A2");
        attachable.addAppender(a1);
        attachable.addAppender(a2);

        Iterator<Appender<String>> it = attachable.iteratorForAppenders();
        List<Appender<String>> list = new ArrayList<>();
        it.forEachRemaining(list::add);
        assertThat(list, containsInAnyOrder(a1, a2));
    }

    @Test
    public void iteratorForAppendersWhenEmpty() {
        Iterator<Appender<String>> it = attachable.iteratorForAppenders();
        assertFalse(it.hasNext());
    }

    /* ---------------------------------------------------------------------- */
    /*  4. getAppender                                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getAppenderFindsByName() {
        SimpleAppender a1 = new SimpleAppender("myAppender");
        attachable.addAppender(a1);
        Appender<String> found = attachable.getAppender("myAppender");
        assertSame(a1, found);
    }

    @Test
    public void getAppenderReturnsNullWhenNotFound() {
        SimpleAppender a1 = new SimpleAppender("A1");
        attachable.addAppender(a1);
        assertNull(attachable.getAppender("nonexistent"));
    }

    @Test
    public void getAppenderReturnsNullForNullName() {
        SimpleAppender a1 = new SimpleAppender("A1");
        attachable.addAppender(a1);
        assertNull(attachable.getAppender(null));
    }

    /* ---------------------------------------------------------------------- */
    /*  5. isAttached                                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void isAttachedDetectsPresence() {
        SimpleAppender a1 = new SimpleAppender("A1");
        attachable.addAppender(a1);
        assertTrue(attachable.isAttached(a1));
    }

    @Test
    public void isAttachedDetectsAbsence() {
        SimpleAppender a1 = new SimpleAppender("A1");
        SimpleAppender a2 = new SimpleAppender("A2");
        attachable.addAppender(a1);
        assertFalse(attachable.isAttached(a2));
    }

    @Test
    public void isAttachedReturnsFalseForNull() {
        assertFalse(attachable.isAttached(null));
    }

    /* ---------------------------------------------------------------------- */
    /*  6. detachAndStopAllAppenders                                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void detachAndStopAllAppendersStopsEachAppenderAndClearsList() {
        SimpleAppender a1 = new SimpleAppender("A1");
        SimpleAppender a2 = new SimpleAppender("A2");
        a1.start();
        a2.start();
        attachable.addAppender(a1);
        attachable.addAppender(a2);

        attachable.detachAndStopAllAppenders();

        assertFalse(a1.isStarted());
        assertFalse(a2.isStarted());

        // after clearing, iterator should be empty
        assertFalse(attachable.iteratorForAppenders().hasNext());
    }

    @Test
    public void detachAndStopAllAppendersWorksWhenNoAppender() {
        // should not throw any exception
        attachable.detachAndStopAllAppenders();
        assertFalse(attachable.iteratorForAppenders().hasNext());
    }

    /* ---------------------------------------------------------------------- */
    /*  7. detachAppender(Appender)                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void detachAppenderByObjectRemovesExisting() {
        SimpleAppender a1 = new SimpleAppender("A1");
        attachable.addAppender(a1);
        boolean removed = attachable.detachAppender(a1);
        assertTrue(removed);
        assertFalse(attachable.isAttached(a1));
    }

    @Test
    public void detachAppenderByObjectReturnsFalseWhenAbsent() {
        SimpleAppender a1 = new SimpleAppender("A1");
        boolean removed = attachable.detachAppender(a1);
        assertFalse(removed);
    }

    @Test
    public void detachAppenderByObjectReturnsFalseForNull() {
        boolean removed = attachable.detachAppender(null);
        assertFalse(removed);
    }

    /* ---------------------------------------------------------------------- */
    /*  8. detachAppender(String)                                              */
    /* ---------------------------------------------------------------------- */

    @Test
    public void detachAppenderByNameRemovesExisting() {
        SimpleAppender a1 = new SimpleAppender("target");
        attachable.addAppender(a1);
        boolean removed = attachable.detachAppender("target");
        assertTrue(removed);
        assertNull(attachable.getAppender("target"));
    }

    @Test
    public void detachAppenderByNameReturnsFalseWhenAbsent() {
        boolean removed = attachable.detachAppender("unknown");
        assertFalse(removed);
    }

    @Test
    public void detachAppenderByNameReturnsFalseForNull() {
        boolean removed = attachable.detachAppender((String) null);
        assertFalse(removed);
    }
}
