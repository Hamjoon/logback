package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
// needed for Mockito.mock(...)
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class CompositeNode_getChildNode_Test {

    private static final String KEYWORD = "testKeyword";

    private CompositeNode compositeNode;

    @Mock
    private Node // Mockito will provide a dummy implementation
    mockChildNode;

    /**
     * A minimal mutable implementation of {@link Node} used only for the
     * reference‑equality test. It stores a simple value that can be changed
     * via the inherited {@code setValue(Object)} method.
     */
    private static class DummyNode extends Node {

        DummyNode(Object value) {
            // Node has a package‑private constructor that takes the node type.
            // The concrete type is irrelevant for this test, so we use 0.
            super(0);
//             setValue(value);
        }

        // -----------------------------------------------------------------
        // Implementations of the abstract members of {@link Node}
        // -----------------------------------------------------------------
//         @Override
//         public void accept(NodeVisitor visitor) {
//             // no‑op for the test
//         }

//         @Override
//         public String getValueString() {
//             Object v = getValue();
//             return v == null ? null : v.toString();
//         }

        @Override
        public void setNext(Node next) {
            // no‑op
        }

        @Override
        public Node getNext() {
            return null;
        }

//         @Override
//         public void setParent(Node parent) {
//             // no‑op
//         }

//         @Override
//         public Node getParent() {
//             return null;
//         }

//         @Override
//         public void setPrevious(Node previous) {
//             // no‑op
//         }

//         @Override
//         public Node getPrevious() {
//             return null;
//         }

//         @Override
//         public boolean isLiteral() {
//             return false;
//         }
        // -----------------------------------------------------------------
    }

    @BeforeEach
    void setupBeforeEach() {
        // The constructor of CompositeNode is package‑private; the test class
        // resides in the same package, so it can be instantiated directly.
        compositeNode = new CompositeNode(KEYWORD);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC and avoid accidental reuse.
        compositeNode = null;
    }

    @Test
    @DisplayName("getChildNode() returns null when no child has been set")
    void shouldReturnNullWhenChildNotSet() {
        // When
        Node result = compositeNode.getChildNode();
        // Then
        assertNull(result, "Expected childNode to be null before any assignment");
    }

    @Test
    @DisplayName("getChildNode() returns the node that was set via setChildNode()")
    void shouldReturnAssignedChildNode() {
        // Given
        compositeNode.setChildNode(mockChildNode);
        // When
        Node result = compositeNode.getChildNode();
        // Then
        assertSame(mockChildNode, result, "getChildNode() should return the exact instance that was set");
    }

    @Test
    @DisplayName("Second setChildNode() call overwrites the first")
    void shouldOverwriteChildNodeWhenSetTwice() {
        // Given two distinct mock nodes
        // provided by @Mock
        Node firstNode = mockChildNode;
        // a second mock
        Node secondNode = Mockito.mock(Node.class);
        // First assignment
        compositeNode.setChildNode(firstNode);
        // Overwrite with second assignment
        compositeNode.setChildNode(secondNode);
        // When
        Node result = compositeNode.getChildNode();
        // Then
        assertSame(secondNode, result, "The second setChildNode() call should replace the first node");
    }

    @Test
    @DisplayName("Setting child node to null clears the previously stored node")
    void shouldReturnNullWhenChildCleared() {
        // Given a non‑null child
        compositeNode.setChildNode(mockChildNode);
        // When we clear it
        compositeNode.setChildNode(null);
        // Then
        assertNull(compositeNode.getChildNode(), "After setting childNode to null, getChildNode() should return null");
    }

//     @Test
//     @DisplayName("getChildNode() returns the actual stored reference (no copy)")
//     void shouldReturnReferenceNotCopy() {
//         // Use a simple mutable implementation of Node
//         DummyNode mutableNode = new DummyNode("initial");
//         compositeNode.setChildNode(mutableNode);
//         // Retrieve the node and mutate it via the returned reference
//         Node returnedNode = compositeNode.getChildNode();
//         assertTrue(returnedNode instanceof DummyNode, "Returned node should be of type DummyNode");
//         // Mutate the stored value through the returned reference
//         returnedNode.setValue("mutated");
//         // Verify that the internal state of compositeNode reflects the mutation
//         Node internalNode = compositeNode.getChildNode();
//         assertTrue(internalNode instanceof DummyNode, "Internal node should still be DummyNode");
//         assertEquals("mutated", internalNode.getValue(), "Mutation through the returned reference must affect the stored instance");
//     }
}