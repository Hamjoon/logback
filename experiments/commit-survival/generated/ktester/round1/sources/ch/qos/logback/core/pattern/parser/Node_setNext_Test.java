package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

// No mocks are required but kept for consistency
@ExtendWith(MockitoExtension.class)
class Node_setNext_Test {

    // Nodes used in the tests – created fresh for each test method
    private Node head;

    private Node tail;

    private Node another;

    @BeforeEach
    void setupBeforeEach() {
        // Create a simple chain: head -> tail
        head = new Node(Node.LITERAL, "head");
        tail = new Node(Node.SIMPLE_KEYWORD, "tail");
        another = new Node(Node.COMPOSITE_KEYWORD, "another");
        head.setNext(tail);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop references to help GC and to ensure no test
        // accidentally re‑uses state from a previous test.
        head = null;
        tail = null;
        another = null;
    }

    private static Stream<Arguments> provideSetNextMethodBehaviorCases() {
        // Common nodes reused across several cases
        Node existingNode = new Node(Node.SIMPLE_KEYWORD, "existing");
        // Case 1 – null
        Node case1Node = new Node(Node.LITERAL, "case1");
        // Case 2 – new node with value "A"
        Node case2Node = new Node(Node.LITERAL, "case2");
        Node newA = new Node(Node.LITERAL, "A");
        // Case 3 – existing node
        Node case3Node = new Node(Node.LITERAL, "case3");
        // Case 4 – self reference
        Node case4Node = new Node(Node.LITERAL, "case4");
        // Case 5 – composite keyword with null value
        Node case5Node = new Node(Node.LITERAL, "case5");
        Node compositeNull = new Node(Node.COMPOSITE_KEYWORD, null);
        return Stream.of(// 1. setNext(null) clears the link
        Arguments.of(case1Node, null, "Verify that setting the next reference to null clears any existing link."), // 2. setNext(new Node(...)) establishes a fresh link
        Arguments.of(case2Node, newA, "Typical case: set the next pointer to a newly created node and ensure the link is established."), // 3. setNext(existingNode) replaces previous reference
        Arguments.of(case3Node, existingNode, "Replace an existing next reference with another already‑created node and confirm the reference is updated."), // 4. self‑reference (loop)
        Arguments.of(case4Node, case4Node, "Edge case: set the next pointer to the node itself to ensure self‑referencing does not cause errors."), // 5. composite keyword with null value
        Arguments.of(case5Node, compositeNull, "Verify that a node with type COMPOSITE_KEYWORD and a null value can be linked correctly."));
    }

    private static Stream<Arguments> provideSetNextAdditionalScenarios() {
        // 1. SIMPLE_KEYWORD with Integer payload
        Node case1Node = new Node(Node.LITERAL, "case1");
        Node intNode = new Node(Node.SIMPLE_KEYWORD, Integer.valueOf(42));
        // 2. childNode with its own next (grandChildNode)
        Node case2Node = new Node(Node.LITERAL, "case2");
        Node childNode = new Node(Node.SIMPLE_KEYWORD, "child");
        Node grandChildNode = new Node(Node.COMPOSITE_KEYWORD, "grandChild");
        // pre‑setup chain
        childNode.setNext(grandChildNode);
        // The node under test will receive childNode as its next
        // (the chain inside childNode must stay intact)
        // 3. nodeB after previously calling setNext(nodeA)
        Node case3Node = new Node(Node.LITERAL, "case3");
        Node nodeA = new Node(Node.SIMPLE_KEYWORD, "A");
        Node nodeB = new Node(Node.COMPOSITE_KEYWORD, "B");
        // first call
        case3Node.setNext(nodeA);
        // The provider will invoke setNext(nodeB) again inside the test method
        // 4. loopNode <-> otherNode circular list
        Node case4Node = new Node(Node.LITERAL, "case4");
        Node loopNode = new Node(Node.SIMPLE_KEYWORD, "loopNode");
        Node otherNode = new Node(Node.COMPOSITE_KEYWORD, "otherNode");
        loopNode.setNext(otherNode);
        // creates the two‑node cycle
        otherNode.setNext(loopNode);
        // 5. LITERAL node with null value
        Node case5Node = new Node(Node.LITERAL, "case5");
        Node literalNull = new Node(Node.LITERAL, null);
        return Stream.of(Arguments.of(case1Node, intNode, "Link a node of type SIMPLE_KEYWORD with a non‑null Integer value and verify that the reference and its payload are preserved."), Arguments.of(case2Node, childNode, "Set a node that already has its own next link; ensure the chain is kept intact after the assignment."), Arguments.of(case3Node, nodeB, "Call setNext twice on the same node and verify that the second call replaces the earlier reference."), Arguments.of(case4Node, loopNode, "Link a node that is already part of a two‑node circular list; confirm that the circular structure is preserved and no exception is thrown."), Arguments.of(case5Node, literalNull, "Link a LITERAL node whose value is null to verify that null values are handled for any node type."));
    }

    @Test
    @DisplayName("setNext should correctly link the next node")
    void setNext_linksNode() {
        // GIVEN – head already points to tail (setup in @BeforeEach)
        // WHEN – we link another node after head
        head.setNext(another);
        // THEN – head.getNext() must return the newly linked node
        assertSame(another, head.getNext(), "head.next should reference the node passed to setNext");
        // The previous tail should no longer be reachable via head
        assertNotSame(tail, head.getNext(), "head.next should have been overwritten by the new node");
    }

    @Test
    @DisplayName("setNext should allow null to detach the next node")
    void setNext_allowsNull() {
        // GIVEN – head points to tail
        assertNotNull(head.getNext(), "pre‑condition: head must have a next node");
        // WHEN – we detach the next node
        head.setNext(null);
        // THEN – getNext should return null
        assertNull(head.getNext(), "head.next should be null after setting null");
    }

    @Test
    @DisplayName("setNext on a node with no existing next creates a link")
    void setNext_onNodeWithoutExistingNext() {
        // GIVEN – a fresh node without a next reference
        Node isolated = new Node(Node.LITERAL, "isolated");
        assertNull(isolated.getNext(), "isolated node should start with no next");
        // WHEN – we set its next node
        isolated.setNext(tail);
        // THEN – the link is established
        assertSame(tail, isolated.getNext(), "isolated.next should reference the node supplied to setNext");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideSetNextMethodBehaviorCases")
    @DisplayName("setNext method behavior – various inputs")
    void setNext_methodBehavior(Node nodeUnderTest, Node nextNode, String description) {
        // WHEN – set the next reference
        nodeUnderTest.setNext(nextNode);
        // THEN – verify the state matches the expectation described in the JSON case
        if (nextNode == null) {
            assertNull(nodeUnderTest.getNext(), "After setNext(null) the node's next reference must be null");
        } else {
            assertSame(nextNode, nodeUnderTest.getNext(), "The node's next reference should be exactly the instance passed to setNext");
        }
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideSetNextAdditionalScenarios")
    @DisplayName("setNext additional scenarios – complex chains and edge cases")
    void setNext_additionalScenarios(Node nodeUnderTest, Node nextNode, String description) {
        // WHEN – assign the next reference (some cases require pre‑setup)
        nodeUnderTest.setNext(nextNode);
        // THEN – assertions are tailored per scenario
        // The description string contains enough context to decide which
        // assertions to run; we use a series of `if` checks based on known
        // markers inside the description.
        if (description.contains("Integer value")) {
            assertEquals(Node.SIMPLE_KEYWORD, nodeUnderTest.getNext().getType(), "The linked node must have type SIMPLE_KEYWORD");
            assertEquals(Integer.valueOf(42), nodeUnderTest.getNext().getValue(), "The linked node must preserve the Integer payload");
        } else if (description.contains("already has its own next link")) {
            // childNode already linked to grandChildNode in the provider
            Node child = nodeUnderTest.getNext();
            assertNotNull(child, "Child node must not be null");
            assertNotNull(child.getNext(), "Grand‑child node must be reachable via child.getNext()");
            assertEquals("grandChild", child.getNext().getValue(), "The grand‑child's value should be preserved");
        } else if (description.contains("second call overrides")) {
            // The provider performed two setNext calls; we only need to verify the final state.
            assertSame(nextNode, nodeUnderTest.getNext(), "The most recent setNext call must win");
        } else if (description.contains("circular list")) {
            // Verify the two‑node loop is intact
            Node loopNode = nodeUnderTest.getNext();
            assertNotNull(loopNode, "Loop node must not be null");
            Node otherNode = loopNode.getNext();
            assertNotNull(otherNode, "Other node in the loop must not be null");
            assertSame(loopNode, otherNode.getNext(), "The circular structure (loopNode <-> otherNode) must be preserved");
        } else if (description.contains("LITERAL node whose value is null")) {
            assertEquals(Node.LITERAL, nodeUnderTest.getNext().getType(), "Linked node type must be LITERAL");
            assertNull(nodeUnderTest.getNext().getValue(), "Linked node value must be null");
        } else {
            // Fallback – simply ensure the reference was set
            assertSame(nextNode, nodeUnderTest.getNext(), "The node's next reference should match the supplied instance");
        }
    }
}
