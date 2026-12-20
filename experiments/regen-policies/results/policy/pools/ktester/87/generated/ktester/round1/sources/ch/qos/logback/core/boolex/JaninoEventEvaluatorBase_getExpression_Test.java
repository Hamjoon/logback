package ch.qos.logback.core.boolex;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class JaninoEventEvaluatorBase_getExpression_Test {

    private TestJaninoEventEvaluator evaluator;

    @Mock
    private Matcher // used only for the “unaffected by other operations” test
    dummyMatcher;

    /**
     * Concrete subclass used only for testing the base functionality.
     */
    private static class TestJaninoEventEvaluator extends JaninoEventEvaluatorBase<Object> {

        @Override
        protected String getDecoratedExpression() {
            // Simple pass‑through for testing – no decoration needed.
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
        public void start() {
            // No‑op – start logic is irrelevant for these tests.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        evaluator = new TestJaninoEventEvaluator();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – helps GC in larger test suites.
        evaluator = null;
    }

    /**
     * Supplies a stream of simple expression strings covering many edge cases.
     */
    private static Stream<Arguments> simpleExpressionProvider() {
        return Stream.of(Arguments.of("event.level == \"ERROR\""), // empty string (already covered, but kept for completeness)
        Arguments.of(""), // whitespace only
        Arguments.of("   "), Arguments.of("event.message.contains(\"\\n\")"), Arguments.of("event.logger == \"日志\""), Arguments.of("event.message == \"line1\\nline2\""), Arguments.of("a"), Arguments.of("true"), Arguments.of("  event.level == \"INFO\"  "), Arguments.of("event.message == \"😀\""), Arguments.of("event.level ==\t\"DEBUG\""));
    }

    @Test
    @DisplayName("getExpression() returns null before any expression is set")
    void getExpressionReturnsNullInitially() {
        // Given – a freshly created evaluator (set up in @BeforeEach)
        // When
        String expr = evaluator.getExpression();
        // Then
        assertNull(expr, "Expression should be null before it is set");
    }

    @Test
    @DisplayName("getExpression() returns the exact string that was set")
    void getExpressionReturnsSetValue() {
        // Given
        String expected = "level == INFO && logger == 'my.logger'";
        evaluator.setExpression(expected);
        // When
        String actual = evaluator.getExpression();
        // Then
        assertEquals(expected, actual, "Expression returned should match the one that was set");
    }

    @Test
    @DisplayName("getExpression() correctly handles an empty string")
    void getExpressionHandlesEmptyString() {
        // Given
        String expected = "";
        evaluator.setExpression(expected);
        // When
        String actual = evaluator.getExpression();
        // Then
        assertEquals(expected, actual, "Expression should be able to hold an empty string");
    }

    @Test
    @DisplayName("getExpression() returns null after explicit setExpression(null)")
    void getExpressionReturnsNullAfterExplicitNull() {
        evaluator.setExpression(null);
        assertNull(evaluator.getExpression(), "Expression should be null after setExpression(null)");
    }

    @Test
    @DisplayName("getExpression() returns whitespace‑only string unchanged")
    void getExpressionWhitespaceOnly() {
        String ws = "   ";
        evaluator.setExpression(ws);
        assertEquals(ws, evaluator.getExpression(), "Whitespace‑only expression must be preserved");
    }

    @Test
    @DisplayName("getExpression() correctly stores and returns a very long expression")
    void getExpressionVeryLongExpression() {
        // Build a 5 000‑character string of 'a' followed by a suffix.
        StringBuilder sb = new StringBuilder(5005);
        sb.append("a".repeat(5000)).append(" == true");
        String longExpr = sb.toString();
        evaluator.setExpression(longExpr);
        assertEquals(longExpr, evaluator.getExpression(), "Very long expression should be stored without truncation");
    }

    @Test
    @DisplayName("getExpression() is unaffected by calls to addMatcher() and start()")
    void getExpressionUnaffectedByOtherOperations() {
        String sample = "sample";
        evaluator.setExpression(sample);
        // invoke other methods that should not mutate the expression
        evaluator.addMatcher(dummyMatcher);
        evaluator.start();
        assertEquals(sample, evaluator.getExpression(), "Expression must remain unchanged after other operations");
    }

    @Test
    @DisplayName("getExpression() overwrites an existing expression with a new one")
    void getExpressionOverwriteExisting() {
        String first = "event.level == \"WARN\"";
        String second = "event.level == \"ERROR\"";
        evaluator.setExpression(first);
        evaluator.setExpression(second);
        assertEquals(second, evaluator.getExpression(), "The most recent expression should overwrite the previous one");
    }

    @Test
    @DisplayName("getExpression() correctly handles escape characters (newline)")
    void getExpressionEscapeCharacters() {
        String expr = "event.message.contains(\"\\n\")";
        evaluator.setExpression(expr);
        assertEquals(expr, evaluator.getExpression(), "Expression containing escaped newline must be preserved exactly");
    }

    @Test
    @DisplayName("getExpression() correctly handles Unicode characters")
    void getExpressionUnicodeCharacters() {
        String expr = "event.logger == \"日志\"";
        evaluator.setExpression(expr);
        assertEquals(expr, evaluator.getExpression(), "Unicode characters inside the expression must be preserved");
    }

    @Test
    @DisplayName("getExpression() correctly handles a literal newline escape sequence")
    void getExpressionNewlineLiteral() {
        String expr = "event.message == \"line1\\nline2\"";
        evaluator.setExpression(expr);
        assertEquals(expr, evaluator.getExpression(), "Expression with a newline escape sequence should be returned unchanged");
    }

    @Test
    @DisplayName("getExpression() correctly handles a single‑character expression")
    void getExpressionSingleCharacter() {
        String expr = "a";
        evaluator.setExpression(expr);
        assertEquals(expr, evaluator.getExpression(), "Single‑character expression must be stored and retrieved correctly");
    }

    @Test
    @DisplayName("getExpression() correctly handles a boolean literal expression")
    void getExpressionBooleanLiteral() {
        String expr = "true";
        evaluator.setExpression(expr);
        assertEquals(expr, evaluator.getExpression(), "Boolean literal expression should be treated like any other string");
    }

    @Test
    @DisplayName("getExpression() preserves leading and trailing whitespace")
    void getExpressionLeadingTrailingWhitespace() {
        String expr = "  event.level == \"INFO\"  ";
        evaluator.setExpression(expr);
        assertEquals(expr, evaluator.getExpression(), "Expression with surrounding spaces must not be trimmed");
    }

    @Test
    @DisplayName("getExpression() after multiple sequential sets including null")
    void getExpressionMultipleSequentialSetsIncludingNull() {
        evaluator.setExpression("first");
        // reset to null
        evaluator.setExpression(null);
        // final value
        evaluator.setExpression("final");
        assertEquals("final", evaluator.getExpression(), "After a null reset, the last non‑null expression should be returned");
    }

    @Test
    @DisplayName("getExpression() correctly handles an expression containing an emoji")
    void getExpressionEmoji() {
        String expr = "event.message == \"😀\"";
        evaluator.setExpression(expr);
        assertEquals(expr, evaluator.getExpression(), "Emoji characters must survive the set/get round‑trip");
    }

    @Test
    @DisplayName("getExpression() correctly handles an expression containing a tab character")
    void getExpressionTabCharacter() {
        String expr = "event.level ==\t\"DEBUG\"";
        evaluator.setExpression(expr);
        assertEquals(expr, evaluator.getExpression(), "Tab characters inside the expression should be preserved exactly");
    }

    @ParameterizedTest(name = "{index} => expression=''{0}''")
    @MethodSource("simpleExpressionProvider")
    @DisplayName("Parameterized test: various simple expressions")
    void getExpressionParameterized(String expression) {
        evaluator.setExpression(expression);
        assertEquals(expression, evaluator.getExpression(), "Expression should be returned exactly as set");
    }
}