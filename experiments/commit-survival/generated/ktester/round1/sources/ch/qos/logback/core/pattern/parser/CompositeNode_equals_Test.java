package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CompositeNode_equals_Test {

    /**
     * Provides the arguments for {@link #equals_superEqualsFalse_returnsFalse(Object)}.
     */
    static Stream<Arguments> superEqualsFalseProvider() {
        return Stream.of(// super.equals(null) → false
        Arguments.of(null), // unrelated type → super.equals false
        Arguments.of(new Object()));
    }

    /**
     * When the super implementation of {@code equals} returns {@code false}
     * (different keywords), the method must return {@code false}.
     */
    @Test
    void equals_superEqualsFalse_returnsFalse() {
        CompositeNode node1 = new CompositeNode("keyword1");
        // different keyword → super.equals false
        CompositeNode node2 = new CompositeNode("keyword2");
        assertFalse(node1.equals(node2), "CompositeNode should return false when super.equals is false");
    }

    /**
     * When the argument is not a {@link CompositeNode}, the method must return {@code false}.
     */
    @Test
    void equals_notCompositeNode_returnsFalse() {
        CompositeNode node = new CompositeNode("kw");
        // not a CompositeNode
        Object other = new Object();
        assertFalse(node.equals(other), "CompositeNode should return false when compared with a non‑CompositeNode");
    }

    /**
     * Both nodes have {@code null} child nodes – equality should be {@code true}
     * provided the super part matches.
     */
    @Test
    void equals_bothChildrenNull_returnsTrue() {
        CompositeNode node1 = new CompositeNode("kw");
        // same keyword → super.equals true
        CompositeNode node2 = new CompositeNode("kw");
        // childNode defaults to null
        assertTrue(node1.equals(node2), "CompositeNode should be equal when both child nodes are null");
    }

    /**
     * One node has a {@code null} child while the other has a non‑null child –
     * equality must be {@code false}.
     */
    @Test
    void equals_oneChildNull_returnsFalse() {
        CompositeNode nodeWithNull = new CompositeNode("kw");
        CompositeNode nodeWithChild = new CompositeNode("kw");
        Node child = mock(Node.class);
        nodeWithChild.setChildNode(child);
        assertFalse(nodeWithNull.equals(nodeWithChild), "CompositeNode should be false when one child is null and the other is not");
    }

    /**
     * Both nodes have the same (reference‑identical) child node – equality should be {@code true}.
     */
    @Test
    void equals_childrenReferenceEqual_returnsTrue() {
        CompositeNode node1 = new CompositeNode("kw");
        CompositeNode node2 = new CompositeNode("kw");
        Node child = mock(Node.class);
        node1.setChildNode(child);
        // same instance → equals true
        node2.setChildNode(child);
        assertTrue(node1.equals(node2), "CompositeNode should be equal when both have the same child node instance");
    }

    /**
     * Both nodes have different child instances – equality must be {@code false}.
     */
    @Test
    void equals_childrenNotEqual_returnsFalse() {
        CompositeNode node1 = new CompositeNode("kw");
        CompositeNode node2 = new CompositeNode("kw");
        Node child1 = mock(Node.class);
        Node child2 = mock(Node.class);
        node1.setChildNode(child1);
        // different instances → equals false
        node2.setChildNode(child2);
        assertFalse(node1.equals(node2), "CompositeNode should be false when child nodes are different instances");
    }

    /**
     * When the super implementation of {@code equals} returns {@code false}
     * (different keywords), the method must return {@code false}.
     */
    @Test
    void equals_superEqualsFalse_dueToDifferentKeyword_returnsFalse() {
        CompositeNode node1 = new CompositeNode("keyword1");
        // different keyword → super.equals false
        CompositeNode node2 = new CompositeNode("keyword2");
        assertFalse(node1.equals(node2), "CompositeNode should return false when super.equals is false because of different keywords");
    }
}
