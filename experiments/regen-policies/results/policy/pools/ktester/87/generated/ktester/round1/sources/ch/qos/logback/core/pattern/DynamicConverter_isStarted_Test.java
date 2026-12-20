package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_isStarted_Test {

    private TestDynamicConverter converter;

    /**
     * Concrete test implementation of {@link DynamicConverter}.
     */
    private static class TestDynamicConverter extends DynamicConverter<String> {

        @Override
        public void start() {
            // Mimic the typical contract: set the started flag to true.
            this.started = true;
        }

        @Override
        public void stop() {
            // Mimic the typical contract: set the started flag to false.
            this.started = false;
        }

        // Converter declares {@code public abstract String convert(E event)}.
        // The overriding method must therefore be public.
        @Override
        public String convert(String event) {
            // Not exercised by the tests – returning null is acceptable.
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        converter = new TestDynamicConverter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the instance; helps the garbage collector.
        converter = null;
    }

    /**
     * Supplies the edge‑case scenarios described in the JSON document.
     *
     * Each {@link Arguments} contains:
     * <ul>
     *   <li>a {@code List<Action>} describing the sequence of calls,</li>
     *   <li>the expected boolean result of {@code isStarted()},</li>
     *   <li>a short description for readability.</li>
     * </ul>
     */
//     private static Stream<Arguments> edgeCaseProvider() {
//         return Stream.of(// start() twice → still true
//         Arguments.of(List.of(Action.START, Action.START), true, "Calling start() twice consecutively should keep the started flag true"), // stop() then start() → true
//         Arguments.of(List.of(Action.STOP, Action.START), true, "Calling stop() followed by start() should set the started flag to true"), // stop() twice → false
//         Arguments.of(List.of(Action.STOP, Action.STOP), false, "Calling stop() twice in a row should leave the started flag false"), // start(), stop(), stop() → false
//         Arguments.of(List.of(Action.START, Action.STOP, Action.STOP), false, "Calling start(), then stop(), then stop() again should keep the flag false"), // start(), stop(), start() → true
//         Arguments.of(List.of(Action.START, Action.STOP, Action.START), true, "Calling start(), stop(), and then start() again should set the flag to true"));
//     }

    @Test
    @DisplayName("isStarted() should return false before the converter is started")
    void shouldReturnFalseWhenNotStarted() {
        // given – a newly created converter (setup in @BeforeEach)
        // when
        boolean result = converter.isStarted();
        // then
        assertFalse(result, "Converter should not be started initially");
    }

    @Test
    @DisplayName("isStarted() should return true after start() is invoked")
    void shouldReturnTrueAfterStart() {
        // given
        // when
        converter.start();
        // then
        assertTrue(converter.isStarted(), "Converter should be started after calling start()");
    }

    @Test
    @DisplayName("isStarted() should return false after stop() is invoked following start()")
    void shouldReturnFalseAfterStop() {
        // given
        // ensure it is started first
        converter.start();
        // when
        converter.stop();
        // then
        assertFalse(converter.isStarted(), "Converter should not be started after calling stop()");
    }

    @Test
    @DisplayName("Calling stop() on a never‑started converter leaves isStarted() false")
    void stopWithoutStartLeavesFlagFalse() {
        // given – converter has never been started
        // when
        converter.stop();
        // then
        assertFalse(converter.isStarted(), "Calling stop() without a prior start must keep the started flag false");
    }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("edgeCaseProvider")
//     @DisplayName("DynamicConverter.isStarted() edge‑case scenarios")
//     void edgeCaseScenarios(List<Action> actions, boolean expected, String description) {
//         // Execute the supplied action sequence on the fresh converter instance.
//         for (Action a : actions) {
//             switch(a) {
//                 case START ->
//                     converter.start();
//                 case STOP ->
//                     converter.stop();
//             }
//         }
//         // Verify the final state matches the expectation.
//         assertEquals(expected, converter.isStarted(), () -> "After actions %s, expected isStarted() to be %s".formatted(actions, expected));
//     }
}