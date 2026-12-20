import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.Collections;
import java.util.stream.Stream;

@TestInstance(Lifecycle.PER_CLASS)
class AsyncAppenderBase_isDiscardable_Test {

    /**
     * Instance of the class under test that uses the default implementation.
     */
//     private AsyncAppenderBase<Integer> defaultAppender;

//     private LossyAsyncAppender lossyAppender;

    class LocalSelfReferencing {

        LocalSelfReferencing self = this;
    }

//     class LocalSelfReferencing {

        LocalSelfReferencing self = this;
    }

    /**
     * Sub‑class that overrides {@code isDiscardable} to discard multiples of 3.
     */
//     private static class LossyAsyncAppender extends AsyncAppenderBase<Integer> {

//         @Override
//         protected boolean isDiscardable(Integer i) {
//             return (i % 3) == 0;
//         }
    }

    class SelfReferencing {

        SelfReferencing self = this;
    }

    /**
     * Minimal stand‑in for a LogEvent – the content is irrelevant for the test.
     */
    private static class DummyLogEvent {

        private final String level;

        private final String message;

        DummyLogEvent(String level, String message) {
            this.level = level;
            this.message = message;
        }

        @Override
        public String toString() {
            return ((((("DummyLogEvent{level='" + level) + '\'') + ", message='") + message) + '\'') + '}';
        }
    }

//     class LocalSelfReferencing {

        LocalSelfReferencing self = this;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use raw Object type for the default appender – the method does not depend on the generic type.
//         defaultAppender = new AsyncAppenderBase<>();
        lossyAppender = new LossyAsyncAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the async workers are stopped in case a test accidentally starts them.
        if (defaultAppender.isStarted()) {
            defaultAppender.stop();
        }
        if (lossyAppender.isStarted()) {
            lossyAppender.stop();
        }
    }

    static Stream<Arguments> basicBehaviorProvider() {
        // null event, plain String, custom LogEvent, generic Object
        return Stream.of(Arguments.of("null event", null), Arguments.of("plain String event", "simple string event"), Arguments.of("custom LogEvent instance", new DummyLogEvent("INFO", "test message")), Arguments.of("generic Object", new Object()));
    }

    static Stream<Arguments> edgeCaseProvider() {
        // Helper objects
        Object throwingToString = new Object() {

            @Override
            public String toString() {
                throw new RuntimeException("boom");
            }
        };
        // Self‑referencing object
        class LocalSelfReferencing {

            LocalSelfReferencing self = this;
        }
        Object workerInstance = createWorkerViaReflection();
        return Stream.of(Arguments.of("int[] primitive array", new int[] { 1, 2, 3 }), Arguments.of("empty List", Collections.emptyList()), Arguments.of("singleton Map", Collections.singletonMap("key", "value")), Arguments.of("boxed Integer", Integer.valueOf(42)), Arguments.of("object whose toString throws", throwingToString), Arguments.of("internal Worker instance", workerInstance), Arguments.of("self‑referencing object", new LocalSelfReferencing()));
    }

//     static Stream<Arguments> postConfigurationProvider() {
//         return Stream.of(Arguments.of("calling start()", (Runnable) (() -> defaultAppender.start())), Arguments.of("calling stop()", (Runnable) (() -> {
//             // ensure it is started before stopping
//             defaultAppender.start();
//             defaultAppender.stop();
//         })), Arguments.of("setting discardingThreshold to a negative value", (Runnable) (() -> defaultAppender.setDiscardingThreshold(-5))), Arguments.of("setting discardingThreshold to zero", (Runnable) (() -> defaultAppender.setDiscardingThreshold(0))), Arguments.of("setting discardingThreshold to Integer.MAX_VALUE", (Runnable) (() -> defaultAppender.setDiscardingThreshold(Integer.MAX_VALUE))), Arguments.of("setting neverBlock to true", (Runnable) (() -> defaultAppender.setNeverBlock(true))), Arguments.of("changing queueSize to 1024", (Runnable) (() -> defaultAppender.setQueueSize(1024))));
//     }

    /**
     * Creates an instance of the internal {@code Worker} class via reflection.
     * The method returns {@code null} if the class cannot be instantiated – the
     * corresponding test case will simply assert {@code false} on a {@code null}
     * argument, which still satisfies the contract.
     */
//     private static Object createWorkerViaReflection() {
//         try {
//             // AsyncAppenderBase is a generic class; we use the raw type for reflection.
//             Class<?> asyncAppenderClass = AsyncAppenderBase.class;
//             // Find the inner class named "Worker"
//             for (Class<?> inner : asyncAppenderClass.getDeclaredClasses()) {
//                 if ("Worker".equals(inner.getSimpleName())) {
//                     // Worker is a non‑static inner class, so we need an outer instance.
//                     Constructor<?> ctor = inner.getDeclaredConstructor(asyncAppenderClass);
//                     ctor.setAccessible(true);
//                     // Create a dummy outer AsyncAppenderBase instance (raw type)
//                     AsyncAppenderBase<?> dummyOuter = new AsyncAppenderBase<>();
//                     return ctor.newInstance(dummyOuter);
//                 }
//             }
//         } catch (NoSuchMethodException | InstantiationException | IllegalAccessException | InvocationTargetException e) {
//             // Swallow – the test will still be valid because the method under test never uses the object.
//         }
//         return null;
//     }

    @Test
    void defaultImplementationNeverDiscardable() {
        // The base class should never consider an event discardable.
        Assertions.assertFalse(defaultAppender.isDiscardable(0), "Base appender should not discard 0");
        Assertions.assertFalse(defaultAppender.isDiscardable(1), "Base appender should not discard 1");
        Assertions.assertFalse(defaultAppender.isDiscardable(42), "Base appender should not discard 42");
        Assertions.assertFalse(defaultAppender.isDiscardable(null), "Base appender should not discard null");
    }

    @Test
    void lossyAppenderDiscardsMultiplesOfThree() {
        // Verify that the overridden implementation works as documented.
        Assertions.assertTrue(lossyAppender.isDiscardable(0), "0 is a multiple of 3 and should be discardable");
        Assertions.assertTrue(lossyAppender.isDiscardable(3), "3 is a multiple of 3 and should be discardable");
        Assertions.assertTrue(lossyAppender.isDiscardable(6), "6 is a multiple of 3 and should be discardable");
        Assertions.assertFalse(lossyAppender.isDiscardable(1), "1 is not a multiple of 3 and should not be discardable");
        Assertions.assertFalse(lossyAppender.isDiscardable(2), "2 is not a multiple of 3 and should not be discardable");
        Assertions.assertFalse(lossyAppender.isDiscardable(4), "4 is not a multiple of 3 and should not be discardable");
    }

    @Test
    void lossyAppenderHandlesNegativeNumbersCorrectly() {
        // Negative multiples of 3 should also be considered discardable.
        Assertions.assertTrue(lossyAppender.isDiscardable(-3), "-3 is a multiple of 3 and should be discardable");
        Assertions.assertFalse(lossyAppender.isDiscardable(-2), "-2 is not a multiple of 3 and should not be discardable");
    }

    @Test
    void lossyAppenderHandlesNullGracefully() {
        // The overridden method does not guard against null; it will throw NPE.
        // The contract of AsyncAppenderBase does not require null handling, so we assert the exception.
        Assertions.assertThrows(NullPointerException.class, () -> lossyAppender.isDiscardable(null));
    }

    /**
     * Basic behaviour – the default implementation must always return {@code false}
     * regardless of the supplied event object.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("basicBehaviorProvider")
    void defaultAppenderBasicBehavior(String description, Object eventObject) {
        Assertions.assertFalse(defaultAppender.isDiscardable(eventObject), () -> "Expected false for event: " + description);
    }

    /**
     * Edge‑case objects – the method never inspects the argument, so even exotic
     * objects should still yield {@code false}.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("edgeCaseProvider")
    void defaultAppenderEdgeCases(String description, Object eventObject) {
        Assertions.assertFalse(defaultAppender.isDiscardable(eventObject), () -> "Expected false for edge case: " + description);
    }

    /**
     * After lifecycle and configuration changes – the hard‑coded return value must stay {@code false}.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("postConfigurationProvider")
    void defaultAppenderAfterLifecycleAndConfigChanges(String description, Runnable configuration) {
        // Apply the configuration / lifecycle change
        configuration.run();
        // The method must still return false for any event.
        Assertions.assertFalse(defaultAppender.isDiscardable("any event"), () -> "Expected false after " + description);
    }
}