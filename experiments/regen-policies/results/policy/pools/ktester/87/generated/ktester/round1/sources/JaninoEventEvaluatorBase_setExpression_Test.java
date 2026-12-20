package ch.qos.logback.core.boolex;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class JaninoEventEvaluatorBase_setExpression_Test {

    private TestEvaluator evaluator;

    /**
     * A tiny concrete implementation used only for testing the base class behaviour.
     */
    private static class TestEvaluator extends JaninoEventEvaluatorBase<Object> {

        @Override
        protected String getDecoratedExpression() {
            // For the purpose of these tests the decoration is irrelevant.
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
            // No‑op for the test – matcher handling is unrelated to setExpression.
            getMatcherList().add(matcher);
        }

        @Override
        public boolean evaluate(Object event) throws EvaluationException {
            // Dummy implementation – not used in the current test suite.
            return false;
        }

        @Override
        public void start() {
            // No‑op – start logic is irrelevant for setExpression tests.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh evaluator instance before each test to avoid cross‑test state.
        evaluator = new TestEvaluator();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference; helps the garbage collector in long test suites.
        evaluator = null;
    }

    /**
     * Supplies the arguments for {@link #setExpression_storesCorrectly(String, String)}.
     * The second element of each {@link Arguments} is the expected result of {@code getExpression()}.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> expressionProvider() {
        return Stream.of(// typical non‑empty expression
        org.junit.jupiter.params.provider.Arguments.of("event.level == INFO", "event.level == INFO"), // empty string – should be stored unchanged
        org.junit.jupiter.params.provider.Arguments.of("", ""), // null – should be stored as null
        org.junit.jupiter.params.provider.Arguments.of(null, null));
    }

    @Test
    void setExpression_assignsValue_correctly() {
        // GIVEN
        String expected = "level == INFO";
        // WHEN
        evaluator.setExpression(expected);
        // THEN
        assertEquals(expected, evaluator.getExpression(), "The expression set via setExpression should be returned by getExpression");
    }

    @Test
    void setExpression_overwritesPreviousValue() {
        // GIVEN
        evaluator.setExpression("first expression");
        String newExpression = "second expression";
        // WHEN
        evaluator.setExpression(newExpression);
        // THEN
        assertEquals(newExpression, evaluator.getExpression(), "A subsequent call to setExpression should replace the previous value");
    }

    @Test
    void setExpression_acceptsNull() {
        // GIVEN
        evaluator.setExpression("non‑null expression");
        // WHEN
        evaluator.setExpression(null);
        // THEN
        assertNull(evaluator.getExpression(), "setExpression should allow null values and getExpression should then return null");
    }

    /**
     * Parameterized test that verifies the expression is stored exactly as supplied.
     * Covers:
     *  - a typical non‑empty expression,
     *  - an empty string,
     *  - a {@code null} value.
     */
    @ParameterizedTest(name = "[{index}] setExpression(''{0}'') → expected ''{1}''")
    @MethodSource("expressionProvider")
    void setExpression_storesCorrectly(String inputExpression, String expectedExpression) {
        // WHEN
        evaluator.setExpression(inputExpression);
        // THEN
        assertEquals(expectedExpression, evaluator.getExpression(), () -> "After setExpression(\"" + inputExpression + "\") getExpression() should return " + (expectedExpression == null ? "null" : "\"" + expectedExpression + "\""));
    }

    /**
     * Verifies that a second call overwrites the previously stored expression.
     * This mirrors the last JSON case where the first call uses "first" and the second uses "second".
     */
    @Test
    void setExpression_secondCallOverwritesFirst() {
        // GIVEN
        evaluator.setExpression("first");
        // WHEN
        evaluator.setExpression("second");
        // THEN
        assertEquals("second", evaluator.getExpression(), "A second call to setExpression should replace the earlier value");
    }
}
