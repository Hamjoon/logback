package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.helpers.NOPAppender;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import ch.qos.logback.core.AppenderBase;

@ExtendWith(MockitoExtension.class)
class AppenderAttachableImpl_addAppender_Test {

    /**
     * The object under test – created fresh for each test method.
     */
    private AppenderAttachableImpl<TestEvent> aai;

    /**
     * Simple placeholder event used by the NOPAppender during tests.
     */
    private static class TestEvent {
        // No state required – NOPAppender ignores the event content.
    }

    /**
     * Appender that defines {@code equals}/{@code hashCode} based on its name.
     */
    private static class NamedAppender extends AppenderBase<TestEvent> {

        NamedAppender(String name) {
            setName(name);
            start();
        }

        @Override
        protected void append(TestEvent event) {
            // No operation – this appender is only used for equality testing.
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof NamedAppender))
                return false;
            NamedAppender that = (NamedAppender) o;
            return Objects.equals(getName(), that.getName());
        }

        @Override
        public int hashCode() {
            return Objects.hash(getName());
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        aai = new AppenderAttachableImpl<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the GC in long test suites.
        aai = null;
    }

    /**
     * Factory for a started NOPAppender with a given name.
     */
    private static NOPAppender<TestEvent> createAppender(String name) {
        NOPAppender<TestEvent> appender = new NOPAppender<>();
        appender.setName(name);
        appender.start();
        return appender;
    }

    /**
     * Returns the current size of the private {@code appenderList} via reflection.
     */
    private int internalListSize() {
        try {
            Field f = AppenderAttachableImpl.class.getDeclaredField("appenderList");
            f.setAccessible(true);
            Object cow = f.get(aai);
            // COWArrayList implements java.util.List, so we can cast safely.
            @SuppressWarnings("unchecked")
            List<Appender<TestEvent>> list = (List<Appender<TestEvent>>) cow;
            return list.size();
        } catch (ReflectiveOperationException e) {
            fail("Unable to access internal appender list via reflection", e);
            // unreachable
            return -1;
        }
    }

    /**
     * Supplies a single argument – the number of distinct appenders for the stress test.
     */
    private static Stream<Arguments> provideAppenderCounts() {
        // Using 10 as per the JSON test case; can be increased for more stress.
        return Stream.of(Arguments.of(10));
    }

    @Test
    @DisplayName("addAppender throws IllegalArgumentException when argument is null")
    void addAppender_nullArgument_throwsException() {
        // GIVEN – a fresh AppenderAttachableImpl (already created in @BeforeEach)
        // WHEN / THEN
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> aai.addAppender(null), "Expected addAppender(null) to throw IllegalArgumentException");
        assertEquals("Null argument disallowed", thrown.getMessage());
    }

    @Test
    @DisplayName("addAppender successfully registers a new appender")
    void addAppender_successfulRegistration() {
        // GIVEN
        NOPAppender<TestEvent> appender = new NOPAppender<>();
        appender.setName("first");
        appender.start();
        // WHEN
        aai.addAppender(appender);
        // THEN – the appender can be retrieved by name
        Appender<TestEvent> retrieved = aai.getAppender("first");
        assertNotNull(retrieved, "Appender should be retrievable after addition");
        assertSame(appender, retrieved, "Retrieved appender must be the same instance added");
        // AND – appendLoopOnAppenders reports exactly one invocation
        TestEvent event = new TestEvent();
        int loopCount = aai.appendLoopOnAppenders(event);
        assertEquals(1, loopCount, "appendLoopOnAppenders should have invoked the single appender");
    }

    @Test
    @DisplayName("addAppender does not duplicate an already attached appender")
    void addAppender_duplicateIsIgnored() {
        // GIVEN
        NOPAppender<TestEvent> appender = new NOPAppender<>();
        appender.setName("dup");
        appender.start();
        // Attach the same instance twice
        aai.addAppender(appender);
        // second call should be ignored
        aai.addAppender(appender);
        // WHEN
        TestEvent event = new TestEvent();
        int loopCount = aai.appendLoopOnAppenders(event);
        // THEN – only one invocation should have occurred
        assertEquals(1, loopCount, "Duplicate appender should not increase the loop count");
        // AND – iterator should contain exactly one element
        int iteratorSize = 0;
        for (Appender<TestEvent> a : (Iterable<Appender<TestEvent>>) () -> aai.iteratorForAppenders()) {
            iteratorSize++;
            assertSame(appender, a, "The iterator must return the original appender instance");
        }
        assertEquals(1, iteratorSize, "Iterator should contain exactly one appender");
    }

    @Test
    @DisplayName("addAppender can handle multiple distinct appenders")
    void addAppender_multipleDistinctAppenders() {
        // GIVEN
        NOPAppender<TestEvent> first = new NOPAppender<>();
        first.setName("first");
        first.start();
        NOPAppender<TestEvent> second = new NOPAppender<>();
        second.setName("second");
        second.start();
        // WHEN
        aai.addAppender(first);
        aai.addAppender(second);
        // THEN – both appenders are reachable by name
        assertSame(first, aai.getAppender("first"));
        assertSame(second, aai.getAppender("second"));
        // AND – appendLoopOnAppenders reports two invocations
        TestEvent event = new TestEvent();
        int loopCount = aai.appendLoopOnAppenders(event);
        assertEquals(2, loopCount, "Two distinct appenders should result in loop count of 2");
    }

    @Test
    @DisplayName("Adding a single valid appender registers it correctly")
    void addAppender_singleValidAppender_isAttached() {
        NOPAppender<TestEvent> appender = createAppender("appenderA");
        aai.addAppender(appender);
        // public API checks
        assertTrue(aai.isAttached(appender), "Appender should be reported as attached");
        assertSame(appender, aai.getAppender("appenderA"), "Getter by name must return the same instance");
        // internal size verification
        assertEquals(1, internalListSize(), "Internal list size must be 1 after single addition");
        // appendLoopOnAppenders should invoke exactly one appender
        TestEvent event = new TestEvent();
        assertEquals(1, aai.appendLoopOnAppenders(event), "appendLoopOnAppenders must return 1");
    }

    @Test
    @DisplayName("Adding a different appender after one is already attached")
    void addAppender_addDifferentAfterOneAttached() {
        NOPAppender<TestEvent> first = createAppender("appenderA");
        NOPAppender<TestEvent> second = createAppender("appenderB");
        aai.addAppender(first);
        aai.addAppender(second);
        assertEquals(2, internalListSize(), "List size must be 2 after adding two distinct appenders");
        assertTrue(aai.isAttached(first), "First appender must be attached");
        assertTrue(aai.isAttached(second), "Second appender must be attached");
        // order check – iterator should return first then second
        Iterator<Appender<TestEvent>> it = aai.iteratorForAppenders();
        assertSame(first, it.next(), "First iterator element must be the first added appender");
        assertSame(second, it.next(), "Second iterator element must be the second added appender");
        assertFalse(it.hasNext(), "No more elements expected");
    }

    @Test
    @DisplayName("Iterator preserves insertion order of distinct appenders")
    void addAppender_orderPreservation() {
        NOPAppender<TestEvent> a = createAppender("A");
        NOPAppender<TestEvent> b = createAppender("B");
        NOPAppender<TestEvent> c = createAppender("C");
        aai.addAppender(a);
        aai.addAppender(b);
        aai.addAppender(c);
        List<Appender<TestEvent>> iterated = new ArrayList<>();
        aai.iteratorForAppenders().forEachRemaining(iterated::add);
        assertEquals(Arrays.asList(a, b, c), iterated, "Iterator must return appenders in insertion order");
    }

    @Test
    @DisplayName("Adding distinct instances that are equal (by name) does not duplicate")
    void addAppender_equalInstancesNotDuplicated() {
        NamedAppender appender1 = new NamedAppender("Same");
        // equals() returns true
        NamedAppender appender2 = new NamedAppender("Same");
        aai.addAppender(appender1);
        // should be ignored because equals() matches
        aai.addAppender(appender2);
        assertEquals(1, internalListSize(), "List size must stay 1 when equal instances are added");
        assertTrue(aai.isAttached(appender1), "First instance must be attached");
        // second instance is considered duplicate – isAttached may return false because it's not stored
        assertFalse(aai.isAttached(appender2), "Second equal instance should not be attached");
    }

    @Test
    @DisplayName("detachAndStopAllAppenders clears the internal list; subsequent add works")
    void addAppender_afterDetachAndStopAll() {
        NOPAppender<TestEvent> a = createAppender("A");
        NOPAppender<TestEvent> b = createAppender("B");
        NOPAppender<TestEvent> c = createAppender("C");
        aai.addAppender(a);
        aai.addAppender(b);
        aai.addAppender(c);
        // Ensure they are attached before detaching
        assertEquals(3, internalListSize(), "Pre‑condition: three appenders attached");
        aai.detachAndStopAllAppenders();
        assertEquals(0, internalListSize(), "All appenders must be cleared after detachAndStopAllAppenders");
        assertFalse(aai.isAttached(a), "Appender A should no longer be attached");
        assertFalse(aai.isAttached(b), "Appender B should no longer be attached");
        assertFalse(aai.isAttached(c), "Appender C should no longer be attached");
        // Add a new appender after the clear
        NOPAppender<TestEvent> d = createAppender("D");
        aai.addAppender(d);
        assertEquals(1, internalListSize(), "List size must be 1 after adding a new appender post‑clear");
        assertTrue(aai.isAttached(d), "Newly added appender must be attached");
    }

    @ParameterizedTest(name = "Stress test with {0} distinct appenders")
    @MethodSource("provideAppenderCounts")
    @DisplayName("Stress test: adding many distinct appenders")
    void addAppender_stressManyDistinct(int count) {
        List<NOPAppender<TestEvent>> appenders = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            NOPAppender<TestEvent> app = createAppender("appender" + i);
            appenders.add(app);
            aai.addAppender(app);
        }
        assertEquals(count, internalListSize(), "Internal list size must match number of distinct appenders added");
        for (NOPAppender<TestEvent> app : appenders) {
            assertTrue(aai.isAttached(app), "Appender " + app.getName() + " should be attached");
        }
        // Verify iterator yields exactly 'count' elements in insertion order
        List<Appender<TestEvent>> iterated = new ArrayList<>();
        aai.iteratorForAppenders().forEachRemaining(iterated::add);
        assertEquals(count, iterated.size(), "Iterator must contain exactly " + count + " elements");
        assertEquals(appenders, iterated, "Iterator order must match insertion order");
    }

    @Test
    @DisplayName("Re‑adding an appender after it has been detached by reference")
    void addAppender_reAddAfterDetachByReference() {
        NOPAppender<TestEvent> a = createAppender("A");
        NOPAppender<TestEvent> b = createAppender("B");
        aai.addAppender(a);
        aai.addAppender(b);
        assertEquals(2, internalListSize(), "Two appenders should be attached initially");
        // Detach appender A via reference
        boolean detached = aai.detachAppender(a);
        assertTrue(detached, "detachAppender should return true for a present appender");
        assertEquals(1, internalListSize(), "List size must be 1 after detaching appender A");
        assertFalse(aai.isAttached(a), "Appender A should no longer be attached");
        // Re‑add the same instance A
        aai.addAppender(a);
        assertEquals(2, internalListSize(), "List size must be 2 after re‑adding the previously detached appender");
        assertTrue(aai.isAttached(a), "Appender A must be attached again");
        assertTrue(aai.isAttached(b), "Appender B must still be attached");
    }
}
