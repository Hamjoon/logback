package ch.qos.logback.core.subst;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class Node_recursive_Test {

    /**
     * Helper that creates a simple LITERAL node whose {@code toString()}
     * representation is predictable.
     */
    private Node createLiteralNode(String payload) {
        // The constructor used here mirrors the real production constructor.
        // If the actual class only provides a default constructor, this helper can
        // be adapted accordingly (e.g., via reflection). For the purpose of these
        // tests we assume the (Type, Object) constructor exists.
        return new Node(Node.Type.LITERAL, payload);
    }

    @Test
    void recursive_singleNode_appendsNodeAndNull() {
        // GIVEN a single node
        Node node = createLiteralNode("single");
        StringBuilder sb = new StringBuilder();
        // WHEN invoking recursive starting from the node itself
        node.recursive(node, sb);
        // THEN the StringBuilder should contain the node's toString() followed by " --> null "
        String expected = node.toString() + " --> null ";
        assertEquals(expected, sb.toString(), "Recursive on a single node should append its toString() followed by \" --> null \"");
    }

    @Test
    void recursive_multipleNodes_appendsAllInOrderAndNull() {
        // GIVEN a chain of three nodes: first -> second -> third
        Node first = createLiteralNode("first");
        Node second = createLiteralNode("second");
        Node third = createLiteralNode("third");
        first.setNext(second);
        second.setNext(third);
        // third.next remains null
        StringBuilder sb = new StringBuilder();
        // WHEN invoking recursive starting from the first node
        first.recursive(first, sb);
        // THEN the StringBuilder should contain each node's toString() in order,
        // each followed by " --> ", and finally "null "
        String expected = new StringBuilder().append(first.toString()).append(" --> ").append(second.toString()).append(" --> ").append(third.toString()).append(" --> ").append("null ").toString();
        assertEquals(expected, sb.toString(), "Recursive should walk the whole chain and finish with \"null \"");
    }

    @Test
    void recursive_nullArgument_appendsOnlyNull() {
        // GIVEN
        StringBuilder sb = new StringBuilder();
        // WHEN
        // The method is package‑private, so we can invoke it on any Node instance.
        // Passing null as the starting node should result in only the final "null ".
        // dummy is not used as the start node
        Node dummy = createLiteralNode("dummy");
        dummy.recursive(null, sb);
        // THEN
        assertEquals("null ", sb.toString(), "When the supplied node is null the method should directly append \"null \"");
    }

    @Test
    void recursive_nullStringBuilder_throwsNullPointerException() {
        // GIVEN a non‑null node and a null StringBuilder
        Node node = createLiteralNode("any");
        // WHEN/THEN invoking recursive with a null StringBuilder should throw NPE
        assertThrows(NullPointerException.class, () -> node.recursive(node, null), "Calling recursive with a null StringBuilder should throw NullPointerException");
    }
}
