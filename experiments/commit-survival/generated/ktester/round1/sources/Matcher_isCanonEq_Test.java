package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.function.Consumer;

@ExtendWith(MockitoExtension.class)
// allows non‑static @MethodSource methods
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class Matcher_isCanonEq_Test {

    private Matcher matcher;

    private Context context;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Matcher for each test
        context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
        matcher.setName("canonEqMatcher");
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests
        matcher = null;
        context = null;
    }

    private static Stream<Arguments> unrelatedSettersProvider() {
        return Stream.of(Arguments.of(true, (Consumer<Matcher>) m -> {
            m.setCaseSensitive(false);
            m.setUnicodeCase(true);
            m.setRegex(".*");
            m.setName("other");
        }), Arguments.of(false, (Consumer<Matcher>) m -> {
            m.setCaseSensitive(true);
            m.setUnicodeCase(false);
            m.setRegex("[a-z]+");
            m.setName("another");
        }));
    }

    private static Stream<Arguments> toggleSequenceProvider() {
        return Stream.of(// false final value
        Arguments.of(false, (Consumer<Matcher>) m -> {
            m.setCanonEq(true);
            m.setCaseSensitive(false);
            m.setCanonEq(false);
            m.setUnicodeCase(true);
        }), // true final value
        Arguments.of(true, (Consumer<Matcher>) m -> {
            m.setCanonEq(false);
            m.setRegex(".*");
            m.setCanonEq(true);
            m.setName("myMatcher");
        }));
    }

    @Test
    @DisplayName("Default canonEq value should be false")
    void defaultCanonEqIsFalse() {
        // given – matcher is freshly created in setupBeforeEach
        // when
        boolean result = matcher.isCanonEq();
        // then
        assertFalse(result, "canonEq should be false by default");
    }

    @Test
    @DisplayName("Setting canonEq to true should be reflected by isCanonEq()")
    void setCanonEqTrue() {
        // given
        matcher.setCanonEq(true);
        // when
        boolean result = matcher.isCanonEq();
        // then
        assertTrue(result, "canonEq should be true after setting it to true");
    }

    @Test
    @DisplayName("Setting canonEq to false after true should revert to false")
    void toggleCanonEq() {
        // given
        matcher.setCanonEq(true);
        assertTrue(matcher.isCanonEq(), "Pre‑condition: canonEq should be true");
        // when
        matcher.setCanonEq(false);
        boolean result = matcher.isCanonEq();
        // then
        assertFalse(result, "canonEq should be false after setting it to false");
    }

    @ParameterizedTest(name = "[{index}] canonEq={0}")
    @CsvSource({ "true", "false" })
    @DisplayName("Repeated calls to isCanonEq() must be idempotent")
    void idempotentCalls(boolean expected) {
        // given
        matcher.setCanonEq(expected);
        // when / then – call three times, all must match the expected value
        assertEquals(expected, matcher.isCanonEq(), "First call should match expected");
        assertEquals(expected, matcher.isCanonEq(), "Second call should match expected");
        assertEquals(expected, matcher.isCanonEq(), "Third call should match expected");
    }

//     @ParameterizedTest(name = "canonEq={0} after unrelated setters")
//     @MethodSource("unrelatedSettersProvider")
//     @DisplayName("Other setters must not change canonEq")
//     void interactionWithOtherSetters(boolean expected, Runnable unrelatedSetters) {
//         // given
//         matcher.setCanonEq(expected);
//         // when – invoke unrelated setters
//         unrelatedSetters.accept(matcher);
//         // then
//         assertEquals(expected, matcher.isCanonEq(), "canonEq should remain " + expected + " after unrelated setters");
//     }

    @ParameterizedTest(name = "setCanonEq({0}) three times")
    @CsvSource({ "true", "false" })
    @DisplayName("Repeated identical setCanonEq calls are idempotent")
    void repeatedIdenticalAssignments(boolean value) {
        // given – call setCanonEq three times with the same value
        matcher.setCanonEq(value);
        matcher.setCanonEq(value);
        matcher.setCanonEq(value);
        // when
        boolean result = matcher.isCanonEq();
        // then
        assertEquals(value, result, "After three identical assignments, isCanonEq() must return " + value);
    }

    @ParameterizedTest(name = "canonEq={0} across start/stop")
    @CsvSource({ "true", "false" })
    @DisplayName("Lifecycle start/stop must not change canonEq")
    void lifecycleDoesNotAffectCanonEq(boolean expected) {
        // given
        matcher.setCanonEq(expected);
        // when – transition through start/stop
        matcher.start();
        matcher.stop();
        // then
        assertEquals(expected, matcher.isCanonEq(), "canonEq should stay " + expected + " after lifecycle calls");
    }

//     @ParameterizedTest(name = "final canonEq={0} after mixed sequence")
//     @MethodSource("toggleSequenceProvider")
//     @DisplayName("Last explicit setCanonEq determines final state despite interleaved setters")
//     void toggleSequenceWithInterleavedSetters(boolean expected, Runnable sequence) {
//         // when – execute the mixed configuration sequence
//         sequence.accept(matcher);
//         // then – verify the final canonEq matches the last explicit setCanonEq call
//         assertEquals(expected, matcher.isCanonEq(), "After the mixed sequence, isCanonEq() must be " + expected);
//     }
}