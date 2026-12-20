package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.*;
import java.util.stream.Stream;
// <-- added
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class CompositeConverter_setChildConverter_Test {

    private TestCompositeConverter converterUnderTest;

    @Mock
    private Converter<Object> mockChildConverter;

    /**
     * Concrete implementation of the abstract class so we can instantiate it.
     */
    private static class TestCompositeConverter extends CompositeConverter<Object> {

        @Override
        public String convert(Object event) {
            // Not needed for this test suite
            return null;
        }

        @Override
        protected String transform(Object event, String in) {
            // Not needed for this test suite
            return null;
        }
    }

    /**
     * Simple concrete Converter implementation used in the tests.
     */
    private static class DummyConverter extends Converter<Object> {

        private final String name;

        DummyConverter() {
            this.name = "";
        }

        DummyConverter(String name) {
            this.name = name;
        }

        @Override
        public String convert(Object event) {
            return name;
        }

        @Override
        public String toString() {
            return "DummyConverter{" + name + '}';
        }
    }

    /**
     * Another concrete Converter implementation for replacement tests.
     */
    private static class AnotherDummyConverter extends Converter<Object> {

        @Override
        public String convert(Object event) {
            return "another";
        }
    }

    /**
     * Converter that records whether {@code toString()} has been invoked.
     * Used to verify that {@code setChildConverter} does not cause side‑effects.
     */
    private static class SideEffectConverter extends DummyConverter {

        private int toStringCalls = 0;

        @Override
        public String toString() {
            toStringCalls++;
            return super.toString();
        }

        int getToStringCalls() {
            return toStringCalls;
        }
    }

    private static class ArgumentsHolder {

        final Converter<Object> child;

        ArgumentsHolder(Converter<Object> child, String dummy) {
            this.child = child;
        }

        @Override
        public String toString() {
            return child == null ? "null" : child.getClass().getSimpleName();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a fresh instance of the concrete CompositeConverter.
        converterUnderTest = new TestCompositeConverter();
        // mockChildConverter is injected by MockitoExtension.
    }

    /* --------------------------------------------------------------------- *
     *  Parameterised tests covering null / non‑null and mock cases.
     * --------------------------------------------------------------------- */
//     private static Stream<ArgumentsHolder> provideChildConverters() {
//         return Stream.of(Arguments.of(new ArgumentsHolder(new DummyConverter(), "non‑null DummyConverter should be stored"), "non‑null DummyConverter should be stored"), Arguments.of(new ArgumentsHolder(null, "null child should be stored as null"), "null child should be stored as null"), Arguments.of(new ArgumentsHolder(mock(Converter.class), "Mockito mock should be accepted"), "Mockito mock should be accepted"));
//     }

    @Test
    @DisplayName("setChildConverter should store the provided child converter")
    void shouldStoreChildConverter() {
        // WHEN: the child converter is set.
        converterUnderTest.setChildConverter(mockChildConverter);
        // THEN: the getter returns the same instance that was supplied.
        assertSame(mockChildConverter, converterUnderTest.getChildConverter(), "The child converter set via setChildConverter should be retrievable via getChildConverter");
    }

    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("provideChildConverters")
    @DisplayName("setChildConverter stores various kinds of child converters")
    void parameterisedStoreTest(ArgumentsHolder holder, String description) {
        // WHEN
        converterUnderTest.setChildConverter(holder.child);
        // THEN
        assertSame(holder.child, converterUnderTest.getChildConverter(), "Getter must return exactly the instance supplied to setChildConverter");
    }

    /* --------------------------------------------------------------------- *
     *  Replacement semantics – subsequent calls override previous value.
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("Subsequent setChildConverter calls override previous child")
    void subsequentCallsOverridePrevious() {
        DummyConverter first = new DummyConverter("first");
        AnotherDummyConverter second = new AnotherDummyConverter();
        // first assignment
        converterUnderTest.setChildConverter(first);
        assertSame(first, converterUnderTest.getChildConverter(), "First assignment should be stored");
        // second assignment
        converterUnderTest.setChildConverter(second);
        assertSame(second, converterUnderTest.getChildConverter(), "Second assignment must replace the first one");
    }

    /* --------------------------------------------------------------------- *
     *  Idempotent behaviour – setting the same instance again does not change reference.
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("Setting the same instance again leaves the reference unchanged")
    void sameInstanceReplacement() {
        DummyConverter instance = new DummyConverter("same");
        converterUnderTest.setChildConverter(instance);
        assertSame(instance, converterUnderTest.getChildConverter(), "Initial set must store the instance");
        // set the exact same instance again
        converterUnderTest.setChildConverter(instance);
        assertSame(instance, converterUnderTest.getChildConverter(), "Re‑setting the same instance must not create a new reference");
    }

    /* --------------------------------------------------------------------- *
     *  Null → non‑null transition test.
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("null then non‑null transition works correctly")
    void nullThenNonNullTransition() {
        // set null first
        converterUnderTest.setChildConverter(null);
        assertNull(converterUnderTest.getChildConverter(), "After setting null, getter should return null");
        // now set a real instance
        DummyConverter dummy = new DummyConverter();
        converterUnderTest.setChildConverter(dummy);
        assertSame(dummy, converterUnderTest.getChildConverter(), "After setting a non‑null child, getter must return that instance");
    }

    /* --------------------------------------------------------------------- *
     *  Side‑effect‑free verification.
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("setChildConverter must not invoke any method on the supplied converter")
    void sideEffectFree() {
        SideEffectConverter sideEffect = new SideEffectConverter();
        // pre‑condition: counter is zero
        assertEquals(0, sideEffect.getToStringCalls(), "SideEffectConverter should start with zero toString calls");
        // WHEN: set the converter
        converterUnderTest.setChildConverter(sideEffect);
        // THEN: no side‑effect should have happened
        assertSame(sideEffect, converterUnderTest.getChildConverter(), "Stored instance must be the one we supplied");
        assertEquals(0, sideEffect.getToStringCalls(), "setChildConverter must not call toString (or any other method) on the child");
    }

    /* --------------------------------------------------------------------- *
     *  Concurrency test – two threads assign different converters.
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("Concurrent assignments do not corrupt internal state")
    void concurrentAssignments() throws InterruptedException, ExecutionException {
        DummyConverter childA = new DummyConverter("A");
        DummyConverter childB = new DummyConverter("B");
        // Latch to start both threads at the same time
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService exec = Executors.newFixedThreadPool(2);
        Callable<Void> taskA = () -> {
            ready.countDown();
            start.await();
            converterUnderTest.setChildConverter(childA);
            return null;
        };
        Callable<Void> taskB = () -> {
            ready.countDown();
            start.await();
            converterUnderTest.setChildConverter(childB);
            return null;
        };
        Future<Void> fA = exec.submit(taskA);
        Future<Void> fB = exec.submit(taskB);
        // Ensure both threads are ready
        ready.await();
        // Release them simultaneously
        start.countDown();
        // Wait for completion
        fA.get();
        fB.get();
        exec.shutdownNow();
        // The final stored child must be either A or B, never null or corrupted.
        Converter<Object> finalChild = converterUnderTest.getChildConverter();
        assertTrue(finalChild == childA || finalChild == childB, "After concurrent assignments the stored child should be one of the two instances");
    }
}