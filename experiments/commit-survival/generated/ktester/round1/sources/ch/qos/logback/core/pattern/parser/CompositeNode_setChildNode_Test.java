package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class CompositeNode_setChildNode_Test {

    /**
     * Instance under test.
     */
    private CompositeNode compositeNode;

    /**
     * Sample child node used in the tests.
     */
    private Node childNode;

    /**
     * A different child node used for the "replace" scenario.
     */
    private Node anotherChildNode;

    @BeforeEach
    void setupBeforeEach() {
        // Create a CompositeNode with an arbitrary keyword.
        compositeNode = new CompositeNode("testKeyword");
        // Create simple Node instances. The concrete type value is not important
        // for the behaviour of setChildNode; any integer type is acceptable.
        childNode = new Node(1, "first");
        anotherChildNode = new Node(2, "second");
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse between tests.
        compositeNode = null;
        childNode = null;
        anotherChildNode = null;
    }

    /**
     * Supplies tuples of (description, array of Nodes to set in order, expected final node).
     */
//     private static Stream<Arguments> provideNodeSequences() {
//         Node first = new Node(101, "first");
//         Node second = new Node(102, "second");
//         // now resolves via static import
//         Node mock = mock(Node.class);
//         Node anon = new Node(103, "anon") {
//         };
//         return Stream.of(// case: null clears existing child
//         Arguments.of("null clears existing child", new Node[] { first, null }, null), // case: simple non‑null node
//         Arguments.of("store SimpleKeywordNode", new Node[] { new SimpleKeywordNode("sk") }, new SimpleKeywordNode("sk")), // case: mock node
//         Arguments.of("store mock Node", new Node[] { mock }, mock), // case: replace with different node
//         Arguments.of("replace firstNode with secondNode", new Node[] { first, second }, second), // case: anonymous node
//         Arguments.of("store anonymous Node", new Node[] { anon }, anon), // case: self‑reference
//         Arguments.of("store self reference", new Node[] { null, null }, null));
//     }

    @Test
    @DisplayName("setChildNode should store the provided child node")
    void setChildNode_storesProvidedNode() {
        // Given: a CompositeNode with no child (initial state)
        assertNull(compositeNode.getChildNode(), "Pre‑condition: childNode should be null before setting");
        // When: we set a child node
        compositeNode.setChildNode(childNode);
        // Then: the same instance should be returned by getChildNode()
        assertSame(childNode, compositeNode.getChildNode(), "CompositeNode should return the node that was set");
    }

    @Test
    @DisplayName("setChildNode should replace an existing child node")
    void setChildNode_replacesExistingNode() {
        // Given: a CompositeNode already holding a child node
        compositeNode.setChildNode(childNode);
        assertSame(childNode, compositeNode.getChildNode(), "Initial child node should be set correctly");
        // When: we set a different child node
        compositeNode.setChildNode(anotherChildNode);
        // Then: the new node should replace the previous one
        assertSame(anotherChildNode, compositeNode.getChildNode(), "CompositeNode should replace the previous child node with the new one");
        assertNotSame(childNode, compositeNode.getChildNode(), "The original child node should no longer be referenced");
    }

    @Test
    @DisplayName("setChildNode should accept null as a valid value")
    void setChildNode_acceptsNull() {
        // Given: a CompositeNode with a non‑null child
        compositeNode.setChildNode(childNode);
        assertNotNull(compositeNode.getChildNode(), "Pre‑condition: childNode should be non‑null before setting null");
        // When: we set the child node to null
        compositeNode.setChildNode(null);
        // Then: getChildNode should return null
        assertNull(compositeNode.getChildNode(), "CompositeNode should allow null to be set as the child node");
    }

    @Test
    @DisplayName("setChildNode accepts a SimpleKeywordNode instance")
    void setChildNode_acceptsSimpleKeywordNode() {
        // SimpleKeywordNode is a concrete subclass of Node.
        SimpleKeywordNode simpleKeywordNode = new SimpleKeywordNode("simple");
        compositeNode.setChildNode(simpleKeywordNode);
        assertSame(simpleKeywordNode, compositeNode.getChildNode(), "CompositeNode should store a SimpleKeywordNode instance unchanged");
    }

//     @Test
//     @DisplayName("setChildNode accepts a Mockito mock Node")
//     void setChildNode_acceptsMockNode() {
//         // resolved via static import
//         Node mockNode = mock(Node.class);
//         compositeNode.setChildNode(mockNode);
//         assertSame(mockNode, compositeNode.getChildNode(), "CompositeNode should store the mock Node instance unchanged");
//         // Verify that no interaction with the mock occurs during the setter.
//         // resolved via static import
//         verifyNoInteractions(mockNode);
//     }

    @Test
    @DisplayName("setChildNode accepts an anonymous Node implementation")
    void setChildNode_acceptsAnonymousNode() {
        Node anonymousNode = new Node(99, "anon") {
        };
        compositeNode.setChildNode(anonymousNode);
        assertSame(anonymousNode, compositeNode.getChildNode(), "CompositeNode should store the anonymous Node instance unchanged");
    }

    @Test
    @DisplayName("setChildNode can store a self‑reference")
    void setChildNode_selfReference() {
        // Assign the CompositeNode instance to itself.
        compositeNode.setChildNode(compositeNode);
        assertSame(compositeNode, compositeNode.getChildNode(), "CompositeNode should allow self‑reference without throwing");
    }

    @Test
    @DisplayName("setChildNode called twice with the same instance leaves reference unchanged")
    void setChildNode_duplicateInstance() {
        compositeNode.setChildNode(childNode);
        assertSame(childNode, compositeNode.getChildNode(), "First set should store childNode");
        // Second call with the identical instance.
        compositeNode.setChildNode(childNode);
        assertSame(childNode, compositeNode.getChildNode(), "Second set with the same instance should keep the reference unchanged");
    }

    @Test
    @DisplayName("setChildNode sequence: A → B → A restores original reference")
    void setChildNode_sequenceReplaceRestore() {
        Node nodeA = new Node(10, "A");
        Node nodeB = new Node(20, "B");
        compositeNode.setChildNode(nodeA);
        assertSame(nodeA, compositeNode.getChildNode(), "After first set, child should be nodeA");
        compositeNode.setChildNode(nodeB);
        assertSame(nodeB, compositeNode.getChildNode(), "After second set, child should be nodeB");
        compositeNode.setChildNode(nodeA);
        assertSame(nodeA, compositeNode.getChildNode(), "After third set, child should be restored to nodeA");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideNodeSequences")
    @DisplayName("Parameterized scenarios derived from JSON test cases")
    void parameterizedSetChildNodeScenarios(String description, Node[] sequence, Node expected) {
        // Special handling for the self‑reference case where we need the CompositeNode itself.
        if (description.equals("store self reference")) {
            // sequence[0] and sequence[1] are ignored; we set the node to the instance itself.
            compositeNode.setChildNode(compositeNode);
            assertSame(compositeNode, compositeNode.getChildNode(), "Self‑reference should be stored correctly");
            return;
        }
        // Apply each node in the provided sequence.
        for (Node node : sequence) {
            compositeNode.setChildNode(node);
        }
        // Verify the final state matches expectation.
        assertSame(expected, compositeNode.getChildNode(), "Final child node should match expected for scenario: " + description);
    }
}