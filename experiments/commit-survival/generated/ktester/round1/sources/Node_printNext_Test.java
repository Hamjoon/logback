package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class Node_printNext_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private Node nodeUnderTest;

    /**
     * A mock {@link Node} used as the {@code next} reference.
     */
    @Mock
    private Node mockNext;

    /**
     * Subclass that overrides {@code toString()} to return a constant.
     */
    private static class SubNode extends Node {

        SubNode() {
            super(Node.LITERAL);
        }

        @Override
        public String toString() {
            return "SubNode";
        }
    }

    /**
     * Subclass whose {@code toString()} throws a {@link RuntimeException}.
     */
    private static class RuntimeExceptionNode extends Node {

        RuntimeExceptionNode() {
            super(Node.LITERAL);
        }

        @Override
        public String toString() {
            throw new RuntimeException("boom");
        }
    }

    /**
     * Subclass whose {@code toString()} throws an {@link AssertionError}.
     */
    private static class AssertionErrorNode extends Node {

        AssertionErrorNode() {
            super(Node.LITERAL);
        }

        @Override
        public String toString() {
            throw new AssertionError("assertion failed");
        }
    }

    /**
     * Subclass whose {@code toString()} calls {@code printNext()} on itself,
     * creating infinite recursion that ends with a {@link StackOverflowError}.
     */
    private class RecursiveToStringNode extends Node {

        RecursiveToStringNode() {
            super(Node.LITERAL);
        }

        @Override
        public String toString() {
            // This call will invoke Node#printNext(), which in turn calls this
            // object's toString() again → recursion.
            return Node_printNext_Test.this.nodeUnderTest.printNext();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the node that will be exercised in each test.
        // Using the LITERAL type (value does not matter for printNext()).
        nodeUnderTest = new Node(Node.LITERAL);
        // Ensure the mock is in a clean state before each test.
        reset(mockNext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector and avoid accidental reuse.
        nodeUnderTest = null;
        // Mockito's reset already called in setup; clearing reference for completeness.
        mockNext = null;
    }

    /**
     * Provider for the parametrized test above.
     */
    private static Stream<Arguments> nonNullNextProvider() {
        return Stream.of(// Regular non‑empty string (matches the original example)
        Arguments.of("CustomNode", " -> CustomNode"), // Empty string – should still prepend the arrow and a space
        Arguments.of("", " -> "), // Single whitespace character – results in three spaces after the arrow
        Arguments.of(" ", " ->   "));
    }

    @Test
    @DisplayName("printNext() returns empty string when next is null")
    void printNext_returnsEmptyString_whenNextIsNull() {
        // Given: a freshly created node with no next reference (default state)
        // When:
        String result = nodeUnderTest.printNext();
        // Then:
        assertEquals("", result, "Expected empty string when next is null");
    }

    @Test
    @DisplayName("printNext() returns arrow and next's toString() when next is set")
    void printNext_returnsArrowAndNextString_whenNextIsSet() {
        // Given: a mock next node whose toString() returns a known value.
        when(mockNext.toString()).thenReturn("MockNode");
        nodeUnderTest.setNext(mockNext);
        // When:
        String result = nodeUnderTest.printNext();
        // Then:
        assertEquals(" -> MockNode", result, "Expected arrow followed by the mock's toString() output");
        // NOTE: We deliberately do NOT verify the invocation of toString() on the mock,
        // because Mockito forbids verification of toString() due to its frequent implicit usage.
    }

    @Test
    @DisplayName("printNext() works with a real Node as next")
    void printNext_worksWithRealNodeAsNext() {
        // Given: a real node that will be linked as next.
        Node realNext = new Node(Node.SIMPLE_KEYWORD, "value");
        // The default Object.toString() includes the class name and hash code;
        // we only assert that the returned string starts with the expected prefix.
        nodeUnderTest.setNext(realNext);
        // When:
        String result = nodeUnderTest.printNext();
        // Then:
        assertTrue(result.startsWith(" -> "), "Result should start with the arrow prefix");
        assertTrue(result.contains(realNext.toString()), "Result should contain the real next node's toString() output");
    }

    @Test
    @DisplayName("printNext() with self‑reference")
    void printNext_selfReference() {
        // Given: node's next points to itself.
        nodeUnderTest.setNext(nodeUnderTest);
        // When / Then: the current implementation recurses indefinitely,
        // which manifests as a StackOverflowError.
        assertThrows(StackOverflowError.class, () -> nodeUnderTest.printNext(), "Self‑reference should lead to StackOverflowError due to recursive toString()/printNext() calls");
    }

    @Test
    @DisplayName("printNext() reflects changes to the next field")
    void printNext_changeNext() {
        // First assignment
        when(mockNext.toString()).thenReturn("FirstNode");
        nodeUnderTest.setNext(mockNext);
        assertEquals(" -> FirstNode", nodeUnderTest.printNext(), "First assignment should be reflected");
        // Change to a different mock
        Node secondMock = mock(Node.class);
        when(secondMock.toString()).thenReturn("SecondNode");
        nodeUnderTest.setNext(secondMock);
        assertEquals(" -> SecondNode", nodeUnderTest.printNext(), "Second assignment should be reflected");
    }

    @Test
    @DisplayName("printNext() works with a subclass that overrides toString()")
    void printNext_subclassOverride() {
        // Given: a subclass that returns a custom string.
        Node subNode = new SubNode();
        nodeUnderTest.setNext(subNode);
        // When:
        String result = nodeUnderTest.printNext();
        // Then:
        assertEquals(" -> SubNode", result, "Subclass overriding toString() should be used");
    }

    @Test
    @DisplayName("printNext() propagates RuntimeException from next.toString()")
    void printNext_nextToStringThrowsRuntimeException() {
        // Given: a subclass whose toString() throws RuntimeException.
        Node throwingNode = new RuntimeExceptionNode();
        nodeUnderTest.setNext(throwingNode);
        // When / Then:
        RuntimeException ex = assertThrows(RuntimeException.class, () -> nodeUnderTest.printNext(), "RuntimeException from next.toString() must propagate");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    @DisplayName("printNext() propagates AssertionError from next.toString()")
    void printNext_nextToStringThrowsAssertionError() {
        // Given: a subclass whose toString() throws AssertionError.
        Node errorNode = new AssertionErrorNode();
        nodeUnderTest.setNext(errorNode);
        // When / Then:
        AssertionError err = assertThrows(AssertionError.class, () -> nodeUnderTest.printNext(), "AssertionError from next.toString() must propagate");
        assertEquals("assertion failed", err.getMessage());
    }

    @Test
    @DisplayName("printNext() eventually throws StackOverflowError when next.toString() recurses")
    void printNext_nextToStringRecursiveStackOverflow() {
        // Given: a subclass whose toString() calls its own printNext() → infinite recursion.
        Node recursiveNode = new RecursiveToStringNode();
        nodeUnderTest.setNext(recursiveNode);
        // When / Then:
        assertThrows(StackOverflowError.class, () -> nodeUnderTest.printNext(), "Recursive toString() should result in StackOverflowError");
    }
}
