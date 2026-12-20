package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Node_printNext_Test {

    private Node nodeUnderTest;

    /**
     * Simple concrete subclass that allows us to control {@code toString()} output.
     */
    private static class DummyNode extends Node {

        private final String name;

        DummyNode(int type, String name) {
            super(type);
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    /**
     * Helper subclass whose {@code toString()} deliberately throws an exception.
     */
    private static class ThrowingNode extends Node {

        private final RuntimeException runtimeException;

        private final Error error;

        ThrowingNode(int type, RuntimeException runtimeException) {
            super(type);
            this.runtimeException = runtimeException;
            this.error = null;
        }

        ThrowingNode(int type, Error error) {
            super(type);
            this.runtimeException = null;
            this.error = error;
        }

        @Override
        public String toString() {
            if (runtimeException != null) {
                throw runtimeException;
            }
            if (error != null) {
                throw error;
            }
            return "shouldNotReachHere";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh Node for each test – type does not matter for printNext().
        nodeUnderTest = new Node(Node.LITERAL);
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        nodeUnderTest = null;
    }

    @Test
    @DisplayName("printNext() returns empty string when next is null")
    void printNext_whenNextIsNull_returnsEmptyString() {
        // Given: nodeUnderTest has no next node (default state)
        // When
        String result = nodeUnderTest.printNext();
        // Then
        assertEquals("", result, "Expected empty string when next node is null");
    }

    @Test
    @DisplayName("printNext() returns formatted string when next is present")
    void printNext_whenNextIsPresent_returnsFormattedString() {
        // Given
        DummyNode nextNode = new DummyNode(Node.SIMPLE_KEYWORD, "NEXT_NODE");
        nodeUnderTest.setNext(nextNode);
        // When
        String result = nodeUnderTest.printNext();
        // Then
        assertEquals(" -> NEXT_NODE", result, "Expected \" -> \" followed by the next node's toString() output");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("printNext() uses overridden toString() of next node")
    void printNext_nextWithCustomToString_returnsCustomString() {
        // Given
        DummyNode customNode = new DummyNode(Node.COMPOSITE_KEYWORD, "CUSTOM");
        nodeUnderTest.setNext(customNode);
        // When
        String result = nodeUnderTest.printNext();
        // Then
        assertEquals(" -> CUSTOM", result, "Expected the overridden toString() value to be concatenated");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("printNext() works when next points to the node itself")
    void printNext_selfReference_returnsSelfString() {
        // Given a node that overrides toString() to return "SELF"
        DummyNode selfNode = new DummyNode(Node.LITERAL, "SELF");
        // The same instance is both the primary node and its next
        selfNode.setNext(selfNode);
        // replace the fixture with our custom instance
        nodeUnderTest = selfNode;
        // When
        String result = nodeUnderTest.printNext();
        // Then
        assertEquals(" -> SELF", result, "Self‑reference should not cause recursion; only toString() is used");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("printNext() reflects a transition from null to a non‑null next")
    void printNext_transitionNullToNonNull() {
        // Step 1 – initially null
        assertEquals("", nodeUnderTest.printNext(), "Initially, with next == null, result must be empty");
        // Step 2 – assign a custom next node
        DummyNode nextNode = new DummyNode(Node.SIMPLE_KEYWORD, "NEXT");
        nodeUnderTest.setNext(nextNode);
        // Verify new behaviour
        assertEquals(" -> NEXT", nodeUnderTest.printNext(), "After setting next, result must contain the custom toString() value");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("printNext() reflects a transition from non‑null to null")
    void printNext_transitionNonNullToNull() {
        // Step 1 – set a temporary next node
        DummyNode tempNode = new DummyNode(Node.SIMPLE_KEYWORD, "TEMP");
        nodeUnderTest.setNext(tempNode);
        assertEquals(" -> TEMP", nodeUnderTest.printNext(), "With a temporary next node, result should contain its toString()");
        // Step 2 – reset to null
        nodeUnderTest.setNext(null);
        assertEquals("", nodeUnderTest.printNext(), "After resetting next to null, result must be empty again");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("printNext() propagates RuntimeException thrown by next.toString()")
    void printNext_nextToStringThrowsRuntimeException() {
        // Given a node whose toString() throws RuntimeException
        RuntimeException runtimeEx = new RuntimeException("boom");
        ThrowingNode badNode = new ThrowingNode(Node.LITERAL, runtimeEx);
        nodeUnderTest.setNext(badNode);
        // When / Then
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> nodeUnderTest.printNext(), "RuntimeException from next.toString() must propagate");
        assertSame(runtimeEx, thrown, "The propagated exception should be the original one");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("printNext() propagates Error thrown by next.toString()")
    void printNext_nextToStringThrowsError() {
        // Given a node whose toString() throws an AssertionError
        AssertionError error = new AssertionError("assertion failed");
        ThrowingNode badNode = new ThrowingNode(Node.LITERAL, error);
        nodeUnderTest.setNext(badNode);
        // When / Then
        AssertionError thrown = assertThrows(AssertionError.class, () -> nodeUnderTest.printNext(), "Error from next.toString() must propagate");
        assertSame(error, thrown, "The propagated error should be the original one");
    }
}
