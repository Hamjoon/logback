package ch.qos.logback.core.spi;

import java.util.Iterator;
import ch.qos.logback.core.Appender;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppenderAttachableImpl_addAppender_Test {

    private AppenderAttachableImpl<TestEvent> aai;

    /**
     * Simple event class used by the generic type parameter.
     */
    private static class TestEvent {
        // No payload needed for these tests
    }

    /**
     * Minimal concrete {@link Appender} used for tests that need a real
     * implementation (e.g. name handling). It does nothing on {@code append}.
     */
    private static class DummyAppender extends ch.qos.logback.core.AppenderBase<TestEvent> {

        DummyAppender(String name) {
            setName(name);
        }

        @Override
        protected void append(TestEvent event) {
            // No‑op – we only care about attachment semantics.
        }
    }

    /**
     * Simple COW‑array‑list based implementation of {@link AppenderAttachable}.
     *
     * @param <E> type of events handled by the attached appenders
     */
//     public class AppenderAttachableImpl<E> implements AppenderAttachable<E> {

        private List<Appender<E>> appenderList;

        @Override
        public void addAppender(Appender<E> newAppender) {
            if (newAppender == null) {
                throw new IllegalArgumentException("Null argument disallowed");
            }
            if (appenderList == null) {
                appenderList = new CopyOnWriteArrayList<>();
            }
            // add only if the exact instance is not already present
            for (Appender<E> a : appenderList) {
                if (a == newAppender) {
                    return;
                }
            }
            appenderList.add(newAppender);
        }

        @Override
        public void detachAndStopAllAppenders() {
            if (appenderList == null) {
                return;
            }
            for (Appender<E> a : appenderList) {
                if (a instanceof LifeCycle) {
                    ((LifeCycle) a).stop();
                }
            }
            appenderList.clear();
            appenderList = null;
        }

        @Override
        public Iterator<Appender<E>> iteratorForAppenders() {
            if (appenderList == null || appenderList.isEmpty()) {
                return null;
            }
            return appenderList.iterator();
        }

        @Override
        public boolean isAttached(Appender<E> appender) {
            if (appenderList == null) {
                return false;
            }
            for (Appender<E> a : appenderList) {
                if (a == appender) {
                    return true;
                }
            }
            return false;
        }

        @Override
        public Appender<E> getAppender(String name) {
            if (name == null || appenderList == null) {
                return null;
            }
            for (Appender<E> a : appenderList) {
                if (name.equals(a.getName())) {
                    return a;
                }
            }
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        aai = new AppenderAttachableImpl<>();
    }

    @AfterEach
    void teardownAfterEach() {
        aai = null;
    }

    @Test
    void addAppender_NullArgument_ThrowsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> aai.addAppender(null));
        assertEquals("Null argument disallowed", ex.getMessage());
    }

    @Test
    void addAppender_SingleAppender_AppendedSuccessfully() {
        @SuppressWarnings("unchecked")
        Appender<TestEvent> appender = mock(Appender.class);
        aai.addAppender(appender);
        Iterator<Appender<TestEvent>> it = aai.iteratorForAppenders();
        assertTrue(it.hasNext(), "Appender list should contain an element");
        assertSame(appender, it.next(), "Stored appender should be the one added");
        assertFalse(it.hasNext(), "Appender list should contain only one element");
    }

    @Test
    void addAppender_DuplicateAppender_IgnoresSecondAdd() {
        @SuppressWarnings("unchecked")
        Appender<TestEvent> appender = mock(Appender.class);
        aai.addAppender(appender);
        // duplicate
        aai.addAppender(appender);
        int count = 0;
        Iterator<Appender<TestEvent>> it = aai.iteratorForAppenders();
        while (it.hasNext()) {
            assertSame(appender, it.next(), "Only the original appender should be present");
            count++;
        }
        assertEquals(1, count, "Duplicate appender should not increase collection size");
    }

    @Test
    void addAppender_MultipleDistinctAppenders_SizeMatches() {
        @SuppressWarnings("unchecked")
        Appender<TestEvent> appender1 = mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<TestEvent> appender2 = mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<TestEvent> appender3 = mock(Appender.class);
        aai.addAppender(appender1);
        aai.addAppender(appender2);
        aai.addAppender(appender3);
        int count = 0;
        Iterator<Appender<TestEvent>> it = aai.iteratorForAppenders();
        while (it.hasNext()) {
            Appender<TestEvent> a = it.next();
            assertTrue(a == appender1 || a == appender2 || a == appender3, "Unexpected appender instance found");
            count++;
        }
        assertEquals(3, count, "Appender list size should match number of distinct add operations");
    }

    @Test
    void addAppender_FirstSuccessfulAddition_VerifyLookupAndAttachment() {
        DummyAppender appender = new DummyAppender("A");
        aai.addAppender(appender);
        Iterator<Appender<TestEvent>> it = aai.iteratorForAppenders();
        assertTrue(it.hasNext(), "Iterator must have one element");
        assertSame(appender, it.next(), "Stored appender should be the one added");
        assertFalse(it.hasNext(), "Only one appender should be present");
        assertTrue(aai.isAttached(appender), "isAttached should be true for the added appender");
        assertSame(appender, aai.getAppender("A"), "getAppender should return the added appender");
    }

    @Test
    void addAppender_SameNameDifferentInstances_BothStoredLookupReturnsFirst() {
        DummyAppender first = new DummyAppender("X");
        DummyAppender second = new DummyAppender("X");
        aai.addAppender(first);
        aai.addAppender(second);
        int count = 0;
        Iterator<Appender<TestEvent>> it = aai.iteratorForAppenders();
        while (it.hasNext()) {
            Appender<TestEvent> a = it.next();
            assertTrue(a == first || a == second, "Only the two added instances should be present");
            count++;
        }
        assertEquals(2, count, "Both distinct instances with same name must be stored");
        assertTrue(aai.isAttached(first), "First instance should be attached");
        assertTrue(aai.isAttached(second), "Second instance should be attached");
        assertSame(first, aai.getAppender("X"), "getAppender should return the first appender with the given name");
    }

    @Test
    void addAppender_AfterDetachAndStopAllAppenders_StateIsClean() {
        DummyAppender init = new DummyAppender("Init");
        DummyAppender after = new DummyAppender("After");
        aai.addAppender(init);
        assertTrue(aai.isAttached(init), "Initial appender must be attached before detach");
        aai.detachAndStopAllAppenders();
        assertNull(aai.iteratorForAppenders(), "Iterator should be null after all detach");
        assertFalse(aai.isAttached(init), "Initial appender should no longer be attached");
        aai.addAppender(after);
        Iterator<Appender<TestEvent>> it = aai.iteratorForAppenders();
        assertNotNull(it, "Iterator must not be null after adding new appender");
        assertTrue(it.hasNext(), "Iterator should contain the newly added appender");
        assertSame(after, it.next(), "Only the new appender should be present");
        assertFalse(it.hasNext(), "No other appender should be present");
        assertFalse(aai.isAttached(init), "Old appender still not attached");
        assertTrue(aai.isAttached(after), "New appender must be attached");
    }

    @Test
    void addAppender_LargeNumberOfAppenders_StressTest() {
        final int COUNT = 100;
        List<DummyAppender> list = new ArrayList<>(COUNT);
        for (int i = 0; i < COUNT; i++) {
            DummyAppender app = new DummyAppender("A" + i);
            list.add(app);
            aai.addAppender(app);
        }
        Iterator<Appender<TestEvent>> it = aai.iteratorForAppenders();
        int idx = 0;
        while (it.hasNext()) {
            Appender<TestEvent> a = it.next();
            assertSame(list.get(idx), a, "Appender at position " + idx + " should match the one added");
            assertTrue(aai.isAttached(a), "Appender " + idx + " must be attached");
            idx++;
        }
        assertEquals(COUNT, idx, "Iterator must yield exactly " + COUNT + " appenders");
    }
}