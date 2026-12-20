package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Node_setNext_Test {

    private Node literalNode;

    private Node keywordNode;

    private Node valueNode;

    @BeforeEach
    void setupBeforeEach() {
        // Create fresh Node instances for each test to avoid cross‑test interference.
        // The Node class provides constructors matching the signatures used here.
        literalNode = new Node(Node.LITERAL);
        keywordNode = new Node(Node.SIMPLE_KEYWORD, "keyword");
        valueNode = new Node(Node.COMPOSITE_KEYWORD, "composite");
    }

    @Test
    @DisplayName("setNext should link two distinct nodes")
    void setNext_linksTwoDistinctNodes() {
        // given
        // literalNode is the current node, keywordNode will be the next node.
        // when
        literalNode.setNext(keywordNode);
        // then
        assertSame(keywordNode, literalNode.getNext(), "The next node should be the one that was set via setNext");
    }

    @Test
    @DisplayName("setNext should allow null to detach the next node")
    void setNext_allowsNullDetachment() {
        // given
        // establish a link first
        literalNode.setNext(keywordNode);
        // when
        literalNode.setNext(null);
        // then
        assertNull(literalNode.getNext(), "After setting null, getNext() should return null");
    }

    @Test
    @DisplayName("setNext should support self‑reference without throwing")
    void setNext_allowsSelfReference() {
        // given
        // literalNode will point to itself
        // when
        literalNode.setNext(literalNode);
        // then
        assertSame(literalNode, literalNode.getNext(), "A node should be able to reference itself via setNext");
    }

    @Test
    @DisplayName("setNext should correctly replace an existing next node")
    void setNext_replacesExistingNextNode() {
        // given
        // first link
        literalNode.setNext(keywordNode);
        // when
        // replace with a different node
        literalNode.setNext(valueNode);
        // then
        assertSame(valueNode, literalNode.getNext(), "The previously set next node should be replaced by the new one");
    }
}
