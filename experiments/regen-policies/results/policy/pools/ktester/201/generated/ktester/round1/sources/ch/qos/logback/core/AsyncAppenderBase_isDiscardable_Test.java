import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
// only if needed elsewhere; otherwise remove
import javax.naming.NamingException;

class AsyncAppenderBase_isDiscardable_Test {

    private TestableAsyncAppender baseAppender;

    private LossyAsyncAppender lossyAppender;

    /**
     * Simple subclass exposing the protected {@code isDiscardable} method.
     */
//     static class TestableAsyncAppender extends AsyncAppenderBase<Integer> {

        /**
         * Public wrapper used by the test cases.
         */
//         boolean callIsDiscardable(Integer i) {
//             return super.isDiscardable(i);
//         }
    }

    /**
     * Subclass that discards every integer divisible by 3 (mirrors the original
     * lossy implementation used in Logback's own test suite).
     */
//     static class LossyAsyncAppender extends AsyncAppenderBase<Integer> {

//         @Override
//         protected boolean isDiscardable(Integer i) {
//             return (i % 3) == 0;
//         }

        /**
         * Public wrapper for the protected method – convenient for testing.
         */
//         boolean callIsDiscardable(Integer i) {
//             return super.isDiscardable(i);
//         }
    }

    /**
     * Simple user‑defined class used in one of the parameterised tests.
     */
    static class CustomObject {

        @Override
        public String toString() {
            return "CustomObject";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create fresh instances before each test to avoid state leakage.
        baseAppender = new TestableAsyncAppender();
        lossyAppender = new LossyAsyncAppender();
        // The AsyncAppenderBase expects a Context, but the isDiscardable logic
        // does not depend on it. Providing a minimal Context avoids NPEs if the
        // base class accesses it later.
//         Context context = new ContextBase();
        baseAppender.setContext(context);
        lossyAppender.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appenders are stopped after each test – good practice,
        // though not strictly required for the isDiscardable tests.
//         if (baseAppender.isStarted()) {
//             baseAppender.stop();
        }
//         if (lossyAppender.isStarted()) {
//             lossyAppender.stop();
        }
    }

    private static Stream<Arguments> provideBaseBehaviourCases() {
        return Stream.of(Arguments.of(null, false), Arguments.of("sample event", false));
    }

//     private static Stream<Arguments> provideDiscardingThresholdCases() {
//         return Stream.of(Arguments.of(10, "any event"), Arguments.of(AsyncAppenderBase.UNDEFINED, "another event"));
//     }

    private static Stream<Arguments> provideLifecycleCases() {
        return Stream.of(Arguments.of("start", "event after start"), Arguments.of("stop", "event after stop"));
    }

    private static Stream<Arguments> provideDiverseEventObjects() {
        return Stream.of(Arguments.of(12345), Arguments.of(new int[] { 1, 2, 3 }), Arguments.of(Map.of("key", "value")), Arguments.of(new CustomObject()));
    }

    /**
     * Invokes the protected {@code isDiscardable} method via reflection for
     * event objects that are not of type {@code Integer}. This keeps the test
     * class type‑safe while still exercising the method with arbitrary objects.
     *
     * @param appender
     * 		the AsyncAppenderBase instance
     * @param event
     * 		the event object to test
     * @return the boolean result of {@code isDiscardable(event)}
     */
//     private static boolean invokeIsDiscardableViaReflection(AsyncAppenderBase<?> appender, Object event) {
//         try {
//             var method = AsyncAppenderBase.class.getDeclaredMethod("isDiscardable", Object.class);
//             method.setAccessible(true);
//             return (boolean) method.invoke(appender, event);
//         } catch (Exception e) {
//             throw new RuntimeException("Reflection failed while invoking isDiscardable", e);
//         }
//     }

    @Test
    @DisplayName("Base AsyncAppenderBase should never discard events")
    void baseIsDiscardableAlwaysFalse() {
        // The base implementation always returns false, regardless of input.
        assertFalse(baseAppender.callIsDiscardable(null), "null should not be discardable");
        assertFalse(baseAppender.callIsDiscardable(0), "0 should not be discardable");
        assertFalse(baseAppender.callIsDiscardable(42), "42 should not be discardable");
    }

    @Test
    @DisplayName("LossyAsyncAppender discards multiples of three")
    void lossyDiscardableMultiplesOfThree() {
        // Values divisible by 3 must be reported as discardable.
        assertTrue(lossyAppender.callIsDiscardable(0), "0 is divisible by 3");
        assertTrue(lossyAppender.callIsDiscardable(3), "3 is divisible by 3");
        assertTrue(lossyAppender.callIsDiscardable(6), "6 is divisible by 3");
        assertTrue(lossyAppender.callIsDiscardable(99), "99 is divisible by 3");
    }

    @Test
    @DisplayName("LossyAsyncAppender does NOT discard non‑multiples of three")
    void lossyDoesNotDiscardNonMultiples() {
        // Values not divisible by 3 must not be discardable.
        assertFalse(lossyAppender.callIsDiscardable(1), "1 is not divisible by 3");
        assertFalse(lossyAppender.callIsDiscardable(2), "2 is not divisible by 3");
        assertFalse(lossyAppender.callIsDiscardable(4), "4 is not divisible by 3");
        assertFalse(lossyAppender.callIsDiscardable(10), "10 is not divisible by 3");
        assertFalse(lossyAppender.callIsDiscardable(-5), "-5 is not divisible by 3");
    }

    /**
     * --------------------------------------------------------------------
     *  Group: isDiscardable method behavior
     *  -----------------------------------------------------------------
     */
    @ParameterizedTest(name = "{index} => event={0}, expected={1}")
    @MethodSource("provideBaseBehaviourCases")
    @DisplayName("Base implementation always returns false")
    void baseImplementationBehaviour(Object event, boolean expected) {
        boolean result;
        if (event instanceof Integer) {
            result = baseAppender.callIsDiscardable((Integer) event);
        } else {
            result = invokeIsDiscardableViaReflection(baseAppender, event);
        }
        assertEquals(expected, result, () -> "isDiscardable should return " + expected + " for event: " + event);
    }

    /**
     * --------------------------------------------------------------------
     *  Group: isDiscardable unaffected by discardingThreshold
     *  -----------------------------------------------------------------
     */
//     @ParameterizedTest(name = "{index} => threshold={0}, event={1}")
//     @MethodSource("provideDiscardingThresholdCases")
//     @DisplayName("Discarding threshold does not influence base isDiscardable")
//     void discardingThresholdHasNoEffect(int threshold, Object event) {
//         baseAppender.setDiscardingThreshold(threshold);
//         boolean result = (event instanceof Integer) ? baseAppender.callIsDiscardable((Integer) event) : invokeIsDiscardableViaReflection(baseAppender, event);
//         assertFalse(result, "Base appender must never discard, even with threshold=" + threshold);
//     }

    /**
     * --------------------------------------------------------------------
     *  Group: isDiscardable unaffected by neverBlock flag
     *  -----------------------------------------------------------------
     */
//     @Test
//     @DisplayName("neverBlock flag does not affect discardability")
//     void neverBlockFlagIrrelevant() {
//         baseAppender.setNeverBlock(true);
//         assertFalse(baseAppender.callIsDiscardable(123), "Base implementation must ignore neverBlock flag");
//     }

    /**
     * --------------------------------------------------------------------
     *  Group: isDiscardable after lifecycle start/stop
     *  -----------------------------------------------------------------
     */
//     @ParameterizedTest(name = "{index} => lifecycle={0}, event={1}")
//     @MethodSource("provideLifecycleCases")
//     @DisplayName("Lifecycle start/stop does not change discardability")
//     void lifecycleDoesNotChangeDiscardability(String lifecycle, Object event) {
//         if ("start".equals(lifecycle)) {
//             baseAppender.start();
//         } else if ("stop".equals(lifecycle)) {
//             baseAppender.stop();
//         }
//         boolean result = (event instanceof Integer) ? baseAppender.callIsDiscardable((Integer) event) : invokeIsDiscardableViaReflection(baseAppender, event);
//         assertFalse(result, "After " + lifecycle + "(), isDiscardable must still be false");
//     }

    /**
     * --------------------------------------------------------------------
     *  Group: isDiscardable with diverse event object types
     *  -----------------------------------------------------------------
     */
    @ParameterizedTest(name = "{index} => event={0}")
    @MethodSource("provideDiverseEventObjects")
    @DisplayName("Base implementation returns false for any event type")
    void diverseEventTypes(Object event) {
        boolean result = (event instanceof Integer) ? baseAppender.callIsDiscardable((Integer) event) : invokeIsDiscardableViaReflection(baseAppender, event);
        assertFalse(result, "Event of type " + event.getClass().getSimpleName() + " must not be discardable");
    }

    /**
     * --------------------------------------------------------------------
     *  Group: isDiscardable with null after configuration changes
     *  -----------------------------------------------------------------
     */
//     @Test
//     @DisplayName("Null event remains non‑discardable after various config changes")
//     void nullEventAfterVariousConfigs() {
//         // Apply a mixture of configuration changes.
//         baseAppender.setQueueSize(512);
//         baseAppender.setDiscardingThreshold(20);
//         baseAppender.setNeverBlock(true);
//         // also test while started
//         baseAppender.start();
//         assertFalse(baseAppender.callIsDiscardable(null), "Even after config changes, null must not be discardable");
//         // and after stop
//         baseAppender.stop();
//         assertFalse(baseAppender.callIsDiscardable(null), "Even after stop, null must not be discardable");
//     }
}