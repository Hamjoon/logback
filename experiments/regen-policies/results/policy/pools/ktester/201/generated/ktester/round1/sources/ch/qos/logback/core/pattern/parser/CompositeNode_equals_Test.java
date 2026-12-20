package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
// class CompositeNode_equals_Test {

    @Test
    void equals_returnsFalse_whenSuperEqualsIsFalse() {
        // Arrange: two CompositeNode instances with different keywords
        CompositeNode nodeA = new CompositeNode("keywordA");
        // different keyword → super.equals = false
        CompositeNode nodeB = new CompositeNode("keywordB");
        // Act
        boolean result = nodeA.equals(nodeB);
        // Assert
        assertFalse(result, "equals should be false when super.equals is false");
    }

    @Test
    void equals_returnsFalse_whenObjectIsNotCompositeNode() {
        CompositeNode node = new CompositeNode("sameKeyword");
        String notACompositeNode = "I am just a String";
        boolean result = node.equals(notACompositeNode);
        assertFalse(result, "equals should be false when the argument is not a CompositeNode");
    }

    @Test
    void equals_returnsTrue_whenBothChildNodesAreNull() {
        CompositeNode node1 = new CompositeNode("sameKeyword");
        CompositeNode node2 = new CompositeNode("sameKeyword");
        // childNode defaults to null for both
        assertTrue(node1.equals(node2), "equals should be true when both childNode fields are null");
    }

    @Test
    void equals_returnsFalse_whenOneChildNodeIsNull() {
        CompositeNode nodeWithNull = new CompositeNode("sameKeyword");
        CompositeNode nodeWithChild = new CompositeNode("sameKeyword");
        Node mockChild = mock(Node.class);
        nodeWithChild.setChildNode(mockChild);
        assertFalse(nodeWithNull.equals(nodeWithChild), "equals should be false when only one instance has a non‑null childNode");
        assertFalse(nodeWithChild.equals(nodeWithNull), "equals should be false when only one instance has a non‑null childNode");
    }

    @Test
    void equals_returnsTrue_whenBothChildNodesAreEqual() {
        CompositeNode nodeA = new CompositeNode("sameKeyword");
        CompositeNode nodeB = new CompositeNode("sameKeyword");
        Node childA = mock(Node.class);
        Node childB = mock(Node.class);
        // Configure the mock to consider them equal
        when(childA.equals(childB)).thenReturn(true);
        when(childB.equals(childA)).thenReturn(true);
        nodeA.setChildNode(childA);
        nodeB.setChildNode(childB);
        assertTrue(nodeA.equals(nodeB), "equals should be true when both childNode objects are equal");
    }

    @Test
    void equals_returnsFalse_whenBothChildNodesAreNotEqual() {
        CompositeNode nodeA = new CompositeNode("sameKeyword");
        CompositeNode nodeB = new CompositeNode("sameKeyword");
        Node childA = mock(Node.class);
        Node childB = mock(Node.class);
        // Configure the mock to consider them NOT equal
        when(childA.equals(childB)).thenReturn(false);
        when(childB.equals(childA)).thenReturn(false);
        nodeA.setChildNode(childA);
        nodeB.setChildNode(childB);
        assertFalse(nodeA.equals(nodeB), "equals should be false when childNode objects are not equal");
    }

    @Test
    void equals_throwsNullPointerException_whenArgumentIsNull() {
        CompositeNode node = new CompositeNode("someKeyword");
        // The superclass (SimpleKeywordNode) does not guard against null,
        // therefore a NullPointerException is expected.
        assertThrows(NullPointerException.class, () -> node.equals(null), "Calling equals(null) should throw NullPointerException");
    }

    @Override
    public abstract boolean equals(Object obj);
}