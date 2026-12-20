package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CompositeNode_getChildNode_Test {

    private static final String KEYWORD = "testKeyword";

    private CompositeNode compositeNode;

    @Mock
    private Node // a dummy child node supplied by Mockito
    mockChildNode;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh CompositeNode for each test.
        compositeNode = new CompositeNode(KEYWORD);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid accidental cross‑test contamination.
        compositeNode = null;
    }

    @Test
    @DisplayName("getChildNode() returns null when no child has been set")
    void getChildNode_ReturnsNull_ByDefault() {
        // Given: a freshly created CompositeNode (setUp already performed)
        // When
        Node result = compositeNode.getChildNode();
        // Then
        assertNull(result, "Expected childNode to be null when not explicitly set");
    }

    @Test
    @DisplayName("getChildNode() returns the node that was set via setChildNode()")
    void getChildNode_ReturnsSetNode() {
        // Given: a CompositeNode and a mock child node
        compositeNode.setChildNode(mockChildNode);
        // When
        Node result = compositeNode.getChildNode();
        // Then
        assertSame(mockChildNode, result, "Expected getChildNode() to return the exact instance supplied to setChildNode()");
    }

    @Test
    @DisplayName("getChildNode() returns null after setChildNode(null) is called")
    void getChildNode_ReturnsNull_AfterExplicitNull() {
        // Given: set a non‑null node first to ensure the field is not already null
        compositeNode.setChildNode(mockChildNode);
        // When: explicitly clear it
        compositeNode.setChildNode(null);
        // Then
        assertNull(compositeNode.getChildNode(), "Expected childNode to be null after calling setChildNode(null)");
    }

    @Test
    @DisplayName("Repeated calls to getChildNode() return the same instance (idempotent)")
    void getChildNode_RepeatedCalls_ReturnSameInstance() {
        // Given
        compositeNode.setChildNode(mockChildNode);
        // When / Then
        Node first = compositeNode.getChildNode();
        Node second = compositeNode.getChildNode();
        Node third = compositeNode.getChildNode();
        assertAll(() -> assertSame(mockChildNode, first, "First call should return the set instance"), () -> assertSame(first, second, "Second call should return the same reference as first"), () -> assertSame(second, third, "Third call should return the same reference as second"));
    }

    @Test
    @DisplayName("A subclass of Node is returned unchanged (polymorphic handling)")
    void getChildNode_ReturnsSubclassInstanceUnchanged() {
        // Use a Mockito mock to represent a concrete subclass instance of Node
        Node subclassNode = mock(Node.class, "subclassNode");
        compositeNode.setChildNode(subclassNode);
        Node result = compositeNode.getChildNode();
        assertSame(subclassNode, result, "Expected the exact subclass instance to be returned unchanged");
    }

    @Test
    @DisplayName("After setting NodeA then NodeB, getChildNode() returns NodeB")
    void getChildNode_ReturnsMostRecentNode() {
        Node nodeA = mock(Node.class, "nodeA");
        Node nodeB = mock(Node.class, "nodeB");
        compositeNode.setChildNode(nodeA);
        compositeNode.setChildNode(nodeB);
        assertSame(nodeB, compositeNode.getChildNode(), "Expected the most recently set node (NodeB) to be returned");
    }

    @Test
    @DisplayName("Clearing a previously set node with setChildNode(null) yields null")
    void getChildNode_ReturnsNull_AfterClear() {
        Node nodeA = mock(Node.class, "nodeA");
        compositeNode.setChildNode(nodeA);
        compositeNode.setChildNode(null);
        assertNull(compositeNode.getChildNode(), "Expected null after clearing the previously set child node");
    }

    @Test
    @DisplayName("Setting the same node twice consecutively leaves the reference unchanged")
    void getChildNode_IdempotentReassignment() {
        Node nodeA = mock(Node.class, "nodeA");
        compositeNode.setChildNode(nodeA);
        // second assignment with the same instance
        compositeNode.setChildNode(nodeA);
        assertSame(nodeA, compositeNode.getChildNode(), "Expected the same instance after idempotent reassignment");
    }

    @Test
    @DisplayName("A dynamic proxy implementing Node is returned unchanged")
    void getChildNode_ReturnsProxyNodeUnchanged() {
        // Create a simple proxy that implements Node and does nothing special
        InvocationHandler handler = (proxy, method, args) -> {
            // For methods returning primitives, return default values
            if (method.getReturnType().isPrimitive()) {
                if (method.getReturnType() == boolean.class)
                    return false;
                if (method.getReturnType() == char.class)
                    return '\0';
                return 0;
            }
            return null;
        };
        Node proxyNode = (Node) Proxy.newProxyInstance(Node.class.getClassLoader(), new Class<?>[] { Node.class }, handler);
        compositeNode.setChildNode(proxyNode);
        Node result = compositeNode.getChildNode();
        assertSame(proxyNode, result, "Expected the proxy instance to be returned unchanged");
    }

    @Test
    @DisplayName("Two CompositeNode instances maintain independent childNode state")
    void getChildNode_InstanceIsolation() {
        // First CompositeNode with its own child
        CompositeNode node1 = new CompositeNode("first");
        Node child1 = mock(Node.class, "child1");
        node1.setChildNode(child1);
        // Second CompositeNode with a different child
        CompositeNode node2 = new CompositeNode("second");
        Node child2 = mock(Node.class, "child2");
        node2.setChildNode(child2);
        // Verify isolation
        assertAll(() -> assertSame(child1, node1.getChildNode(), "CompositeNode1 should return its own child (child1)"), () -> assertSame(child2, node2.getChildNode(), "CompositeNode2 should return its own child (child2)"), () -> assertNotSame(node1.getChildNode(), node2.getChildNode(), "Children of different CompositeNode instances must not be the same"));
    }

    @Test
    @DisplayName("Changing child of one CompositeNode does not affect another")
    void getChildNode_IsolationAfterModification() {
        // Setup two nodes
        CompositeNode node1 = new CompositeNode("first");
        CompositeNode node2 = new CompositeNode("second");
        Node child1 = mock(Node.class, "child1");
        Node child2 = mock(Node.class, "child2");
        node1.setChildNode(child1);
        // initially both share the same instance
        node2.setChildNode(child1);
        // Change node2's child
        node2.setChildNode(child2);
        // Verify that node1 still sees child1
        assertAll(() -> assertSame(child1, node1.getChildNode(), "Node1 should still reference its original child after Node2 changes"), () -> assertSame(child2, node2.getChildNode(), "Node2 should reference the newly set child"));
    }
}
