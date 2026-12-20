package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Node_getNext_Test {

    /**
     * A node used as the "current" node in each test.
     */
    private Node currentNode;

    /**
     * A node that will be linked as the next node.
     */
    private Node nextNode;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh pair of nodes before each test.
        currentNode = new Node(Node.LITERAL);
        nextNode = new Node(Node.SIMPLE_KEYWORD, "value");
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop references – helps the GC in long test suites.
        currentNode = null;
        nextNode = null;
    }

    @Test
    @DisplayName("getNext() returns null when no next node has been set")
    void getNextReturnsNullWhenNotSet() {
        // Given: a node with no next link (setup done in @BeforeEach)
        // When:
        Node result = currentNode.getNext();
        // Then:
        assertNull(result, "Expected getNext() to return null when no next node is linked");
    }

    @Test
    @DisplayName("getNext() returns the node that was set via setNext()")
    void getNextReturnsLinkedNode() {
        // Given:
        currentNode.setNext(nextNode);
        // When:
        Node result = currentNode.getNext();
        // Then:
        assertNotNull(result, "Expected getNext() to return a non‑null node after linking");
        assertSame(nextNode, result, "Expected getNext() to return the exact node that was linked");
    }

    @Test
    @DisplayName("getNext() reflects changes when the next node is re‑assigned")
    void getNextReflectsReassignment() {
        // Given:
        Node anotherNode = new Node(Node.COMPOSITE_KEYWORD);
        currentNode.setNext(nextNode);
        // When: reassign the next node
        currentNode.setNext(anotherNode);
        Node result = currentNode.getNext();
        // Then:
        assertSame(anotherNode, result, "Expected getNext() to return the newly assigned node");
    }

    @Test
    @DisplayName("Chaining multiple nodes preserves the correct order via getNext()")
    void chainingMultipleNodesPreservesOrder() {
        // Given:
        Node thirdNode = new Node(Node.LITERAL, "third");
        currentNode.setNext(nextNode);
        nextNode.setNext(thirdNode);
        // When:
        Node firstNext = currentNode.getNext();
        Node secondNext = firstNext.getNext();
        // Then:
        assertSame(nextNode, firstNext, "First link should point to the node set as next");
        assertSame(thirdNode, secondNext, "Second link should point to the node set as next of the first next");
    }

    @Test
    @DisplayName("Self‑reference: getNext() returns the node itself when set to itself")
    void testGetNextSelfReference() {
        // Given: a node that points to itself
        currentNode.setNext(currentNode);
        // When:
        Node result = currentNode.getNext();
        // Then:
        assertSame(currentNode, result, "When a node's next reference is set to itself, getNext() should return the same instance");
    }

    @Test
    @DisplayName("Circular reference between two nodes")
    void testGetNextCircular() {
        // Given: two distinct nodes A and B
        Node nodeA = new Node(Node.SIMPLE_KEYWORD, "A");
        Node nodeB = new Node(Node.SIMPLE_KEYWORD, "B");
        // Create a circular link A → B → A
        nodeA.setNext(nodeB);
        nodeB.setNext(nodeA);
        // When & Then: each node's getNext() returns the other
        assertSame(nodeB, nodeA.getNext(), "Node A should return Node B as its next");
        assertSame(nodeA, nodeB.getNext(), "Node B should return Node A as its next, confirming circular linking");
    }

    @Test
    @DisplayName("Longer chain: verify that an intermediate node returns its correct next")
    void testGetNextMultipleChain() {
        // Given: build a chain A → B → C → D
        Node nodeA = new Node(Node.LITERAL, "A");
        Node nodeB = new Node(Node.SIMPLE_KEYWORD, "B");
        Node nodeC = new Node(Node.COMPOSITE_KEYWORD, "C");
        Node nodeD = new Node(Node.LITERAL, "D");
        nodeA.setNext(nodeB);
        nodeB.setNext(nodeC);
        nodeC.setNext(nodeD);
        // When: ask nodeC for its next
        Node result = nodeC.getNext();
        // Then:
        assertSame(nodeD, result, "Node C's getNext() should return Node D, confirming correct propagation through the chain");
    }
}