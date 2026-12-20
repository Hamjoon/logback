package ch.qos.logback.core.boolex;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class JaninoEventEvaluatorBase_setExpression_Test {

    private TestEvaluator evaluator;

    /**
     * Simple concrete implementation used only for testing the base class behaviour.
     */
    private static class TestEvaluator extends JaninoEventEvaluatorBase<Object> {

        @Override
        protected String getDecoratedExpression() {
            // For this test we simply return the raw expression.
            // The field {@code expression} in the superclass is private, so we must use the public getter.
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
        public boolean evaluate(Object event) throws EvaluationException {
            // Not relevant for the setExpression tests.
            return false;
        }

        @Override
        public void start() {
            // No-op for the purpose of these tests.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        evaluator = new TestEvaluator();
    }

    @AfterEach
    void teardownAfterEach() {
        evaluator = null;
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> setExpressionProvider() {
        return Stream.of(// typical non‑empty expression
        arguments("Typical non‑empty expression", new String[] { "event.level == INFO" }, "event.level == INFO"), // empty string
        arguments("Empty string expression", new String[] { "" }, ""), // null expression
        arguments("Null expression", new String[] { null }, null), // multiple calls, last one wins
        arguments("Multiple calls – last one wins", new String[] { "first", "second" }, "second"));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> setExpressionAdditionalProvider() {
        return Stream.of(// whitespace only
        arguments("Whitespace‑only string", new String[] { "   " }, "   "), // long (100‑character) string
        arguments("Long 100‑character expression", new String[] { "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa" }, "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"), // escaped quotes and apostrophes
        arguments("Expression with escaped quotes and apostrophes", new String[] { "event.level == \"INFO\" && event.message.contains('test')" }, "event.level == \"INFO\" && event.message.contains('test')"), // duplicate expression (same value twice)
        arguments("Duplicate expression – same value twice", new String[] { "duplicate", "duplicate" }, "duplicate"), // newline character inside expression
        arguments("Expression containing a newline character", new String[] { "event.level == INFO\n&& event.message != null" }, "event.level == INFO\n&& event.message != null"), // Unicode characters
        arguments("Expression with Unicode (non‑ASCII) characters", new String[] { "事件.级别 == 信息" }, "事件.级别 == 信息"));
    }

    @Test
    void setExpression_assignsValue_correctly() {
        // given
        String expr = "level == INFO";
        // when
        evaluator.setExpression(expr);
        // then
        assertEquals(expr, evaluator.getExpression(), "The expression set via setExpression should be returned by getExpression");
    }

    @Test
    void setExpression_allowsNullExpression() {
        // given
        String expr = null;
        // when
        evaluator.setExpression(expr);
        // then
        assertNull(evaluator.getExpression(), "getExpression should return null when setExpression is called with null");
    }

    @Test
    void setExpression_multipleCalls_lastOneWins() {
        // given
        String first = "a == b";
        String second = "c == d";
        // when
        evaluator.setExpression(first);
        evaluator.setExpression(second);
        // then
        assertEquals(second, evaluator.getExpression(), "The last call to setExpression should overwrite any previous value");
    }

    /**
     * Test cases for the primary {@code setExpression} group.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("setExpressionProvider")
    void setExpression_parameterised(String description, String[] inputs, String expected) {
        // Apply each input sequentially to mimic multiple calls.
        for (String expr : inputs) {
            evaluator.setExpression(expr);
        }
        assertEquals(expected, evaluator.getExpression(), "After applying inputs, getExpression should match the expected value.");
    }

    /**
     * Additional edge‑case test cases for {@code setExpression}.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("setExpressionAdditionalProvider")
    void setExpression_additional_parameterised(String description, String[] inputs, String expected) {
        for (String expr : inputs) {
            evaluator.setExpression(expr);
        }
        assertEquals(expected, evaluator.getExpression(), "After applying inputs, getExpression should match the expected value.");
    }
}
