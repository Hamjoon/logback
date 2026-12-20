package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CompositeNode_equals_Test {

    // -----------------------------------------------------------------------
    private CompositeNode nodeA;

    private CompositeNode nodeB;

    @BeforeEach
    void setupBeforeEach() {
        // Create two fresh CompositeNode instances with the same keyword.
        // The keyword is the only argument required by the constructor.
        nodeA = new CompositeNode("keyword");
        nodeB = new CompositeNode("keyword");
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset references to help GC (not strictly required)
        nodeA = null;
        nodeB = null;
    }

    @Test
    void equalsReturnsFalseWhenSuperEqualsIsFalse() {
        // Different keyword => SimpleKeywordNode.equals should be false
        CompositeNode differentKeywordNode = new CompositeNode("otherKeyword");
        assertFalse(nodeA.equals(differentKeywordNode), "equals should return false when super.equals is false (different keyword)");
    }

    @Test
    void equalsReturnsFalseWhenObjectIsNotCompositeNode() {
        Object notACompositeNode = new Object();
        assertFalse(nodeA.equals(notACompositeNode), "equals should return false when the argument is not a CompositeNode");
    }

    @Test
    void equalsReturnsTrueWhenBothChildNodesAreNull() {
        // Both nodes have no childNode set (null by default)
        assertTrue(nodeA.equals(nodeB), "equals should return true when both childNode fields are null and super.equals is true");
    }

    @Test
    void equalsReturnsTrueWhenBothChildNodesAreEqual() {
        // Use the same mock instance for both nodes – reference equality makes
        // the child nodes equal.
        Node sharedChildMock = mock(Node.class);
        nodeA.setChildNode(sharedChildMock);
        nodeB.setChildNode(sharedChildMock);
        assertTrue(nodeA.equals(nodeB), "equals should return true when both childNode fields are non‑null and equal (same reference)");
    }

    @Test
    void equalsReturnsFalseWhenBothChildNodesAreNotEqual() {
        // Two distinct mocks – they are not the same reference, therefore not equal.
        Node childMockA = mock(Node.class);
        Node childMockB = mock(Node.class);
        nodeA.setChildNode(childMockA);
        nodeB.setChildNode(childMockB);
        assertFalse(nodeA.equals(nodeB), "equals should return false when both childNode fields are non‑null but not equal");
    }
}
