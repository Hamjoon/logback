package ch.qos.logback.core.subst;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

class Node_append_Test {

    /**
     * Traverses the linked list starting from {@code start} and collects the {@code payload}
     * of each node into a {@link List}. Traversal stops when a {@code null} next reference is
     * encountered or when a cycle is detected (to avoid infinite loops in cycle tests).
     */
    private static List<String> collectPayloads(Node start) {
        List<String> result = new ArrayList<>();
        Node current = start;
        // Simple cycle‑detection using a visited set size limit (max 100 nodes)
        int safetyCounter = 0;
        while (current != null && safetyCounter < 100) {
            result.add(String.valueOf(current.payload));
            current = current.next;
            safetyCounter++;
        }
        return result;
    }

    /**
     * Verify that calling {@code append(null)} does not modify the {@code next} reference.
     */
    @Test
    void append_NullNode_NoChange() {
        // given
        Node head = new Node(Node.Type.LITERAL, "head-payload");
        // when
        head.append(null);
        // then
        assertNull(head.next, "Appending null should leave 'next' as null");
    }

    /**
     * Verify that appending a node to a node whose {@code next} is {@code null}
     * sets the {@code next} reference to the new node.
     */
    @Test
    void append_ToEmptyNext_SetsNext() {
        // given
        Node head = new Node(Node.Type.LITERAL, "head");
        Node newNode = new Node(Node.Type.LITERAL, "new");
        // when
        head.append(newNode);
        // then
        assertSame(newNode, head.next, "The new node should become the 'next' of the head");
        assertNull(newNode.next, "The appended node should have its 'next' as null");
    }

    /**
     * Verify that appending a node to a chain adds the node at the end of the chain.
     */
    @Test
    void append_ToExistingChain_AppendsAtEnd() {
        // given
        Node head = new Node(Node.Type.LITERAL, "head");
        Node middle = new Node(Node.Type.LITERAL, "middle");
        Node tail = new Node(Node.Type.LITERAL, "tail");
        Node newNode = new Node(Node.Type.LITERAL, "new-end");
        // Build initial chain: head -> middle -> tail
        head.append(middle);
        // after this, tail is the last node
        head.append(tail);
        // when
        head.append(newNode);
        // then
        // Traverse the chain to verify order
        assertSame(middle, head.next, "Head's next should be middle");
        assertSame(tail, middle.next, "Middle's next should be tail");
        assertSame(newNode, tail.next, "Tail's next should be the newly appended node");
        assertNull(newNode.next, "Newly appended node should be the last element");
    }

    /**
     * Verify that appending a node to a single‑node chain works correctly.
     */
    @Test
    void append_ToSingleNodeChain_AppendsCorrectly() {
        // given
        Node head = new Node(Node.Type.LITERAL, "head");
        Node second = new Node(Node.Type.LITERAL, "second");
        // when
        head.append(second);
        // then
        assertSame(second, head.next, "Second node should be linked as head's next");
        assertNull(second.next, "Second node should have no further links");
    }

    /**
     * Append the same node that is already the head of the list.
     * Expected result: a cycle is created where the original tail points back to the head.
     */
    @Test
    void append_ExistingHeadCreatesCycle() {
        // given: A -> B -> C
        Node a = new Node(Node.Type.LITERAL, "A");
        Node b = new Node(Node.Type.LITERAL, "B");
        Node c = new Node(Node.Type.LITERAL, "C");
        a.append(b);
        // list is A->B->C
        a.append(c);
        // when: append the head (A) to the list
        a.append(a);
        // then: tail (C) should now point to head (A)
        assertSame(a, c.next, "Tail's next should point to the original head, forming a cycle");
        // Verify that the cycle indeed exists (A.next == B, B.next == C, C.next == A)
        assertSame(b, a.next);
        assertSame(c, b.next);
        assertSame(a, c.next);
    }

    /**
     * Append a node to itself (self‑cycle).
     * Expected result: {@code node.next == node}.
     */
    @Test
    void append_SelfAppendCreatesSelfCycle() {
        // given
        Node self = new Node(Node.Type.LITERAL, "self");
        // when
        self.append(self);
        // then
        assertSame(self, self.next, "Appending a node to itself should create a self‑referencing cycle");
    }

    /**
     * Append a node that already exists as the second element of the list.
     * Expected result: a cycle is introduced where the original tail points to that middle node.
     */
    @Test
    void append_ExistingMiddleNodeCreatesCycle() {
        // given: A -> B -> C
        Node a = new Node(Node.Type.LITERAL, "A");
        Node b = new Node(Node.Type.LITERAL, "B");
        Node c = new Node(Node.Type.LITERAL, "C");
        a.append(b);
        // list A->B->C
        a.append(c);
        // when: append B (the middle node) to the list via the head
        a.append(b);
        // then: tail (C) should now point to B, creating C->B
        assertSame(b, c.next, "Tail's next should point to the existing middle node, forming a cycle");
        // Verify chain up to the cycle
        assertSame(b, a.next);
        assertSame(c, b.next);
        assertSame(b, c.next);
    }

    /**
     * Append a sub‑list consisting of two nodes (root → child).
     * Expected result: the whole sub‑list is attached unchanged at the end of the original list.
     */
    @Test
    void append_SublistWithOneChildIsAttached() {
        // given: main list A -> B
        Node a = new Node(Node.Type.LITERAL, "A");
        Node b = new Node(Node.Type.LITERAL, "B");
        a.append(b);
        // sub‑list: X -> Y
        Node x = new Node(Node.Type.LITERAL, "X");
        Node y = new Node(Node.Type.LITERAL, "Y");
        // X.next = Y
        x.append(y);
        // when: append sub‑list root (X) to the main list
        a.append(x);
        // then: B.next should be X, and X.next should still be Y
        assertSame(x, b.next, "Tail of original list should point to sub‑list root");
        assertSame(y, x.next, "Sub‑list internal link must stay unchanged");
        assertNull(y.next, "Sub‑list leaf must have next == null");
    }

    /**
     * Append a longer sub‑list (D → E → F) to an existing list.
     * Expected result: the whole chain is linked unchanged.
     */
    @Test
    void append_MultiNodeSublistIsAttached() {
        // given: original list A -> B -> C
        Node a = new Node(Node.Type.LITERAL, "A");
        Node b = new Node(Node.Type.LITERAL, "B");
        Node c = new Node(Node.Type.LITERAL, "C");
        a.append(b);
        a.append(c);
        // sub‑list: D -> E -> F
        Node d = new Node(Node.Type.LITERAL, "D");
        Node e = new Node(Node.Type.LITERAL, "E");
        Node f = new Node(Node.Type.LITERAL, "F");
        d.append(e);
        // chain D->E->F
        d.append(f);
        // when: attach D (the head of the sub‑list) to the original list
        a.append(d);
        // then: verify the full order A,B,C,D,E,F
        List<String> payloads = collectPayloads(a);
        assertEquals(List.of("A", "B", "C", "D", "E", "F"), payloads, "The combined list should preserve the order of both original and appended sub‑list");
        // ensure internal links of the sub‑list were not altered
        assertSame(e, d.next);
        assertSame(f, e.next);
        assertNull(f.next);
    }

    /**
     * Append a leaf node that has non‑default fields (type LITERAL, payload set).
     * Expected result: the node is linked as the new tail and its fields stay unchanged.
     */
    @Test
    void append_LeafNodeWithNonDefaultFields() {
        // given: list X -> Y
        Node x = new Node(Node.Type.LITERAL, "X");
        Node y = new Node(Node.Type.LITERAL, "Y");
        x.append(y);
        // leaf node with explicit payload and type
        Node leaf = new Node(Node.Type.LITERAL, "leaf-payload");
        // when
        x.append(leaf);
        // then
        assertSame(leaf, y.next, "Leaf should be attached after the previous tail");
        assertEquals(Node.Type.LITERAL, leaf.type, "Leaf type must remain unchanged");
        assertEquals("leaf-payload", leaf.payload, "Leaf payload must remain unchanged");
        assertNull(leaf.next, "Leaf's next must stay null");
    }
}
