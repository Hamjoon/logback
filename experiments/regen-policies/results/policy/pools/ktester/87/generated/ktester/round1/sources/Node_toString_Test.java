package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.regex.Pattern;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Node_toString_Test {

    /**
     * Helper class whose {@code toString()} deliberately throws an exception.
     */
    private static class BadToString {

        @Override
        public String toString() {
            throw new IllegalStateException("bad toString");
        }
    }

    private static Stream<Arguments> provideLiteralNoNext() {
        return Stream.of(// LITERAL node with a non‑null String value
        Arguments.of(Node.LITERAL, "abc", "LITERAL(abc)"), // LITERAL node with an Integer value
        Arguments.of(Node.LITERAL, 123, "LITERAL(123)"), // LITERAL node with a null value
        Arguments.of(Node.LITERAL, null, "LITERAL(null)"));
    }

    private static Stream<Arguments> provideLiteralWithNext() {
        // case 1: LITERAL -> LITERAL
        Node secondLiteral = new Node(Node.LITERAL, "second");
        String expected1 = "LITERAL(first)LITERAL(second)";
        // case 2: LITERAL -> SIMPLE_KEYWORD (non‑literal)
        Node nonLiteral = new Node(Node.SIMPLE_KEYWORD, "kw");
        // Use the actual toString() of the non‑literal node (it may rely on an overridden hashCode)
        String expected2 = "LITERAL(head)" + nonLiteral.toString();
        return Stream.of(Arguments.of("first", secondLiteral, expected1), Arguments.of("head", nonLiteral, expected2));
    }

    private static Stream<Arguments> provideNonLiteralNoNext() {
        return Stream.of(Arguments.of(Node.SIMPLE_KEYWORD, "kw"), Arguments.of(Node.COMPOSITE_KEYWORD, "comp"));
    }

    private static Stream<Arguments> provideNonLiteralWithNext() {
        // case 1: SIMPLE_KEYWORD -> LITERAL
        Node literalSecond = new Node(Node.LITERAL, "second");
        // will be "LITERAL(second)"
        String suffix1 = literalSecond.toString();
        // case 2: COMPOSITE_KEYWORD -> SIMPLE_KEYWORD (both non‑literal)
        Node anotherNonLiteral = new Node(Node.SIMPLE_KEYWORD, "tail");
        // Use the actual toString() of the non‑literal node (may include overridden hashCode)
        String suffix2 = anotherNonLiteral.toString();
        return Stream.of(Arguments.of(Node.SIMPLE_KEYWORD, "first", literalSecond, suffix1), Arguments.of(Node.COMPOSITE_KEYWORD, "head", anotherNonLiteral, suffix2));
    }

    /**
     * Verify that a LITERAL node without a next node produces the expected string.
     */
    @Test
    void literalNodeWithoutNextProducesCorrectString() {
        // given
        Node original = new Node(Node.LITERAL, "value");
        Node node = Mockito.spy(original);
        // stub printNext() to return an empty string so that only the LITERAL part is visible
        doReturn("").when(node).printNext();
        // when
        String result = node.toString();
        // then
        assertEquals("LITERAL(value)", result, "toString() should render a LITERAL node as 'LITERAL(value)' when there is no next node");
    }

    /**
     * Verify that a LITERAL node with a next node concatenates the result of printNext().
     * The actual implementation of printNext() is stubbed so the test does not depend on its logic.
     */
    @Test
    void literalNodeWithNextAppendsPrintNextResult() {
        // given
        Node original = new Node(Node.LITERAL, "first");
        Node node = Mockito.spy(original);
        doReturn("NEXT").when(node).printNext();
        // when
        String result = node.toString();
        // then
        assertEquals("LITERAL(first)NEXT", result, "toString() should append the output of printNext() after the LITERAL representation");
    }

    /**
     * Verify that a non‑LITERAL node falls back to Object.toString() and still appends printNext().
     */
    @Test
    void nonLiteralNodeFallsBackToObjectToStringAndAppendsPrintNext() {
        // given
        Node original = new Node(Node.SIMPLE_KEYWORD, "kw");
        Node node = Mockito.spy(original);
        doReturn("NEXT").when(node).printNext();
        // when
        String result = node.toString();
        // then
        // The prefix should be the default Object.toString() representation: classname@hashcode
        String expectedPrefix = node.getClass().getName() + "@";
        assertTrue(result.startsWith(expectedPrefix), "toString() should start with the default Object.toString() representation for non‑LITERAL types");
        assertTrue(result.endsWith("NEXT"), "toString() should append the output of printNext() after the default representation");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] type={0}, value={1}")
    @MethodSource("provideLiteralNoNext")
    void toString_Literal_NoNext(int type, Object value, String expected) {
        Node original = new Node(type, value);
        Node spy = Mockito.spy(original);
        // No next node → printNext() must return empty string
        doReturn("").when(spy).printNext();
        String result = spy.toString();
        assertEquals(expected, result);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] value={1}, next={2}")
    @MethodSource("provideLiteralWithNext")
    void toString_Literal_WithNext(Object value, Node nextNode, String expected) {
        Node original = new Node(Node.LITERAL, value);
        // link the next node (not used directly because we stub printNext)
        original.setNext(nextNode);
        Node spy = Mockito.spy(original);
        // Stub printNext() to return the *actual* toString() of the next node
        doReturn(nextNode.toString()).when(spy).printNext();
        String result = spy.toString();
        assertEquals(expected, result);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] type={0}, value={1}")
    @MethodSource("provideNonLiteralNoNext")
    void toString_NonLiteral_NoNext(int type, Object value) {
        Node original = new Node(type, value);
        Node spy = Mockito.spy(original);
        // No next node → printNext() must return empty string
        doReturn("").when(spy).printNext();
        String result = spy.toString();
        // Expected pattern: fully‑qualified class name + '@' + hex hashcode
        String regex = "^" + Pattern.quote(Node.class.getName()) + "@[0-9a-fA-F]+$";
        assertTrue(Pattern.matches(regex, result), "Result should match the default Object.toString() pattern for non‑LITERAL nodes");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] type={0}, value={1}, next={2}")
    @MethodSource("provideNonLiteralWithNext")
    void toString_NonLiteral_WithNext(int type, Object value, Node nextNode, String expectedSuffix) {
        Node original = new Node(type, value);
        original.setNext(nextNode);
        Node spy = Mockito.spy(original);
        // Stub printNext() to return the next node's toString()
        doReturn(nextNode.toString()).when(spy).printNext();
        String result = spy.toString();
        // Verify the prefix (default Object.toString()) and the expected suffix
        String prefixRegex = "^" + Pattern.quote(Node.class.getName()) + "@[0-9a-fA-F]+";
        assertTrue(Pattern.matches(prefixRegex + Pattern.quote(expectedSuffix) + "$", result), "Result should start with default Object.toString() and end with the expected suffix");
    }

    // -----------------------------------------------------------------
    @Test
    void toString_ValueToStringException_throwsIllegalStateException() {
        // given a value whose toString() throws IllegalStateException
        BadToString bad = new BadToString();
        Node node = new Node(Node.LITERAL, bad);
        Node spy = Mockito.spy(node);
        // No next node – we do **not** stub printNext() because it will never be reached
        // when the exception is thrown from the value's toString()
        // when / then
        IllegalStateException thrown = assertThrows(IllegalStateException.class, spy::toString, "Expected toString() to propagate IllegalStateException from value.toString()");
        assertEquals("bad toString", thrown.getMessage());
    }
}
