package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Node_setNext_Test {

    /**
     * Supplies the individual test cases as {@link Arguments}.
     */
    static Stream<Arguments> setNextCases() {
        return Stream.of(// 1️⃣ Setting next to null on a freshly created node.
        Arguments.of("Setting next to null on a freshly created node should result in a null next reference.", (Executable) () -> {
            Node initialNode = new Node(Node.LITERAL, "A");
            initialNode.setNext(null);
            assertNull(initialNode.getNext(), "After setting null, getNext must return null.");
        }), // 2️⃣ Setting next to a newly created node.
        Arguments.of("Setting next to a newly created node should store the exact reference.", (Executable) () -> {
            Node initialNode = new Node(Node.SIMPLE_KEYWORD, "B");
            Node next = new Node(Node.COMPOSITE_KEYWORD, "C");
            initialNode.setNext(next);
            assertSame(next, initialNode.getNext(), "getNext should return the node that was passed to setNext.");
        }), // 3️⃣ Overwriting an existing next reference.
        Arguments.of("Overwriting an existing next reference with another node should replace the previous reference.", (Executable) () -> {
            Node initialNode = new Node(Node.COMPOSITE_KEYWORD, "D");
            Node firstNext = new Node(Node.LITERAL, "E");
            Node secondNext = new Node(Node.SIMPLE_KEYWORD, "F");
            // establish first link
            initialNode.setNext(firstNext);
            assertSame(firstNext, initialNode.getNext(), "Pre‑condition: first link must be set.");
            // overwrite with second link
            initialNode.setNext(secondNext);
            assertSame(secondNext, initialNode.getNext(), "After overwriting, getNext must return the new node.");
            assertNotSame(firstNext, initialNode.getNext(), "The old node must no longer be reachable via getNext.");
        }), // 4️⃣ Self‑loop (node's next points to itself).
        Arguments.of("Setting a node's next reference to itself creates a self‑loop; getNext should return the same instance.", (Executable) () -> {
            Node node = new Node(Node.LITERAL, "G");
            node.setNext(node);
            assertSame(node, node.getNext(), "A node that points to itself should return itself from getNext.");
        }), // 5️⃣ Chain of three nodes.
        Arguments.of("Creating a chain of three nodes by successive setNext calls should preserve the order and leave the last node's next as null.", (Executable) () -> {
            Node head = new Node(Node.SIMPLE_KEYWORD, "H");
            Node middle = new Node(Node.COMPOSITE_KEYWORD, "I");
            Node tail = new Node(Node.LITERAL, "J");
            head.setNext(middle);
            middle.setNext(tail);
            // tail's next remains untouched (null)
            assertSame(middle, head.getNext(), "head.getNext should be middle");
            assertSame(tail, middle.getNext(), "middle.getNext should be tail");
            assertNull(tail.getNext(), "tail.getNext should be null");
        }), // 6️⃣ Setting nodeA's next to nodeB does not affect nodeB's next.
        Arguments.of("Setting nodeA's next to nodeB should not affect nodeB's next reference, which remains null.", (Executable) () -> {
            Node nodeA = new Node(Node.LITERAL, "K");
            Node nodeB = new Node(Node.SIMPLE_KEYWORD, "L");
            nodeA.setNext(nodeB);
            // No operation on nodeB's next
            assertSame(nodeB, nodeA.getNext(), "nodeA.getNext should be nodeB");
            assertNull(nodeB.getNext(), "nodeB.getNext should remain null");
        }));
    }

    @Test
    void setNext_assignsGivenNode() {
        // given
        Node first = new Node(Node.LITERAL, "first");
        Node second = new Node(Node.SIMPLE_KEYWORD, "second");
        // when
        first.setNext(second);
        // then
        assertSame(second, first.getNext(), "setNext should make getNext return the node that was passed");
    }

    @Test
    void setNext_allowsNullAssignment() {
        // given
        Node node = new Node(Node.COMPOSITE_KEYWORD);
        // establish a non‑null link first
        node.setNext(new Node(Node.LITERAL));
        // when
        node.setNext(null);
        // then
        assertNull(node.getNext(), "setNext should allow null to be assigned, breaking the chain");
    }

    @Test
    void setNext_overwritesPreviousLink() {
        // given
        Node head = new Node(Node.LITERAL, "head");
        Node oldNext = new Node(Node.SIMPLE_KEYWORD, "old");
        Node newNext = new Node(Node.COMPOSITE_KEYWORD, "new");
        head.setNext(oldNext);
        assertSame(oldNext, head.getNext(), "Pre‑condition: old link should be set");
        // when
        head.setNext(newNext);
        // then
        assertSame(newNext, head.getNext(), "setNext should replace any existing next node with the new one");
        assertNotSame(oldNext, head.getNext(), "The old next node should no longer be reachable via getNext");
    }

    /**
     * Parameterized test that executes all remaining scenarios from the JSON
     * specification. Each {@link Executable} encapsulates the set‑up, action,
     * and assertions for a single case.
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("setNextCases")
    void testSetNext(String description, Executable testLogic) throws Throwable {
        // Execute the scenario; any assertion failures will be reported by JUnit.
        testLogic.execute();
    }
}
