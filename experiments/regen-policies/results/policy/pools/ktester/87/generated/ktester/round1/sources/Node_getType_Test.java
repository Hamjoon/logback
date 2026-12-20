package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Node_getType_Test {

    @Test
    @DisplayName("getType() should return LITERAL when node is created with LITERAL type")
    void getTypeReturnsLiteral() {
        // given
        Node node = new Node(Node.LITERAL);
        // when
        int actualType = node.getType();
        // then
        assertEquals(Node.LITERAL, actualType, "Node#getType() should return the type that was supplied to the constructor");
    }

    @Test
    @DisplayName("getType() should return SIMPLE_KEYWORD when node is created with SIMPLE_KEYWORD type")
    void getTypeReturnsSimpleKeyword() {
        // given
        Node node = new Node(Node.SIMPLE_KEYWORD);
        // when
        int actual = node.getType();
        // then
        assertEquals(Node.SIMPLE_KEYWORD, actual, "Node#getType() must return the SIMPLE_KEYWORD constant (1)");
    }

    @Test
    @DisplayName("getType() should return COMPOSITE_KEYWORD when node is created with COMPOSITE_KEYWORD type")
    void getTypeReturnsCompositeKeyword() {
        // given
        Node node = new Node(Node.COMPOSITE_KEYWORD);
        // when
        int actual = node.getType();
        // then
        assertEquals(Node.COMPOSITE_KEYWORD, actual, "Node#getType() must return the COMPOSITE_KEYWORD constant (2)");
    }

    @Test
    @DisplayName("getType() should correctly return a custom type value")
    void getTypeReturnsCustomValue() {
        // given
        // an arbitrary value not defined as a constant
        final int customType = 99;
        Node node = new Node(customType, "custom value");
        // when
        int actual = node.getType();
        // then
        assertEquals(customType, actual, "Node#getType() should return the arbitrary type value supplied to the constructor");
    }

    @Test
    @DisplayName("Node#getType - immutability of type field after setNext")
    void typeRemainsUnchangedAfterLinking() {
        // given: first node with LITERAL, second node with COMPOSITE_KEYWORD
        Node first = new Node(Node.LITERAL);
        Node second = new Node(Node.COMPOSITE_KEYWORD);
        // link the nodes
        first.setNext(second);
        // when
        int typeAfterLink = first.getType();
        // then
        assertEquals(Node.LITERAL, typeAfterLink, "Linking another node must not alter the original node's type");
    }

    @Test
    @DisplayName("Node#getType - custom negative type")
    void getTypeReturnsCustomNegativeValue() {
        // given
        final int customNegative = -1;
        Node node = new Node(customNegative, null);
        // when
        int actual = node.getType();
        // then
        assertEquals(customNegative, actual, "Node#getType() should return the exact negative value supplied to the constructor");
    }

    @Test
    @DisplayName("Node#getType - custom large positive type")
    void getTypeReturnsIntegerMaxValue() {
        // given
        final int maxInt = Integer.MAX_VALUE;
        Node node = new Node(maxInt, "someString");
        // when
        int actual = node.getType();
        // then
        assertEquals(maxInt, actual, "Node#getType() must return Integer.MAX_VALUE when that value is used as the type");
    }

    @Test
    @DisplayName("Node#getType - custom unknown type (3)")
    void getTypeReturnsUnknownCustomValue() {
        // given
        final int unknown = 3;
        Node node = new Node(unknown, null);
        // when
        int actual = node.getType();
        // then
        assertEquals(unknown, actual, "Node#getType() should return the custom value (3) even though it is not a defined constant");
    }

    @Test
    @DisplayName("Node#getType - independence from value field")
    void getTypeIgnoresValueField() {
        // given: type = SIMPLE_KEYWORD, value = a non‑null String
        Node node = new Node(Node.SIMPLE_KEYWORD, "differentObject");
        // when
        int actual = node.getType();
        // then
        assertEquals(Node.SIMPLE_KEYWORD, actual, "The value stored in the node must not influence the result of getType()");
    }

    @Test
    @DisplayName("Node#getType - independence from next node's type")
    void getTypeUnaffectedByNextNode() {
        // given: first node (type LITERAL) linked to second node (type COMPOSITE_KEYWORD)
        Node first = new Node(Node.LITERAL, null);
        Node second = new Node(Node.COMPOSITE_KEYWORD, null);
        first.setNext(second);
        // when
        int actual = first.getType();
        // then
        assertEquals(Node.LITERAL, actual, "Node#getType() must return the type of the current node, not that of its successor");
    }
}