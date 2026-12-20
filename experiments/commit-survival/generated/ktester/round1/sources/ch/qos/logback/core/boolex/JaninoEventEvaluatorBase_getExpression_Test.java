package ch.qos.logback.core.boolex;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class JaninoEventEvaluatorBase_getExpression_Test {

    private TestEvaluator evaluator;

    /**
     * Concrete subclass used only for testing the base‑class behaviour.
     */
    private static class TestEvaluator extends JaninoEventEvaluatorBase<Object> {

        @Override
        protected String getDecoratedExpression() {
            // simple pass‑through
            return getExpression();
        }

        @Override
        protected String[] getParameterNames() {
            return new String[0];
        }

        @Override
        protected Class<?>[] getParameterTypes() {
            return new Class[0];
        }

        @Override
        protected Object[] getParameterValues(Object event) {
            return new Object[0];
        }

        @Override
        public void addMatcher(Matcher matcher) {
            // No‑op for this test
        }

        @Override
        public boolean evaluate(Object event) {
            // Not exercised in these tests
            return false;
        }

        @Override
        public java.util.List<Matcher> getMatcherList() {
            return matcherList;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        evaluator = new TestEvaluator();
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the test instance for GC; not strictly necessary but keeps the pattern clear.
        evaluator = null;
    }

    /**
     * Provides a stream of {@code (inputExpression, expectedResult)} pairs.
     *
     * <p>Each pair corresponds to a test case described in the JSON specification:
     * <ul>
     *   <li>ordinary expressions</li>
     *   <li>empty and whitespace‑only strings</li>
     *   <li>complex logical expressions</li>
     *   <li>strings containing escaped quotes, special symbols and Unicode characters</li>
     *   <li>multiline expressions</li>
     *   <li>a very large expression (3 000 characters)</li>
     *   <li>the {@code null} value</li>
     * </ul>
     * </p>
     */
    private static Stream<Arguments> expressionProvider() {
        // > 2000 chars, satisfies the “very large” case
        String longExpression = "a".repeat(3000);
        return Stream.of(// null handling (explicit null)
        Arguments.of(null, null), // ordinary expression
        Arguments.of("event.level == INFO", "event.level == INFO"), // empty string
        Arguments.of("", ""), // whitespace‑only strings
        Arguments.of("   ", "   "), Arguments.of("\t", "\t"), Arguments.of("\n", "\n"), Arguments.of("  event.level == WARN  ", "  event.level == WARN  "), // complex logical expression
        Arguments.of("a && b || c ? d : e", "a && b || c ? d : e"), // expression containing escaped double‑quotes
        Arguments.of("event.message.contains(\"\\\"quote\\\"\")", "event.message.contains(\"\\\"quote\\\"\")"), // string of punctuation / special symbols
        Arguments.of("!@#$%^&*()_+-=[]{}|;':,.<>/?", "!@#$%^&*()_+-=[]{}|;':,.<>/?"), // Unicode character (snowman)
        Arguments.of("event.level == \u2603", "event.level == \u2603"), // multiline expression (line‑break + indentation)
        Arguments.of("event.message.contains(\"first\") &&\n    event.message.contains(\"second\")", "event.message.contains(\"first\") &&\n    event.message.contains(\"second\")"), // very large expression
        Arguments.of(longExpression, longExpression));
    }

    @Test
    void getExpression_returnsNullWhenNotSet() {
        // GIVEN – a freshly created evaluator (setUp already did this)
        // WHEN
        String expr = evaluator.getExpression();
        // THEN
        assertNull(expr, "Expression should be null before it is set");
    }

    @Test
    void getExpression_returnsValuePreviouslySet() {
        // GIVEN
        String expected = "some boolean expression";
        evaluator.setExpression(expected);
        // WHEN
        String actual = evaluator.getExpression();
        // THEN
        assertEquals(expected, actual, "Expression returned should match the value set via setExpression");
    }

    @ParameterizedTest(name = "setExpression({0}) → getExpression() returns {1}")
    @MethodSource("expressionProvider")
    void getExpression_returnsExactStringSetViaSetExpression(String input, String expected) {
        // WHEN – set the expression (input may be null)
        evaluator.setExpression(input);
        // THEN – getExpression must return exactly what was set
        assertEquals(expected, evaluator.getExpression(), () -> "Expected getExpression() to return the same value that was set");
    }

    /**
     * Verifies that a second call to {@code setExpression(null)} clears the stored value.
     */
    @Test
    void getExpression_returnsNullAfterExplicitReset() {
        // GIVEN – a non‑null expression
        evaluator.setExpression("event.level == INFO");
        assertNotNull(evaluator.getExpression(), "Pre‑condition failed: expression should be non‑null");
        // WHEN – reset to {@code null}
        evaluator.setExpression(null);
        // THEN – the getter must report {@code null}
        assertNull(evaluator.getExpression(), "After resetting the expression to null, getExpression() should return null");
    }

    /**
     * Ensures that repeated invocations of {@code getExpression()} after a single {@code setExpression()}
     * consistently return the same value.
     */
    @Test
    void getExpression_isConsistentAcrossMultipleCalls() {
        String expr = "event.message.contains(\"error\")";
        evaluator.setExpression(expr);
        // First call
        String first = evaluator.getExpression();
        // Second call
        String second = evaluator.getExpression();
        assertEquals(expr, first, "First call to getExpression() should return the value set");
        assertEquals(expr, second, "Second call to getExpression() should return the same value");
    }
}
