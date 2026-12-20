package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Node_getNext_Test {

    // Nodes used in the tests
    private Node nodeUnderTest;

    private Node nextNode;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a fresh Node instance with no next node set
        nodeUnderTest = new Node(Node.LITERAL);
        // GIVEN: a second Node that can be linked as the next node
        nextNode = new Node(Node.SIMPLE_KEYWORD, "value");
    }

    @AfterEach
    void teardownAfterEach() {
        // Cleanup references to help GC (not strictly required)
        nodeUnderTest = null;
        nextNode = null;
    }

    @Test
    void getNext_ShouldReturnNull_WhenNextNotSet() {
        // WHEN: getNext is invoked without setting a next node
        Node result = nodeUnderTest.getNext();
        // THEN: the result should be null
        assertNull(result, "Expected getNext() to return null when no next node has been set");
    }

    @Test
    void getNext_ShouldReturnLinkedNode_AfterSetNext() {
        // WHEN: we link another node as the next node
        nodeUnderTest.setNext(nextNode);
        Node result = nodeUnderTest.getNext();
        // THEN: getNext should return the node we linked
        assertSame(nextNode, result, "Expected getNext() to return the node that was set via setNext()");
    }

    @Test
    void setNext_ShouldReplaceExistingNextNode() {
        // GIVEN: an initial next node
        Node initialNext = new Node(Node.COMPOSITE_KEYWORD);
        nodeUnderTest.setNext(initialNext);
        assertSame(initialNext, nodeUnderTest.getNext(), "Pre‑condition failed: initial next node not set correctly");
        // WHEN: we replace it with another node
        nodeUnderTest.setNext(nextNode);
        Node result = nodeUnderTest.getNext();
        // THEN: the new node should be returned
        assertSame(nextNode, result, "Expected getNext() to return the newly set node after replacement");
    }

    @Test
    void getNext_ShouldReturnSelf_WhenNodeReferencesItself() {
        // WHEN: the node is set as its own next reference
        nodeUnderTest.setNext(nodeUnderTest);
        Node result = nodeUnderTest.getNext();
        // THEN: getNext should return the same instance (self‑reference)
        assertSame(nodeUnderTest, result, "Expected getNext() to return the node itself when it references itself");
    }

    @Test
    void getNext_ShouldReturnImmediateNext_EvenIfNextHasItsOwnNext() {
        // GIVEN: a next node that itself points to another node
        Node next2 = new Node(Node.SIMPLE_KEYWORD, "next2");
        Node next3 = new Node(Node.COMPOSITE_KEYWORD, "next3");
        next2.setNext(next3);
        // WHEN: we link next2 as the next node of nodeUnderTest
        nodeUnderTest.setNext(next2);
        Node result = nodeUnderTest.getNext();
        // THEN: getNext should return next2, not next3
        assertSame(next2, result, "Expected getNext() to return the immediate next node, ignoring its own next reference");
    }

    @Test
    void getNext_ShouldReturnNull_AfterExplicitResetToNull() {
        // GIVEN: a non‑null next node is set
        nodeUnderTest.setNext(nextNode);
        assertNotNull(nodeUnderTest.getNext(), "Pre‑condition failed: next node should be non‑null");
        // WHEN: the next reference is cleared
        nodeUnderTest.setNext(null);
        Node result = nodeUnderTest.getNext();
        // THEN: getNext should return null
        assertNull(result, "Expected getNext() to return null after the next reference has been cleared with setNext(null)");
    }

    @Test
    void getNext_ShouldReturnMostRecentNode_WhenReferenceIsChangedMultipleTimes() {
        // GIVEN: first next node
        Node nextA = new Node(Node.LITERAL, "A");
        nodeUnderTest.setNext(nextA);
        assertSame(nextA, nodeUnderTest.getNext(), "Pre‑condition failed: first next node not set correctly");
        // WHEN: we change the reference to a second node
        Node nextB = new Node(Node.SIMPLE_KEYWORD, "B");
        nodeUnderTest.setNext(nextB);
        Node result = nodeUnderTest.getNext();
        // THEN: getNext should return the most recently set node (nextB)
        assertSame(nextB, result, "Expected getNext() to return the most recently set next node (nextB)");
    }

    @Test
    void getNext_ShouldHandleTwoNodeCycleCorrectly() {
        // GIVEN: two nodes forming a cycle (node1 -> node2 -> node1)
        Node node1 = new Node(Node.LITERAL);
        Node node2 = new Node(Node.SIMPLE_KEYWORD, "node2");
        node1.setNext(node2);
        node2.setNext(node1);
        // WHEN: we query node1's next
        Node result = node1.getNext();
        // THEN: it should be node2 (the immediate neighbour), demonstrating correct handling of circular references
        assertSame(node2, result, "Expected getNext() on node1 to return node2 even when a circular reference exists");
    }

    @Test
    void getNext_ShouldReturnExactInstancePassedToSetNext() {
        // GIVEN: a distinct node instance
        Node distinct = new Node(Node.COMPOSITE_KEYWORD, "distinct");
        nodeUnderTest.setNext(distinct);
        // WHEN: we retrieve the next node
        Node result = nodeUnderTest.getNext();
        // THEN: the returned object must be the *same* instance (reference equality)
        assertSame(distinct, result, "Expected getNext() to return the exact same instance that was supplied to setNext()");
    }

    @Test
    void getNext_ShouldReturnNodeWithDifferentTypeAndValue_Unchanged() {
        // GIVEN: a node whose internal type/value differ from the original node
        Node different = new Node(Node.COMPOSITE_KEYWORD, "xyz");
        nodeUnderTest.setNext(different);
        // WHEN: we retrieve the next node
        Node result = nodeUnderTest.getNext();
        // THEN: the reference is unchanged regardless of internal fields
        assertSame(different, result, "Expected getNext() to return the node unchanged even though its type/value differ");
    }
}