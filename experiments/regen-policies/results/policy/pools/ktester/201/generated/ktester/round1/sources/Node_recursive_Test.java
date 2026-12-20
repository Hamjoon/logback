package ch.qos.logback.core.subst;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Node_recursive_Test {

    /**
     * Helper to create a simple Node with a given type and payload.
     */
    private Node createNode(Node.Type type, String payload) {
        return new Node(type, payload);
    }

    /**
     * Supplies arguments for {@link #recursive_nullNode_parameterized(Node, StringBuilder, String)}.
     *
     * @return a stream of arguments where the root node is {@code null}
     */
    private static Stream<Arguments> nullRootProvider() {
        return Stream.of(Arguments.of(// root node
        null, // fresh StringBuilder
        new StringBuilder(), // expected content
        "null "));
    }

    @Test
    void recursive_singleNode_appendsNodeAndNull() {
        // GIVEN: a chain consisting of a single node
        Node node = createNode(Node.Type.LITERAL, "single");
        StringBuilder sb = new StringBuilder();
        // WHEN: invoking recursive starting from the node itself
        node.recursive(node, sb);
        // THEN: the output must contain the node's toString followed by " --> null "
        String expected = node.toString() + " --> null ";
        assertEquals(expected, sb.toString(), "Recursive output for a single node should contain the node's toString followed by ' --> null '");
    }

    @Test
    void recursive_multipleNodes_appendsAllInOrderAndNull() {
        // GIVEN: a chain of three nodes linked via setNext()
        Node first = createNode(Node.Type.LITERAL, "first");
        Node second = createNode(Node.Type.LITERAL, "second");
        Node third = createNode(Node.Type.LITERAL, "third");
        first.setNext(second);
        second.setNext(third);
        // third.next is implicitly null
        StringBuilder sb = new StringBuilder();
        // WHEN: invoking recursive from the head of the chain
        first.recursive(first, sb);
        // THEN: each node's toString appears in order, each followed by " --> ",
        // and the chain terminates with "null "
        String expected = first.toString() + " --> " + second.toString() + " --> " + third.toString() + " --> null ";
        assertEquals(expected, sb.toString(), "Recursive output should contain all nodes in the chain in order, each followed by ' --> ', ending with 'null '");
    }

    @Test
    void recursive_nullRoot_appendsOnlyNull() {
        // GIVEN
        Node nullNode = null;
        StringBuilder sb = new StringBuilder();
        // WHEN
        // We can invoke the method on any Node instance because the method is
        // package‑private; using a freshly created dummy node for the call.
        Node dummy = createNode(Node.Type.LITERAL, "dummy");
        dummy.recursive(nullNode, sb);
        // THEN
        String expected = "null ";
        assertEquals(expected, sb.toString(), "When the root node is null, recursive should only append 'null '");
    }

    /**
     * Parameterized version of the null‑root test to demonstrate handling of
     * the JSON‑driven test case group {@code RecursiveMethod_NullNode}.
     */
    @ParameterizedTest(name = "[{index}] null root node")
    @MethodSource("nullRootProvider")
    void recursive_nullNode_parameterized(Node root, StringBuilder sb, String expected) {
        // GIVEN: parameters supplied by the provider (root is null, sb is fresh)
        // WHEN: invoke the method under test
        Node dummy = createNode(Node.Type.LITERAL, "dummy");
        dummy.recursive(root, sb);
        // THEN: verify the exact expected content
        assertEquals(expected, sb.toString(), "Parameterized null‑root test: expected StringBuilder to contain exactly \"" + expected + "\"");
    }
}
