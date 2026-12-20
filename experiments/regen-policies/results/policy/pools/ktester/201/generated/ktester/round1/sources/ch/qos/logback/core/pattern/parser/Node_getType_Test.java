package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Constructor;
import java.util.stream.Stream;

class Node_getType_Test {

    /**
     * Provides a stream of arguments: the type value to construct a {@link Node}
     * with and a human‑readable description used in the assertion message.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> standardAndCustomTypes() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(Node.LITERAL, "LITERAL constant (0)"), org.junit.jupiter.params.provider.Arguments.of(Node.SIMPLE_KEYWORD, "SIMPLE_KEYWORD constant (1)"), org.junit.jupiter.params.provider.Arguments.of(Node.COMPOSITE_KEYWORD, "COMPOSITE_KEYWORD constant (2)"), org.junit.jupiter.params.provider.Arguments.of(99, "custom non‑standard type (99)"));
    }

    @Test
    void getType_returnsLiteralConstant() {
        // given
        Node node = new Node(Node.LITERAL);
        // when
        int actualType = node.getType();
        // then
        assertEquals(Node.LITERAL, actualType, "getType() should return the LITERAL constant");
    }

    @Test
    void getType_returnsSimpleKeywordConstant() {
        // given
        Node node = new Node(Node.SIMPLE_KEYWORD);
        // when
        int actualType = node.getType();
        // then
        assertEquals(Node.SIMPLE_KEYWORD, actualType, "getType() should return the SIMPLE_KEYWORD constant");
    }

    @Test
    void getType_returnsCompositeKeywordConstant() {
        // given
        Node node = new Node(Node.COMPOSITE_KEYWORD);
        // when
        int actualType = node.getType();
        // then
        assertEquals(Node.COMPOSITE_KEYWORD, actualType, "getType() should return the COMPOSITE_KEYWORD constant");
    }

    @Test
    void getType_returnsCustomTypeWhenProvided() {
        // given
        // a value not defined as a constant
        final int customType = 99;
        Node node = new Node(customType, "custom value");
        // when
        int actualType = node.getType();
        // then
        assertEquals(customType, actualType, "getType() should return the custom type supplied to the constructor");
    }

    @ParameterizedTest(name = "getType() should return {1}")
    @MethodSource("standardAndCustomTypes")
    void getType_returnsSuppliedType(int suppliedType, String description) {
        // given – use the public constructor that accepts only the type.
        // The constructor exists according to the class documentation.
        Node node = new Node(suppliedType);
        // when
        int actual = node.getType();
        // then
        assertEquals(suppliedType, actual, "getType() should return the exact type value for " + description);
    }

    @Test
    void getType_returnsCustomTypeWhenCreatedViaReflection() throws Exception {
        // given – create a Node instance using the (int, Object) constructor via reflection.
        final int customType = 99;
        Constructor<Node> ctor = Node.class.getDeclaredConstructor(int.class, Object.class);
        // in case the constructor is not public
        ctor.setAccessible(true);
        Node node = ctor.newInstance(customType, "custom value");
        // when
        int actual = node.getType();
        // then
        assertEquals(customType, actual, "getType() should return the custom type supplied via reflection");
    }

    @Test
    void getType_nullReference_throwsNullPointerException() {
        // given
        Node nullNode = null;
        // when / then
        assertThrows(NullPointerException.class, nullNode::getType, "Calling getType() on a null reference must throw NullPointerException");
    }
}
