package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.util.COWArrayList;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.LogbackException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class AppenderAttachableImplTest {

    /**
     * Minimal concrete implementation of {@link Appender} together with the
     * required LifeCycle, ContextAware and FilterAttachable contracts.
     * It records the events received via {@link #doAppend(Object)} and
     * a flag indicating whether {@link #stop()} has been invoked.
     */
    private static class TestAppender<E> implements Appender<E>, LifeCycle, ContextAware, FilterAttachable<E> {

        private String name;
        private final List<E> events = new ArrayList<>();
        private boolean started = false;
        private boolean stopped = false;

        TestAppender(String name) {
            this.name = name;
        }

        // ----- Appender ----------------------------------------------------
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
            events.add(event);
        }

        // ----- LifeCycle ---------------------------------------------------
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

        // ----- ContextAware ------------------------------------------------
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

        @Override
        public boolean isResetResistant() {
            return false;
        }

        // ----- FilterAttachable -------------------------------------------
        @Override
        public void addFilter(ch.qos.logback.core.filter.Filter<E> newFilter) {
            // no‑op for test
        }

        @Override
        public void clearAllFilters() {
            // no‑op for test
        }

        @Override
        public List<ch.qos.logback.core.filter.Filter<E>> getCopyOfAttachedFiltersList() {
            return Collections.emptyList();
        }

        // ----- Test helpers ------------------------------------------------
        List<E> getEvents() {
            return events;
        }

        boolean isStopped() {
            return stopped;
        }
    }

    // -----------------------------------------------------------------------
    // 1. addAppender – null argument
    // -----------------------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void testAddAppender_NullArgument() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        attachable.addAppender(null);
    }

    // -----------------------------------------------------------------------
    // 2. addAppender – duplicate handling
    // -----------------------------------------------------------------------
    @Test
    public void testAddAppender_DuplicateNotAdded() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        TestAppender<String> a = new TestAppender<>("dup");
        attachable.addAppender(a);
        attachable.addAppender(a); // duplicate

        Iterator<Appender<String>> it = attachable.iteratorForAppenders();
        int count = 0;
        while (it.hasNext()) {
            it.next();
            count++;
        }
        assertEquals("Duplicate appender should not increase size", 1, count);
    }

    // -----------------------------------------------------------------------
    // 3. iteratorForAppenders – basic iteration
    // -----------------------------------------------------------------------
    @Test
    public void testIteratorForAppenders() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        TestAppender<String> a1 = new TestAppender<>("first");
        TestAppender<String> a2 = new TestAppender<>("second");
        attachable.addAppender(a1);
        attachable.addAppender(a2);

        List<String> names = new ArrayList<>();
        for (Iterator<Appender<String>> it = attachable.iteratorForAppenders(); it.hasNext(); ) {
            names.add(it.next().getName());
        }
        assertTrue(names.containsAll(Arrays.asList("first", "second")));
        assertEquals(2, names.size());
    }

    // -----------------------------------------------------------------------
    // 4. getAppender – name lookup
    // -----------------------------------------------------------------------
    @Test
    public void testGetAppenderByName() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        TestAppender<String> a = new TestAppender<>("myAppender");
        attachable.addAppender(a);

        assertSame(a, attachable.getAppender("myAppender"));
        assertNull(attachable.getAppender("unknown"));
        assertNull(attachable.getAppender(null));
    }

    // -----------------------------------------------------------------------
    // 5. isAttached – presence checks
    // -----------------------------------------------------------------------
    @Test
    public void testIsAttached() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        TestAppender<String> a = new TestAppender<>("app");
        assertFalse(attachable.isAttached(a)); // not yet added
        attachable.addAppender(a);
        assertTrue(attachable.isAttached(a));
        assertFalse(attachable.isAttached(null));
    }

    // -----------------------------------------------------------------------
    // 6. appendLoopOnAppenders – ensure all appenders receive the event
    // -----------------------------------------------------------------------
    @Test
    public void testAppendLoopOnAppenders() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        TestAppender<String> a1 = new TestAppender<>("a1");
        TestAppender<String> a2 = new TestAppender<>("a2");
        attachable.addAppender(a1);
        attachable.addAppender(a2);

        int count = attachable.appendLoopOnAppenders("event");
        assertEquals(2, count);
        assertEquals(Collections.singletonList("event"), a1.getEvents());
        assertEquals(Collections.singletonList("event"), a2.getEvents());
    }

    // -----------------------------------------------------------------------
    // 7. detachAppender(Appender) – successful removal
    // -----------------------------------------------------------------------
    @Test
    public void testDetachAppenderByInstance_Success() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        TestAppender<String> a = new TestAppender<>("toRemove");
        attachable.addAppender(a);

        boolean removed = attachable.detachAppender(a);
        assertTrue("Appender should be removed", removed);
        assertFalse(attachable.isAttached(a));
        assertNull(attachable.getAppender("toRemove"));
    }

    // -----------------------------------------------------------------------
    // 8. detachAppender(Appender) – appender not present
    // -----------------------------------------------------------------------
    @Test
    public void testDetachAppenderByInstance_NotPresent() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        TestAppender<String> a = new TestAppender<>("absent");
        boolean removed = attachable.detachAppender(a);
        assertFalse("Removing a non‑attached appender must return false", removed);
    }

    // -----------------------------------------------------------------------
    // 9. detachAppender(String) – successful removal by name
    // -----------------------------------------------------------------------
    @Test
    public void testDetachAppenderByName_Success() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        TestAppender<String> a = new TestAppender<>("named");
        attachable.addAppender(a);

        boolean removed = attachable.detachAppender("named");
        assertTrue("Appender should be removed by name", removed);
        assertFalse(attachable.isAttached(a));
        assertNull(attachable.getAppender("named"));
    }

    // -----------------------------------------------------------------------
    // 10. detachAppender(String) – name not present
    // -----------------------------------------------------------------------
    @Test
    public void testDetachAppenderByName_NotFound() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        boolean removed = attachable.detachAppender("noSuch");
        assertFalse("Detaching a non‑existent name must return false", removed);
    }

    // -----------------------------------------------------------------------
    // 11. detachAndStopAllAppenders – stop and clear all
    // -----------------------------------------------------------------------
    @Test
    public void testDetachAndStopAllAppenders() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        TestAppender<String> a1 = new TestAppender<>("first");
        TestAppender<String> a2 = new TestAppender<>("second");
        attachable.addAppender(a1);
        attachable.addAppender(a2);

        attachable.detachAndStopAllAppenders();

        assertTrue("First appender should be stopped", a1.isStopped());
        assertTrue("Second appender should be stopped", a2.isStopped());

        // after stop, iterator must be empty
        assertFalse(attachable.iteratorForAppenders().hasNext());
    }

    // -----------------------------------------------------------------------
    // 12. Combined scenario – add, remove, re‑add and verify counts
    // -----------------------------------------------------------------------
    @Test
    public void testCombinedOperations() {
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        TestAppender<String> a = new TestAppender<>("combo");
        attachable.addAppender(a);
        assertTrue(attachable.isAttached(a));

        // detach by name
        assertTrue(attachable.detachAppender("combo"));
        assertFalse(attachable.isAttached(a));

        // re‑add
        attachable.addAppender(a);
        assertTrue(attachable.isAttached(a));

        // append an event
        int size = attachable.appendLoopOnAppenders("msg");
        assertEquals(1, size);
        assertEquals(Collections.singletonList("msg"), a.getEvents());

        // final cleanup
        attachable.detachAndStopAllAppenders();
        assertFalse(attachable.iteratorForAppenders().hasNext());
    }
}
