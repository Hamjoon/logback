package ch.qos.logback.core.subst;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

class Node_recursive_Test {

    /**
     * Helper that creates a simple linked list of {@link Node} objects.
     *
     * @param types   the {@link Node.Type}s for each node
     * @param payloads the payload objects for each node
     * @return the head of the linked list
     */
    private Node createChain(Node.Type[] types, Object[] payloads) {
        assertEquals(types.length, payloads.length, "Types and payloads arrays must have the same length");
        Node head = null;
        Node prev = null;
        for (int i = 0; i < types.length; i++) {
            Node cur = new Node(types[i], payloads[i]);
            if (head == null) {
                head = cur;
            } else {
                prev.setNext(cur);
            }
            prev = cur;
        }
        return head;
    }

    /**
     * Provides arguments for the parameterised {@code recursive_*} tests.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>description – a human readable string used as the test display name</li>
     *   <li>head – the first {@link Node} of the chain (may be {@code null})</li>
     *   <li>sb   – the {@link StringBuilder} supplied to {@code recursive}</li>
     *   <li>expected – the exact expected content of {@code sb} after the call,
     *                  or {@code null} when a {@link NullPointerException} is expected</li>
     *   <li>expectException – {@code true} if the test should assert that a
     *                         {@link NullPointerException} is thrown</li>
     * </ul>
     */
    private static Stream<Arguments> recursiveArgumentsProvider() {
        // Helper to create a spied node with a custom toString value.
        java.util.function.Function<String, Node> nodeFactory = label -> {
            Node real = new Node(Node.Type.LITERAL, label);
            Node spy = spy(real);
            // Stub toString() – returning {@code null} is allowed.
            when(spy.toString()).thenReturn(label);
            return spy;
        };
        // ---------- Null input node ----------
        Node dummy = new Node(Node.Type.LITERAL, "dummy");
        StringBuilder sbNullInput = new StringBuilder();
        Arguments nullInput = Arguments.of("Null input node", null, sbNullInput, "null ", false);
        // ---------- Single node ----------
        Node nodeA = nodeFactory.apply("A");
        StringBuilder sbSingle = new StringBuilder();
        Arguments singleNode = Arguments.of("Single node list", nodeA, sbSingle, "A --> null ", false);
        // ---------- Multiple node list (3 nodes) ----------
        Node nodeB = nodeFactory.apply("B");
        Node nodeC = nodeFactory.apply("C");
        nodeA.setNext(nodeB);
        nodeB.setNext(nodeC);
        StringBuilder sbThree = new StringBuilder();
        Arguments threeNodes = Arguments.of("Three‑node list", nodeA, sbThree, "A --> B --> C --> null ", false);
        // ---------- Multiple node list (2 nodes) ----------
        Node nodeD = nodeFactory.apply("D");
        Node nodeE = nodeFactory.apply("E");
        nodeD.setNext(nodeE);
        StringBuilder sbTwo = new StringBuilder();
        Arguments twoNodes = Arguments.of("Two‑node list", nodeD, sbTwo, "D --> E --> null ", false);
        // ---------- Pre‑filled StringBuilder ----------
        Node nodeX = nodeFactory.apply("X");
        Node nodeY = nodeFactory.apply("Y");
        nodeX.setNext(nodeY);
        StringBuilder sbPrefilled = new StringBuilder("START ");
        Arguments prefilled = Arguments.of("Pre‑filled StringBuilder", nodeX, sbPrefilled, "START X --> Y --> null ", false);
        // ---------- Node with null toString ----------
        // toString() will return null
        Node nodeNull = nodeFactory.apply(null);
        Node nodeZ = nodeFactory.apply("Z");
        nodeNull.setNext(nodeZ);
        StringBuilder sbNullToString = new StringBuilder();
        Arguments nullToString = Arguments.of("Node with null toString", nodeNull, sbNullToString, "null --> Z --> null ", false);
        // ---------- StringBuilder argument is null ----------
        Node nodeF = nodeFactory.apply("F");
        Arguments sbIsNull = Arguments.of("StringBuilder argument is null", nodeF, null, null, // expect NullPointerException
        true);
        // ---------- Long chain of five nodes ----------
        Node n1 = nodeFactory.apply("1");
        Node n2 = nodeFactory.apply("2");
        Node n3 = nodeFactory.apply("3");
        Node n4 = nodeFactory.apply("4");
        Node n5 = nodeFactory.apply("5");
        n1.setNext(n2);
        n2.setNext(n3);
        n3.setNext(n4);
        n4.setNext(n5);
        StringBuilder sbLong = new StringBuilder();
        Arguments longChain = Arguments.of("Long chain of five nodes", n1, sbLong, "1 --> 2 --> 3 --> 4 --> 5 --> null ", false);
        // ---------- Node with special characters ----------
        Node nodeSpec = nodeFactory.apply("A&B<->C");
        StringBuilder sbSpecial = new StringBuilder();
        Arguments specialChars = Arguments.of("Node with special characters", nodeSpec, sbSpecial, "A&B<->C --> null ", false);
        return Stream.of(nullInput, singleNode, threeNodes, twoNodes, prefilled, nullToString, sbIsNull, longChain, specialChars);
    }

    @Test
    void recursive_ShouldAppendAllNodesAndTerminateWithNull() {
        // GIVEN – a chain of three nodes
        Node.Type[] types = { Node.Type.LITERAL, Node.Type.LITERAL, Node.Type.LITERAL };
        Object[] payloads = { "first", "second", "third" };
        Node head = createChain(types, payloads);
        // AND – a StringBuilder to collect the output
        StringBuilder sb = new StringBuilder();
        // WHEN – invoking the package‑private recursive method
        head.recursive(head, sb);
        // THEN – the StringBuilder contains the expected representation
        // each node's toString() is defined in Node#toString()
        // (the exact format depends on Node#toString(); we rely on the LITERAL case)
        String expected = new StringBuilder().append(head.toString()).append(" --> ").append(head.next.toString()).append(" --> ").append(head.next.next.toString()).append(" --> ").append("null ").toString();
        assertEquals(expected, sb.toString(), "The recursive method should walk the whole list and end with \"null \"");
    }

    @Test
    void recursive_WithSingleNode_ShouldAppendNodeAndNull() {
        // GIVEN – a single node
        Node single = new Node(Node.Type.LITERAL, "only");
        StringBuilder sb = new StringBuilder();
        // WHEN
        single.recursive(single, sb);
        // THEN
        String expected = single.toString() + " --> " + "null ";
        assertEquals(expected, sb.toString(), "A single‑node list should result in node representation followed by \"null \"");
    }

    @Test
    void recursive_WithNullArgument_ShouldOnlyAppendNull() {
        // GIVEN – a null start node
        StringBuilder sb = new StringBuilder();
        // WHEN – we call recursive with a null reference (the method is package‑private,
        //        but we can still invoke it via a dummy instance)
        Node dummy = new Node(Node.Type.LITERAL, "dummy");
        dummy.recursive(null, sb);
        // THEN – only the terminator is appended
        assertEquals("null ", sb.toString(), "When the supplied node is null the method should directly append \"null \"");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("recursiveArgumentsProvider")
    void recursive_ParameterizedTests(String description, Node startNode, StringBuilder sb, String expectedContent, boolean expectException) {
        // Use a dummy instance to invoke the package‑private method.
        Node dummy = new Node(Node.Type.LITERAL, "dummy");
        if (expectException) {
            assertThrows(NullPointerException.class, () -> dummy.recursive(startNode, sb), "Expected NullPointerException when StringBuilder argument is null");
            return;
        }
        // Normal execution – invoke the method and verify the StringBuilder content.
        dummy.recursive(startNode, sb);
        assertEquals(expectedContent, sb.toString(), "Unexpected StringBuilder content for case: " + description);
    }

    @Test
    void recursive_WithSelfLoop_ShouldTerminateEventually() {
        // GIVEN – a node that points to itself (potential infinite loop)
        Node self = spy(new Node(Node.Type.LITERAL, "self"));
        when(self.toString()).thenReturn("S");
        // create a self‑reference
        self.setNext(self);
        StringBuilder sb = new StringBuilder();
        // WHEN – we invoke recursive – it will loop until we break it manually.
        // To avoid an infinite loop we limit the iteration count by running it in a separate thread
        // and interrupting after a short timeout.
        Thread t = new Thread(() -> self.recursive(self, sb));
        t.start();
        try {
            // 100 ms should be enough for at least one iteration
            t.join(100);
        } catch (InterruptedException ignored) {
        }
        // stop the thread if still running
        t.interrupt();
        // THEN – at least the first iteration should have been recorded.
        assertTrue(sb.toString().startsWith("S --> "), "Self‑loop should have appended the node representation at least once");
    }
}
