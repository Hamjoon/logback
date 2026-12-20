package ch.qos.logback.core.subst;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class Node_dump_Test {

    /**
     * Captures everything that is printed to {@code System.out} during a test.
     */
    private static PrintStream originalOut;

    private ByteArrayOutputStream outContent;

    @BeforeAll
    static void setupBeforeAll() {
        // Keep a reference to the real System.out so we can restore it later.
        originalOut = System.out;
    }

    @BeforeEach
    void setupBeforeEach() {
        outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original System.out after each test.
        System.setOut(originalOut);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Ensure the original System.out is restored even if a test forgets to do it.
        System.setOut(originalOut);
    }

    /**
     * Verifies that {@code dump()} prints the node representation followed by
     * {@code " ->  null"} when the node has no {@code next} reference.
     */
    @Test
    void dump_singleNode_withoutNext_printsSelfAndNull() {
        // given
        Node realNode = new Node(null, "payload");
        Node node = Mockito.spy(realNode);
        when(node.toString()).thenReturn("NodeA");
        // when
        node.dump();
        // then
        String expected = "NodeA ->  null";
        assertEquals(expected, outContent.toString().trim());
    }

    /**
     * Verifies that {@code dump()} correctly recurses through a chain of nodes.
     */
    @Test
    void dump_nodeChain_recursivelyPrintsAllNodes() {
        // given
        Node realNode1 = new Node(null, "payload1");
        Node node1 = Mockito.spy(realNode1);
        when(node1.toString()).thenReturn("Node1");
        Node realNode2 = new Node(null, "payload2");
        Node node2 = Mockito.spy(realNode2);
        when(node2.toString()).thenReturn("Node2");
        // link the nodes
        node1.setNext(node2);
        node2.setNext(null);
        // when
        node1.dump();
        // then
        String expected = "Node1 -> Node2 ->  null";
        assertEquals(expected, outContent.toString().trim());
    }

    /**
     * Verifies that {@code dump()} on a cyclic linked list eventually triggers a
     * {@link StackOverflowError}. The method recurses without cycle detection,
     * so a circular reference leads to infinite recursion.
     */
    @Test
    void dump_WithCyclicReference_throwsStackOverflowError() {
        // given: create two nodes that reference each other, forming a cycle
        Node nodeA = new Node(null, "payloadA");
        Node nodeB = new Node(null, "payloadB");
        // optional: give them deterministic toString() values for readability
        Node spyA = Mockito.spy(nodeA);
        Node spyB = Mockito.spy(nodeB);
        when(spyA.toString()).thenReturn("NodeA");
        when(spyB.toString()).thenReturn("NodeB");
        // create the cycle: A -> B -> A
        spyA.setNext(spyB);
        spyB.setNext(spyA);
        // when / then: invoking dump() should eventually overflow the stack
        assertThrows(StackOverflowError.class, spyA::dump);
    }
}
