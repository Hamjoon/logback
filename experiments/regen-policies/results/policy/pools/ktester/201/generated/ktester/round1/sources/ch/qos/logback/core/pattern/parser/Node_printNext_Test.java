package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Node_printNext_Test {

    /**
     * A node used as the primary subject of each test.
     */
    private Node primaryNode;

    /**
     * A secondary node used when we need a non‑null {@code next} reference.
     */
    private Node secondaryNode;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise fresh instances before each test to guarantee isolation.
        primaryNode = new Node(Node.LITERAL);
        secondaryNode = new Node(Node.SIMPLE_KEYWORD);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop references – helps the GC in long test suites.
        primaryNode = null;
        secondaryNode = null;
    }

    @Test
    @DisplayName("printNext() returns empty string when next is null")
    void printNext_returnsEmptyWhenNextIsNull() {
        // given
        primaryNode.setNext(null);
        // when
        String result = primaryNode.printNext();
        // then
        assertEquals("", result, "When the next node is null, printNext() should return an empty string.");
    }

    @Test
    @DisplayName("printNext() returns formatted string when next is non‑null")
    void printNext_returnsFormattedStringWhenNextIsSet() {
        // given
        primaryNode.setNext(secondaryNode);
        // secondaryNode.toString() is used implicitly
        String expected = " -> " + secondaryNode;
        // when
        String result = primaryNode.printNext();
        // then
        assertEquals(expected, result, "When the next node is present, printNext() should prepend \" -> \" to its string representation.");
    }

    @Test
    @DisplayName("printNext() with next whose toString() returns a literal")
    void printNext_nextWithLiteralToString() {
        // given: anonymous subclass that returns a fixed literal
        Node dummyNode = new Node(Node.COMPOSITE_KEYWORD) {

            @Override
            public String toString() {
                return "DummyNode";
            }
        };
        primaryNode.setNext(dummyNode);
        String expected = " -> DummyNode";
        // when
        String result = primaryNode.printNext();
        // then
        assertEquals(expected, result, "The method should concatenate the arrow with the literal returned by toString().");
    }

    @Test
    @DisplayName("printNext() with next that overrides toString()")
    void printNext_nextWithCustomToString() {
        // given: anonymous subclass with custom toString()
        Node customNode = new Node(Node.COMPOSITE_KEYWORD) {

            @Override
            public String toString() {
                return "CustomNode[42]";
            }
        };
        primaryNode.setNext(customNode);
        String expected = " -> CustomNode[42]";
        // when
        String result = primaryNode.printNext();
        // then
        assertEquals(expected, result, "The custom toString() result must be prefixed with the arrow.");
    }

    @Test
    @DisplayName("printNext() with default Object.toString() representation")
    void printNext_nextWithDefaultObjectToString() {
        // given: a plain Node (default toString)
        Node plainNode = new Node(Node.SIMPLE_KEYWORD);
        primaryNode.setNext(plainNode);
        // includes hash code
        String expected = " -> " + plainNode.toString();
        // when
        String result = primaryNode.printNext();
        // then
        assertEquals(expected, result, "The default Object.toString() (class@hashcode) should be used.");
    }

    @Test
    @DisplayName("printNext() after setting then clearing next")
    void printNext_setThenClearNext() {
        // given: set a non‑null next
        Node tempNode = new Node(Node.SIMPLE_KEYWORD) {

            @Override
            public String toString() {
                return "Temp";
            }
        };
        primaryNode.setNext(tempNode);
        assertEquals(" -> Temp", primaryNode.printNext(), "First call after setting should return the formatted string.");
        // when: clear the reference
        primaryNode.setNext(null);
        String resultAfterClear = primaryNode.printNext();
        // then
        assertEquals("", resultAfterClear, "After clearing next, printNext() must return an empty string.");
    }

    @Test
    @DisplayName("printNext() when next references the node itself")
    void printNext_selfReference() {
        // given: node points to itself
        primaryNode.setNext(primaryNode);
        // default toString
        String expected = " -> " + primaryNode.toString();
        // when
        String result = primaryNode.printNext();
        // then
        assertEquals(expected, result, "Self‑reference should not cause recursion; toString() is invoked once.");
    }

    @Test
    @DisplayName("printNext() propagates RuntimeException from next.toString()")
    void printNext_nextToStringThrowsRuntimeException() {
        // given: subclass whose toString throws RuntimeException
        Node explodingNode = new Node(Node.SIMPLE_KEYWORD) {

            @Override
            public String toString() {
                throw new RuntimeException("boom");
            }
        };
        primaryNode.setNext(explodingNode);
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, primaryNode::printNext, "RuntimeException from next.toString() must propagate.");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    @DisplayName("printNext() propagates NullPointerException from next.toString()")
    void printNext_nextToStringThrowsNullPointerException() {
        // given: subclass whose toString throws NPE
        Node npeNode = new Node(Node.SIMPLE_KEYWORD) {

            @Override
            public String toString() {
                throw new NullPointerException("null inside toString");
            }
        };
        primaryNode.setNext(npeNode);
        // when / then
        NullPointerException ex = assertThrows(NullPointerException.class, primaryNode::printNext, "NullPointerException from next.toString() must propagate.");
        assertEquals("null inside toString", ex.getMessage());
    }

    @Test
    @DisplayName("printNext() results in StackOverflowError when next.toString() calls printNext()")
    void printNext_nextToStringCausesStackOverflowError() {
        // given: subclass whose toString recursively calls printNext()
        Node recursiveNode = new Node(Node.SIMPLE_KEYWORD) {

            @Override
            public String toString() {
                // This creates infinite recursion: printNext() -> next.toString() -> printNext() …
                return primaryNode.printNext();
            }
        };
        primaryNode.setNext(recursiveNode);
        // when / then
        assertThrows(StackOverflowError.class, primaryNode::printNext, "Infinite recursion between printNext() and toString() should cause StackOverflowError.");
    }
}
