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
import ch.qos.logback.core.AppenderBase;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppenderAttachableImpl_addAppender_Test {

    private AppenderAttachableImpl<TestEvent> aai;

    /**
     * The list of attached appenders. It is lazily created when the first appender
     * is added. After {@link #detachAndStopAllAppenders()} the reference is set to
     * {@code null} to signal that there are no attached appenders.
     */
//     private List<Appender<E>> appenderList;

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
    private static class DummyAppender extends AppenderBase<TestEvent> {

        DummyAppender(String name) {
            setName(name);
        }

        @Override
        protected void append(TestEvent event) {
            // No‑op – we only care about attachment semantics.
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
        // Verify that the internal collection now contains exactly one element.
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
        // Count elements via iterator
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
        // Verify that three distinct appenders are present.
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
        // iterator should contain exactly this appender
        Iterator<Appender<TestEvent>> it = aai.iteratorForAppenders();
        assertTrue(it.hasNext(), "Iterator must have one element");
        assertSame(appender, it.next(), "Stored appender should be the one added");
        assertFalse(it.hasNext(), "Only one appender should be present");
        // isAttached should return true
        assertTrue(aai.isAttached(appender), "isAttached should be true for the added appender");
        // getAppender by name should return the same instance
        assertSame(appender, aai.getAppender("A"), "getAppender should return the added appender");
    }

    @Test
    void addAppender_SameNameDifferentInstances_BothStoredLookupReturnsFirst() {
        DummyAppender first = new DummyAppender("X");
        // same name, different instance
        DummyAppender second = new DummyAppender("X");
        aai.addAppender(first);
        aai.addAppender(second);
        // Size must be 2 because addIfAbsent checks identity, not name
        int count = 0;
        Iterator<Appender<TestEvent>> it = aai.iteratorForAppenders();
        while (it.hasNext()) {
            Appender<TestEvent> a = it.next();
            assertTrue(a == first || a == second, "Only the two added instances should be present");
            count++;
        }
        assertEquals(2, count, "Both distinct instances with same name must be stored");
        // Both are attached
        assertTrue(aai.isAttached(first), "First instance should be attached");
        assertTrue(aai.isAttached(second), "Second instance should be attached");
        // getAppender returns the first occurrence (the one added first)
        assertSame(first, aai.getAppender("X"), "getAppender should return the first appender with the given name");
    }

    @Test
    void addAppender_AfterDetachAndStopAllAppenders_StateIsClean() {
        DummyAppender init = new DummyAppender("Init");
        DummyAppender after = new DummyAppender("After");
        // add initial appender
        aai.addAppender(init);
        assertTrue(aai.isAttached(init), "Initial appender must be attached before detach");
        // clear all
        aai.detachAndStopAllAppenders();
        // after detach the iterator must be empty and isAttached false
        assertNull(aai.iteratorForAppenders(), "Iterator should be null after all detach");
        assertFalse(aai.isAttached(init), "Initial appender should no longer be attached");
        // add a new appender after the clear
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
        // add 100 distinct appenders
        for (int i = 0; i < COUNT; i++) {
            DummyAppender app = new DummyAppender("A" + i);
            list.add(app);
            aai.addAppender(app);
        }
        // verify iterator size and order
        Iterator<Appender<TestEvent>> it = aai.iteratorForAppenders();
        int idx = 0;
        while (it.hasNext()) {
            Appender<TestEvent> a = it.next();
            assertSame(list.get(idx), a, "Appender at position " + idx + " should match the one added");
            // each should be reported as attached
            assertTrue(aai.isAttached(a), "Appender " + idx + " must be attached");
            idx++;
        }
        assertEquals(COUNT, idx, "Iterator must yield exactly " + COUNT + " appenders");
    }

    /**
     * Attach an appender. If the appender is already present (by identity) it will
     * not be added again.
     *
     * @param newAppender the appender to attach
     * @throws IllegalArgumentException if {@code newAppender} is {@code null}
     */
//     @Override
//     public void addAppender(Appender<E> newAppender) {
//         if (newAppender == null) {
//             throw new IllegalArgumentException("Null argument disallowed");
//         }
//         // lazily initialise the list
//         if (appenderList == null) {
//             appenderList = new CopyOnWriteArrayList<>();
//         }
//         // add only if the exact instance is not already present
//         boolean alreadyPresent = false;
//         for (Appender<E> a : appenderList) {
//             if (a == newAppender) {
//                 alreadyPresent = true;
//                 break;
//             }
//         }
//         if (!alreadyPresent) {
//             appenderList.add(newAppender);
//         }
//     }

    /**
     * Detach and stop all attached appenders. After this call the internal list is
     * cleared and set to {@code null}, making {@link #iteratorForAppenders()} return
     * {@code null}.
     */
//     @Override
//     public void detachAndStopAllAppenders() {
//         if (appenderList == null) {
//             return;
//         }
//         // Stop each appender that implements LifeCycle
//         for (Appender<E> a : appenderList) {
//             if (a instanceof LifeCycle) {
//                 ((LifeCycle) a).stop();
//             }
//         }
//         // Clear the list and discard the reference
//         appenderList.clear();
//         appenderList = null;
//     }

    /**
     * Return an iterator over the attached appenders, or {@code null} if there are
     * none.
     *
     * @return an iterator, or {@code null} when no appenders are attached
     */
//     @Override
//     public Iterator<Appender<E>> iteratorForAppenders() {
//         if (appenderList == null || appenderList.isEmpty()) {
//             return null;
//         }
//         return appenderList.iterator();
//     }

    /**
     * Checks whether the supplied appender is attached.
     *
     * @param appender the appender to check
     * @return {@code true} if the appender is attached, {@code false} otherwise
     */
//     @Override
//     public boolean isAttached(Appender<E> appender) {
//         if (appenderList == null) {
//             return false;
//         }
//         for (Appender<E> a : appenderList) {
//             if (a == appender) {
//                 return true;
//             }
//         }
//         return false;
//     }

    /**
     * Retrieve an attached appender by name. The first appender with a matching
     * name is returned, or {@code null} if none match.
     *
     * @param name the name of the appender to find
     * @return the matching appender, or {@code null}
     */
//     @Override
//     public Appender<E> getAppender(String name) {
//         if (name == null || appenderList == null) {
//             return null;
//         }
//         for (Appender<E> a : appenderList) {
//             if (name.equals(a.getName())) {
//                 return a;
//             }
//         }
//         return null;
//     }
}