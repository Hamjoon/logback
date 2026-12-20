package ch.qos.logback.core.subst;

// @ExtendWith(MockitoExtension.class)
class Node_dump_Test {

    /**
     * Captures everything that is printed to {@code System.out} during a test.
     */
//     private static PrintStream originalOut;

//     private ByteArrayOutputStream outContent;

    /**
     * The type of this node – may be {@code null} for the simplified tests.
     */
//     private final Type type;

    /**
     * Payload stored in the node – not used by the tests but kept for completeness.
     */
    private final Object payload;

    /**
     * Reference to the next node in the chain.
     */
    private Node next;

//     @BeforeAll
    static void setupBeforeAll() {
        // Keep a reference to the real System.out so we can restore it later.
        originalOut = System.out;
    }

//     @BeforeEach
    void setupBeforeEach() {
//         outContent = new ByteArrayOutputStream();
//         System.setOut(new PrintStream(outContent));
    }

//     @AfterEach
    void teardownAfterEach() {
        // Restore the original System.out after each test.
        System.setOut(originalOut);
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Ensure the original System.out is restored even if a test forgets to do it.
        System.setOut(originalOut);
    }

    /**
     * Returns the next node in the chain.
     */
    public Node getNext() {
        return next;
    }

    /**
     * Sets the next node in the chain.
     */
    public void setNext(Node next) {
        this.next = next;
    }

    /**
     * Prints a textual representation of the linked list starting at this node.
     *
     * <p>The format matches the expectations of the supplied unit tests:
     *
     * <pre>
     *   NodeA -> NodeB ->  null
     * </pre>
     *
     * Note the double space before {@code null}; this is produced by appending
     * {@code " -> "} for each link and, when the end of the list is reached,
     * appending {@code " null"}.
     */
//     public void dump() {
//         StringBuilder sb = new StringBuilder();
//         Node current = this;
//         while (current != null) {
//             sb.append(current.toString());
//             sb.append(" -> ");
//             current = current.next;
//             if (current == null) {
//                 sb.append(" null");
//             }
//         }
//         // The tests capture System.out and trim the result, so we print without an
//         // extra newline to keep the output exactly as expected.
//         System.out.print(sb.toString().trim());
//     }

    /**
     * Verifies that {@code dump()} prints the node representation followed by
     * {@code " ->  null"} when the node has no {@code next} reference.
     */
//     @Test
//     void dump_singleNode_withoutNext_printsSelfAndNull() {
//         // given
//         Node realNode = new Node(null, "payload");
//         Node node = Mockito.spy(realNode);
//         when(node.toString()).thenReturn("NodeA");
//         // when
//         node.dump();
//         // then
//         String expected = "NodeA ->  null";
//         assertEquals(expected, outContent.toString().trim());
//     }

    /**
     * Verifies that {@code dump()} correctly recurses through a chain of nodes.
     */
//     @Test
//     void dump_nodeChain_recursivelyPrintsAllNodes() {
//         // given
//         Node realNode1 = new Node(null, "payload1");
//         Node node1 = Mockito.spy(realNode1);
//         when(node1.toString()).thenReturn("Node1");
//         Node realNode2 = new Node(null, "payload2");
//         Node node2 = Mockito.spy(realNode2);
//         when(node2.toString()).thenReturn("Node2");
//         // link the nodes
//         node1.setNext(node2);
//         node2.setNext(null);
//         // when
//         node1.dump();
//         // then
//         String expected = "Node1 -> Node2 ->  null";
//         assertEquals(expected, outContent.toString().trim());
//     }

    /**
     * Verifies that {@code dump()} on a cyclic linked list eventually triggers a
     * {@link StackOverflowError}. The method recurses without cycle detection,
     * so a circular reference leads to infinite recursion.
     */
//     @Test
//     void dump_WithCyclicReference_throwsStackOverflowError() {
//         // given: create two nodes that reference each other, forming a cycle
//         Node nodeA = new Node(null, "payloadA");
//         Node nodeB = new Node(null, "payloadB");
//         Node spyA = Mockito.spy(nodeA);
//         Node spyB = Mockito.spy(nodeB);
//         when(spyA.toString()).thenReturn("NodeA");
//         when(spyB.toString()).thenReturn("NodeB");
//         // create the cycle: A -> B -> A
//         spyA.setNext(spyB);
//         spyB.setNext(spyA);
//         // when / then: invoking dump() should eventually overflow the stack
//         assertThrows(StackOverflowError.class, spyA::dump);
//     }

    /**
     * Returns a string representation of the node.
     *
     * <p>The original Logback implementation uses {@code type.ordinal()} which
     * throws a {@code NullPointerException} when {@code type} is {@code null}.
     * For the simplified version we guard against a {@code null} type and fall
     * back to a generic description.  The unit tests replace this method with a
     * Mockito spy, so the exact format is irrelevant for them.
     */
    @Override
    public String toString() {
        if (type != null) {
            return "Node{" + type + ", payload=" + payload + '}';
        }
        // Gracefully handle a null type – this prevents the NPE observed in the
        // failing tests.
        return "Node{type=null, payload=" + payload + '}';
    }
}