package ch.qos.logback.core.subst;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Node_dump_Test {

    /**
     * Original {@code System.out} so it can be restored after each test.
     */
    private static PrintStream originalOut;

    /**
     * Stream that captures the output of {@code System.out}.
     */
    private ByteArrayOutputStream outContent;

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve the original System.out once for the whole test run.
        originalOut = System.out;
    }

    @BeforeEach
    void setupBeforeEach() {
        outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original System.out so other tests are not affected.
        System.setOut(originalOut);
    }

    /**
     * Verifies that {@code dump()} prints the node itself followed by
     * {@code " -> null"} when there is no next node.
     */
    @Test
    void dump_withoutNext_printsSelfAndNull() {
        // given
        Node node = new Node(null, "payload");
        // when
        node.dump();
        // then
        String output = outContent.toString();
        // The output must contain the node's toString representation,
        // the arrow delimiter and the literal " null".
        assertTrue(output.contains(" -> "), "Output should contain the arrow delimiter");
        assertTrue(output.endsWith(" null"), "Output should end with \" null\" when there is no next node");
    }

    /**
     * Verifies that {@code dump()} recursively prints the whole chain.
     * The expected output format for two nodes is:
     * <pre>
     * node1.toString() -> node2.toString() ->  null
     * </pre>
     */
    @Test
    void dump_withNext_recursivelyPrintsChain() {
        // given
        Node first = new Node(null, "first");
        Node second = new Node(null, "second");
        // link the two nodes
        first.setNext(second);
        // when
        first.dump();
        // then
        String output = outContent.toString();
        // The output should contain two arrow delimiters (first -> second -> null)
        int firstArrow = output.indexOf(" -> ");
        assertTrue(firstArrow > 0, "First arrow delimiter must be present");
        int secondArrow = output.indexOf(" -> ", firstArrow + 4);
        assertTrue(secondArrow > firstArrow, "Second arrow delimiter must be present");
        assertTrue(output.endsWith(" null"), "Output should end with \" null\" after the last node");
    }

    /**
     * Group: dumpSingleNode
     * <p>
     * A node whose {@code toString()} is overridden to return the constant
     * string {@code "A"}. The expected dump output is exactly:
     * <pre>
     * A ->  null
     * </pre>
     */
    @Test
    void dumpSingleNode_printsExactRepresentation() {
        // given – subclass Node to control toString()
        Node node = new Node(null, "ignored") {

            @Override
            public String toString() {
                return "A";
            }
        };
        // when
        node.dump();
        // then
        String output = outContent.toString();
        // The dump method prints: node.toString() + " -> " + " null"
        // Note that there are two spaces before "null" because the original
        // implementation prints a space after the arrow and before "null".
        assertEquals("A ->  null", output.trim(), "The output must match the exact expected string for a single node");
    }

    /**
     * Group: dumpToStringThrowsException
     * <p>
     * A node whose {@code toString()} throws {@link IllegalStateException}.
     * The exception should propagate out of {@code dump()} without being
     * swallowed.
     */
    @Test
    void dumpToStringThrowsException_propagatesException() {
        // given – node with a throwing toString()
        Node node = new Node(null, "ignored") {

            @Override
            public String toString() {
                throw new IllegalStateException("forced");
            }
        };
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, node::dump, "dump() must propagate IllegalStateException thrown by toString()");
        assertEquals("forced", ex.getMessage());
    }

    /**
     * Group: dumpCyclicStructureCausesStackOverflow
     * <p>
     * Two nodes linked circularly (A.next = B, B.next = A). Invoking
     * {@code dump()} on the first node should eventually overflow the stack.
     */
    @Test
    void dumpCyclicStructureCausesStackOverflow_throwsError() {
        // given – create two nodes and link them cyclically
        Node nodeA = new Node(null, "A");
        Node nodeB = new Node(null, "B");
        nodeA.setNext(nodeB);
        // creates a cycle
        nodeB.setNext(nodeA);
        // when / then
        assertThrows(StackOverflowError.class, nodeA::dump, "dump() on a cyclic node chain must result in StackOverflowError");
    }

    /**
     * Group: dumpWhenSystemOutIsNull
     * <p>
     * Setting {@code System.out} to {@code null} before calling {@code dump()}
     * causes the first {@code System.out.print} to throw a
     * {@link NullPointerException}.
     */
    @Test
    void dumpWhenSystemOutIsNull_throwsNullPointerException() {
        // given – replace System.out with null
        PrintStream saved = System.out;
        System.setOut(null);
        try {
            Node node = new Node(null, "payload");
            // when / then
            assertThrows(NullPointerException.class, node::dump, "Calling dump() with System.out == null must throw NullPointerException");
        } finally {
            // Ensure the original System.out is restored even if the test fails.
            System.setOut(saved);
        }
    }
}
