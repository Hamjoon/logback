package ch.qos.logback.core.subst;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Node_append_Test {

    /**
     * Verify that appending {@code null} leaves the list unchanged and does not
     * throw an exception.
     */
    @Test
    void append_nullDoesNothing() {
        // a single node with no next
        Node head = new Node(null, null);
        assertNull(head.next, "pre‑condition: head.next should be null");
        assertDoesNotThrow(() -> head.append(null), "append(null) must not throw");
        assertNull(head.next, "head.next should still be null after appending null");
    }

    /**
     * Appending a node to an empty list should set {@code next} to that node.
     */
    @Test
    void append_toEmptyList_setsNext() {
        Node head = new Node(null, null);
        Node newNode = new Node(null, "payload");
        head.append(newNode);
        assertSame(newNode, head.next, "head.next should reference the appended node");
        assertNull(newNode.next, "newNode.next should remain null");
    }

    /**
     * When the list already contains nodes, the new node must be attached to the
     * tail of the existing chain.
     */
    @Test
    void append_toNonEmptyList_attachesAtTail() {
        Node first = new Node(null, "first");
        Node second = new Node(null, "second");
        Node third = new Node(null, "third");
        // Build initial chain: first -> second
        first.append(second);
        assertSame(second, first.next);
        assertNull(second.next);
        // Append third; it should become second.next
        first.append(third);
        assertSame(second, first.next, "first.next unchanged");
        assertSame(third, second.next, "second.next should be the newly appended node");
        assertNull(third.next);
    }

    /**
     * If the node being appended already has its own chain, the whole chain must
     * be linked after the current tail.
     */
    @Test
    void append_nodeWithExistingChain_linksWholeChain() {
        Node head = new Node(null, "head");
        Node chainHead = new Node(null, "chainHead");
        Node chainTail = new Node(null, "chainTail");
        // Build a chain: chainHead -> chainTail
        chainHead.append(chainTail);
        assertSame(chainTail, chainHead.next);
        assertNull(chainTail.next);
        // Append the chain to head
        head.append(chainHead);
        // Verify the whole chain is attached
        assertSame(chainHead, head.next, "head.next should be the head of the appended chain");
        assertSame(chainTail, chainHead.next, "chainHead.next should be the original chainTail");
        assertNull(chainTail.next, "chainTail.next should remain null");
    }

    /**
     * Append to a *middle* node of an existing chain.
     *
     * <p>Given {@code head -> middle -> tail -> null}, invoking
     * {@code middle.append(newNode)} must traverse to {@code tail} and set
     * {@code tail.next = newNode}. The original links before {@code middle}
     * remain untouched.</p>
     */
    @Test
    void append_toMiddleNode_attachesAtTailOfSublist() {
        Node head = new Node(null, "head");
        Node middle = new Node(null, "middle");
        Node tail = new Node(null, "tail");
        Node newNode = new Node(null, "new");
        // Build head -> middle -> tail
        head.append(middle);
        middle.append(tail);
        assertSame(middle, head.next);
        assertSame(tail, middle.next);
        assertNull(tail.next);
        // Append newNode to the *middle* node
        middle.append(newNode);
        // Expected: tail.next == newNode
        assertSame(newNode, tail.next, "tail.next should reference the newly appended node");
        assertNull(newNode.next, "newNode.next should remain null");
        // Ensure head still points to middle
        assertSame(middle, head.next, "head.next must remain unchanged");
    }

    /**
     * Append a node to itself – the method does not guard against self‑references,
     * so a self‑loop is created.
     */
    @Test
    void append_selfCreatesSelfLoop() {
        Node self = new Node(null, "self");
        // No pre‑condition on self.next (null by default)
        assertNull(self.next, "pre‑condition: self.next should be null");
        // Append the node to itself
        self.append(self);
        // The method should have set self.next to refer to itself
        assertSame(self, self.next, "self.next should reference the node itself, forming a loop");
    }

    /**
     * Append a node that already exists later in the same list.
     *
     * <p>List: {@code head -> node7 -> node8 -> null}. Calling
     * {@code head.append(node7)} should make {@code node8.next = node7},
     * creating a cycle {@code node7 -> node8 -> node7 ...}. The method must
     * complete without throwing.</p>
     */
    @Test
    void append_existingNodeCreatesCycle() {
        Node head = new Node(null, "head");
        Node node7 = new Node(null, "node7");
        Node node8 = new Node(null, "node8");
        // Build head -> node7 -> node8
        head.append(node7);
        node7.append(node8);
        assertSame(node7, head.next);
        assertSame(node8, node7.next);
        assertNull(node8.next);
        // Append node7 again via the head (node7 is already part of the list)
        head.append(node7);
        // Verify the cycle: node8.next should now be node7
        assertSame(node7, node8.next, "node8.next should point back to node7, forming a cycle");
        // Existing links must stay intact
        assertSame(node7, head.next);
        assertSame(node8, node7.next);
    }

    /**
     * Append a node that itself has a longer sub‑list (more than one subsequent node).
     *
     * <p>Chain to append: {@code node9 -> node10 -> node11 -> null}.
     * Existing list: {@code head -> a -> null}. After {@code head.append(node9)},
     * the resulting chain should be {@code head -> a -> node9 -> node10 -> node11 -> null}.</p>
     */
    @Test
    void append_nodeWithLongerSublist_linksEntireSublist() {
        Node head = new Node(null, "head");
        Node a = new Node(null, "a");
        Node node9 = new Node(null, "node9");
        Node node10 = new Node(null, "node10");
        Node node11 = new Node(null, "node11");
        // Build existing list: head -> a
        head.append(a);
        assertSame(a, head.next);
        assertNull(a.next);
        // Build sub‑list: node9 -> node10 -> node11
        node9.append(node10);
        node10.append(node11);
        assertSame(node10, node9.next);
        assertSame(node11, node10.next);
        assertNull(node11.next);
        // Append the sub‑list to head
        head.append(node9);
        // Verify the whole structure
        assertSame(a, head.next, "head.next should still be 'a'");
        assertSame(node9, a.next, "a.next should be the head of the appended sub‑list");
        assertSame(node10, node9.next, "node9.next should remain node10");
        assertSame(node11, node10.next, "node10.next should remain node11");
        assertNull(node11.next, "node11.next should remain null");
    }

    /**
     * Append a single node to a longer existing list (more than two existing nodes).
     *
     * <p>List: {@code head -> a -> b -> c -> null}. After appending {@code d},
     * the tail {@code c} must point to {@code d}.</p>
     */
    @Test
    void append_toLongerList_attachesAtDeepestTail() {
        Node head = new Node(null, "head");
        Node a = new Node(null, "a");
        Node b = new Node(null, "b");
        Node c = new Node(null, "c");
        Node d = new Node(null, "d");
        // Build head -> a -> b -> c
        head.append(a);
        a.append(b);
        b.append(c);
        assertNull(c.next);
        // Append d via head (the method will traverse to c)
        head.append(d);
        // Verify c now points to d
        assertSame(d, c.next, "c.next should reference the newly appended node d");
        assertNull(d.next, "d.next should remain null");
        // Ensure earlier links are unchanged
        assertSame(a, head.next);
        assertSame(b, a.next);
        assertSame(c, b.next);
    }
}
