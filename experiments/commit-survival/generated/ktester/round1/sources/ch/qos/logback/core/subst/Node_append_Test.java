package ch.qos.logback.core.subst;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Node_append_Test {

    private static Stream<Arguments> nullAppendProvider() {
        // A.next == null
        Node a = new Node(null, "A");
        Node b = new Node(null, "B");
        // A -> B
        a.next = b;
        return Stream.of(Arguments.of("Append null to a solitary node", a), // reuse same a with next set
        Arguments.of("Append null to a node that already has a next", a));
    }

    /**
     * Simple factory method to create a node with a readable payload.
     * The {@code type} argument is not relevant for these tests, so we pass {@code null}.
     */
    private static Node node(String payload) {
        return new Node(null, payload);
    }

    /**
     * Verify that calling {@code append(null)} does not modify the node chain.
     */
    @Test
    void append_nullNode_isNoOp() {
        // given
        Node head = new Node(null, "head-payload");
        // when
        head.append(null);
        // then
        assertNull(head.next, "Appending a null node should leave 'next' as null");
    }

    /**
     * Verify that appending a node to a node whose {@code next} field is null
     * correctly sets the {@code next} reference.
     */
    @Test
    void append_toNodeWithNoNext_setsNext() {
        // given
        Node head = new Node(null, "head");
        Node newNode = new Node(null, "new");
        // when
        head.append(newNode);
        // then
        assertSame(newNode, head.next, "The new node should become the next node of the head");
        assertNull(newNode.next, "The newly appended node should have a null 'next' reference");
    }

    /**
     * Verify that when the head already has a chain, {@code append} traverses to the
     * end of the chain and links the new node there.
     */
    @Test
    void append_toNodeWithExistingChain_appendsAtEnd() {
        // given
        Node head = new Node(null, "head");
        Node second = new Node(null, "second");
        Node third = new Node(null, "third");
        // Build initial chain: head -> second
        head.append(second);
        assertSame(second, head.next, "Pre‑condition: second should be linked as head's next");
        // when
        head.append(third);
        // then
        assertSame(second, head.next, "Head's immediate next should remain the original second node");
        assertSame(third, second.next, "Third node should be linked as the next of the second node");
        assertNull(third.next, "The newly appended third node should have a null 'next' reference");
    }

    /**
     * Parameterized test for the "Append Null Node" group.
     * Covers both a solitary node and a node that already has a next reference.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nullAppendProvider")
    void append_nullNode_variants(String description, Node thisNode) {
        // keep a reference to the original next (may be null)
        Node originalNext = thisNode.next;
        // when
        thisNode.append(null);
        // then – the chain must stay untouched
        assertSame(originalNext, thisNode.next, "Appending null must not change the 'next' reference of the node");
    }

    /**
     * Append a whole chain (B -> C) to a solitary node A.
     * After the operation the whole chain must be attached after A.
     */
    @Test
    void append_multiNodeChain_attachedAtTail() {
        // given A (no next)
        Node a = new Node(null, "A");
        // given chain B -> C
        Node c = new Node(null, "C");
        Node b = new Node(null, "B");
        // manually build the chain because we want to pass the head of the chain
        b.next = c;
        // when
        a.append(b);
        // then
        assertSame(b, a.next, "A.next should point to the head of the appended chain (B)");
        assertSame(c, b.next, "B.next should still point to C");
        assertNull(c.next, "C should remain the tail of the whole list");
    }

    /**
     * Appending a node that already exists somewhere in the list creates a cycle.
     * The method does not guard against cycles – we only verify that the link is made.
     */
    @Test
    void append_existingNode_createsCycle() {
        // given A -> B
        Node a = new Node(null, "A");
        Node b = new Node(null, "B");
        // A.next = B
        a.append(b);
        // when we append the same B instance to A (i.e., to the tail, which is B itself)
        a.append(b);
        // then B.next should point to B, forming a self‑cycle at the tail
        assertSame(b, a.next, "A.next must still be B");
        assertSame(b, b.next, "Appending B again should make B.next point to itself");
    }

    /**
     * Appending the node to itself should create a self‑referencing cycle.
     */
    @Test
    void append_selfNode_createsSelfCycle() {
        // given a single node A
        Node a = new Node(null, "A");
        // when we append the same instance
        a.append(a);
        // then A.next should be A, and the chain is a self‑cycle
        assertSame(a, a.next, "Appending a node to itself must create a self‑cycle");
        // further navigation should keep returning the same instance
        assertSame(a, a.next.next, "The second hop should still be the same instance");
    }

    /**
     * Append a node to a middle node (B) where the list is A -> B -> C.
     * The new node D must be attached after the current tail (C).
     */
    @Test
    void append_onMiddleNode_traversesToTail() {
        // given A -> B -> C
        Node c = new Node(null, "C");
        Node b = new Node(null, "B");
        b.next = c;
        Node a = new Node(null, "A");
        // A -> B
        a.append(b);
        // new node D
        Node d = new Node(null, "D");
        // when we call append on B (the middle node)
        b.append(d);
        // then the overall chain should be A -> B -> C -> D
        assertSame(b, a.next, "A.next should still be B");
        assertSame(c, b.next, "B.next should still be C");
        assertSame(d, c.next, "C.next should be the newly appended D");
        assertNull(d.next, "D should be the new tail");
    }

    /**
     * Append a chain (C -> D) to a list that already ends with B.
     * Expected final order: A -> B -> C -> D.
     */
    @Test
    void append_chainWhenTailExists_attachesWholeChain() {
        // given A -> B
        Node a = new Node(null, "A");
        Node b = new Node(null, "B");
        a.append(b);
        // given chain C -> D
        Node d = new Node(null, "D");
        Node c = new Node(null, "C");
        c.next = d;
        // when we append C (head of the chain) to A
        a.append(c);
        // then the list should be A -> B -> C -> D
        assertSame(b, a.next, "A.next must still be B");
        assertSame(c, b.next, "B.next should be C (head of the appended chain)");
        assertSame(d, c.next, "C.next should be D");
        assertNull(d.next, "D must be the final tail");
    }
}