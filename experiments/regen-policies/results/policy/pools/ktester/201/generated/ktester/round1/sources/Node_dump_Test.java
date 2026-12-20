package ch.qos.logback.core.subst;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class Node_dump_Test {

    /**
     * Original System.out so we can restore it after each test
     */
    private static PrintStream originalOut;

    /**
     * Stream that captures whatever is printed to System.out
     */
    private ByteArrayOutputStream outContent;

    /**
     * Helper subclass that allows us to control the result of {@code toString()}.
     */
    private static class TestNode extends Node {

        private final String name;

        TestNode(String name) {
            // Use a non‑null {@code Type} to avoid NPEs in {@link Node#dump()}.
            super(Node.Type.LITERAL, null);
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    /**
     * A node whose {@code toString()} returns {@code null}.
     */
    private static class NullStringNode extends Node {

        NullStringNode() {
            // Again, a valid {@code Type} is required.
            super(Node.Type.LITERAL, null);
        }

        @Override
        public String toString() {
            return null;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Keep a reference to the real System.out
        originalOut = System.out;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Redirect System.out to our own stream before each test
        outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original System.out after each test
        System.setOut(originalOut);
    }

    /**
     * Verifies that {@link Node#dump()} prints the string representation of the node,
     * followed by " -> ", and then recursively prints the next node (if any). When the
     * chain ends, it should print " null".
     *
     * The test uses Mockito spies to stub {@code toString()} so that we have a
     * deterministic output independent of the actual {@code Node#toString()}
     * implementation.
     */
    @Test
    void dump_shouldPrintChainIncludingNullTerminator() {
        // GIVEN – two nodes forming a chain: node1 -> node2 -> null
        Node node1 = spy(new Node(Node.Type.LITERAL, "payload1"));
        Node node2 = spy(new Node(Node.Type.LITERAL, "payload2"));
        // Stub toString() to return predictable identifiers
        when(node1.toString()).thenReturn("node1");
        when(node2.toString()).thenReturn("node2");
        // Build the chain
        node1.setNext(node2);
        // node2.next stays null (default)
        // WHEN – invoke dump on the head of the chain
        node1.dump();
        // THEN – the captured output must match the expected format
        String expected = "node1 -> node2 ->  null";
        assertEquals(expected, outContent.toString(), "dump() should print the whole chain followed by \" null\"");
    }

    @Test
    void dump_nextIsNull_printsSelfAndNullTerminator() {
        // NodeA with next == null
        TestNode nodeA = new TestNode("NodeA");
        // explicit, though default is null
        nodeA.setNext(null);
        nodeA.dump();
        assertEquals("NodeA ->  null", outContent.toString(), "A node with null next should print its toString() followed by \" ->  null\"");
    }

    @Test
    void dump_nextIsSingleNonNullNode_printsBothAndNullTerminator() {
        // NodeA -> NodeB -> null
        TestNode nodeA = new TestNode("NodeA");
        TestNode nodeB = new TestNode("NodeB");
        nodeA.setNext(nodeB);
        nodeB.setNext(null);
        nodeA.dump();
        assertEquals("NodeA -> NodeB ->  null", outContent.toString(), "Chain of two nodes should be printed correctly");
    }

    @Test
    void dump_chainOfThreeNodes_printsAllAndNullTerminator() {
        // NodeA -> NodeB -> NodeC -> null
        TestNode nodeA = new TestNode("NodeA");
        TestNode nodeB = new TestNode("NodeB");
        TestNode nodeC = new TestNode("NodeC");
        nodeA.setNext(nodeB);
        nodeB.setNext(nodeC);
        nodeC.setNext(null);
        nodeA.dump();
        assertEquals("NodeA -> NodeB -> NodeC ->  null", outContent.toString(), "Three‑node chain should be printed in order");
    }

    @Test
    void dump_toStringReturnsNull_printsLiteralNullAndNullTerminator() {
        // Node whose toString() returns null
        NullStringNode node = new NullStringNode();
        node.setNext(null);
        node.dump();
        // The literal string "null" is produced by String.valueOf(null)
        assertEquals("null ->  null", outContent.toString(), "Node with null toString() should print the literal \"null\"");
    }

    @Test
    void dump_toStringReturnsEmptyString_printsOnlySeparatorAndNullTerminator() {
        // Node with empty string as its toString()
        TestNode node = new TestNode("");
        node.setNext(null);
        node.dump();
        assertEquals(" ->  null", outContent.toString(), "Node with empty toString() should print nothing before the separator");
    }

    @Test
    void dump_nextNodeHasSpecialCharacters_printsThemUnchanged() {
        // NodeA -> Node@#%$ -> null
        TestNode nodeA = new TestNode("NodeA");
        TestNode nodeSpecial = new TestNode("Node@#%$");
        nodeA.setNext(nodeSpecial);
        nodeSpecial.setNext(null);
        nodeA.dump();
        assertEquals("NodeA -> Node@#%$ ->  null", outContent.toString(), "Special characters in toString() must be printed verbatim");
    }

    @Test
    void dump_selfReferentialNode_throwsStackOverflowError() {
        // Create a node that points to itself, forming a cycle.
        TestNode node = new TestNode("Self");
        node.setNext(node);
        // The recursive dump will eventually overflow the stack.
        assertThrows(StackOverflowError.class, node::dump, "A self‑referential node should cause StackOverflowError due to infinite recursion");
    }
}
