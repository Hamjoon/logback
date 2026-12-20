package ch.qos.logback.core.boolex;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class EventEvaluatorBase_getName_Test {

    private TestEventEvaluator evaluator;

    /**
     * Concrete test implementation of the abstract class.
     */
    private static class TestEventEvaluator extends EventEvaluatorBase<String> {

        @Override
        public boolean evaluate(String event) {
            // No real evaluation logic needed for the getName() tests.
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        evaluator = new TestEventEvaluator();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no accidental reuse.
        evaluator = null;
    }

    /**
     * Supplies all scenarios described in the JSON test specification.
     *
     * @return a stream of arguments:
     *         description – human‑readable description,
     *         nameToSet   – value passed to {@code setName()} (may be {@code null}),
     *         order       – how {@code start()}/{@code stop()} are ordered relative to {@code setName()},
     *         expected    – the value that {@code getName()} must return (may be {@code null}).
     */
    private static Stream<Arguments> provideGetNameScenarios() {
        String longName = "ThisIsAVeryLongEventEvaluatorNameUsedForTestingPurposes";
        // 10,000 'A's
        String veryLong = "A".repeat(10_000);
        return Stream.of(// -----------------------------------------------------------------
        // Group: EventEvaluatorBase#getName
        // -----------------------------------------------------------------
        Arguments.of("When a new concrete EventEvaluatorBase instance is created and no name has been set, getName() should return null.", null, "none", null), Arguments.of("After calling setName(\"SimpleName\") on the evaluator, getName() should return the exact string that was set.", "SimpleName", "none", "SimpleName"), Arguments.of("If the name is set to an empty string (setName(\"\")), getName() must return an empty string, not null.", "", "none", ""), Arguments.of("When the name consists only of whitespace characters (setName(\"   \")), getName() should return that whitespace string unchanged.", "   ", "none", "   "), Arguments.of("Setting a long, non‑trivial name verifies that getName() correctly returns long strings without truncation.", longName, "none", longName), Arguments.of("Calling start() before getName() must not affect the stored name; after setName(\"StartedName\") and start(), getName() should still return \"StartedName\".", "StartedName", "set-start", "StartedName"), Arguments.of("Similarly, calling stop() does not modify the name; after setName(\"StoppedName\") and stop(), getName() should return \"StoppedName\".", "StoppedName", "set-stop", "StoppedName"), // -----------------------------------------------------------------
        // Group: EventEvaluatorBase#getName - additional scenarios
        // -----------------------------------------------------------------
        Arguments.of("Explicitly set the name to null via setName(null); getName() should return null.", null, "none", null), Arguments.of("Call setName(\"FirstName\") followed by setName(\"SecondName\"); getName() must return the most recent value \"SecondName\".", "SecondName", "set-only", // we only need the last set
        "SecondName"), Arguments.of("Invoke start() first, then setName(\"AfterStart\"); getName() should return \"AfterStart\", confirming that start() does not lock the name.", "AfterStart", "start-set", "AfterStart"), Arguments.of("Invoke stop() first, then setName(\"AfterStop\"); getName() should return \"AfterStop\", confirming that stop() does not lock the name.", "AfterStop", "stop-set", "AfterStop"), Arguments.of("Set the name to a Unicode string containing Japanese characters; getName() must return the exact Unicode string.", "名前テスト", "none", "名前テスト"), Arguments.of("Set the name to a string containing newline and tab escape characters; getName() should preserve those characters unchanged.", "Line1\nLine2\tEnd", "none", "Line1\nLine2\tEnd"), Arguments.of("Set the name to a string with leading and trailing spaces; getName() must return the string with spaces intact, not trimmed.", "  trimmed  ", "none", "  trimmed  "), Arguments.of("Set the name to a string of punctuation and symbols; getName() should return the exact symbol sequence.", "!@#$%^&*()_+", "none", "!@#$%^&*()_+"), Arguments.of("Set the name to an extremely long string (10,000 'A' characters). getName() must return the full string without truncation or performance degradation.", veryLong, "none", veryLong));
    }

    @Test
    void getNameReturnsNullWhenNotSet() {
        // Given: a newly created evaluator with no name assigned.
        // When: getName() is invoked.
        String name = evaluator.getName();
        // Then: the result should be null.
        assertNull(name, "Expected name to be null when not set");
    }

    @Test
    void getNameReturnsValuePreviouslySet() {
        // Given: a name is set on the evaluator.
        String expected = "myEvaluator";
        evaluator.setName(expected);
        // When: getName() is called.
        String actual = evaluator.getName();
        // Then: the returned name matches the one that was set.
        assertEquals(expected, actual, "getName() should return the name that was set via setName()");
    }

    /**
     * Executes the parameterised scenarios defined in {@link #provideGetNameScenarios()}.
     *
     * @param description textual description of the scenario (used only for readability)
     * @param nameToSet   value passed to {@code setName()} (may be {@code null})
     * @param order       ordering of {@code start()}/{@code stop()} relative to {@code setName()}
     * @param expected    the expected result from {@code getName()}
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideGetNameScenarios")
    void getNameVariousScenarios(String description, String nameToSet, String order, String expected) {
        // Apply the ordering requested by the test case.
        switch(order) {
            case "none":
                // simple setName (or no set at all)
                if (nameToSet != null || expected == null) {
                    evaluator.setName(nameToSet);
                }
                break;
            case "set-start":
                evaluator.setName(nameToSet);
                evaluator.start();
                break;
            case "set-stop":
                evaluator.setName(nameToSet);
                evaluator.stop();
                break;
            case "start-set":
                evaluator.start();
                evaluator.setName(nameToSet);
                break;
            case "stop-set":
                evaluator.stop();
                evaluator.setName(nameToSet);
                break;
            case "set-only":
                // Used for the “second name overrides first” case – we only care about the final value.
                evaluator.setName(nameToSet);
                break;
            default:
                throw new IllegalArgumentException("Unsupported order: " + order);
        }
        // Act
        String actual = evaluator.getName();
        // Assert
        if (expected == null) {
            assertNull(actual, description);
        } else {
            assertEquals(expected, actual, description);
        }
    }
}