package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

class Node_getValue_Test {

    /* --------------------------------------------------------------------- *
     *  Helper class used in the custom‑object test case                     *
     * --------------------------------------------------------------------- */
    private static final class DummyObject {

        private final int id;

        DummyObject(int id) {
            this.id = id;
        }

        // Equality based on the id field – useful for assertEquals in the first group.
        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof DummyObject))
                return false;
            DummyObject that = (DummyObject) o;
            return this.id == that.id;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(id);
        }

        @Override
        public String toString() {
            return "DummyObject{id=" + id + '}';
        }
    }

    private static Stream<Arguments> provideReturnValueTests() {
        return Stream.of(// null value
        Arguments.of(null, null, "When the Node is constructed with a null value, getValue() should return null."), // Integer wrapper
        Arguments.of(Integer.valueOf(42), Integer.valueOf(42), "When the Node holds an Integer (42), getValue() must return the same Integer instance."), // String
        Arguments.of("test string", "test string", "When the Node holds a String, getValue() should return that exact String."), // Custom dummy object
        Arguments.of(new DummyObject(7), new DummyObject(7), "When the Node holds a custom object (DummyObject), getValue() must return the same object reference."));
    }

    private static Stream<Arguments> provideTypeVariationTests() {
        return Stream.of(Arguments.of(Node.LITERAL, Boolean.TRUE, Boolean.TRUE, "Node created with type LITERAL and a Boolean true value should return Boolean.TRUE from getValue()."), Arguments.of(Node.SIMPLE_KEYWORD, Double.valueOf(3.14), Double.valueOf(3.14), "Node created with type SIMPLE_KEYWORD and a Double value should return the same Double instance."), Arguments.of(Node.COMPOSITE_KEYWORD, Character.valueOf('c'), Character.valueOf('c'), "Node created with type COMPOSITE_KEYWORD and a Character value should return that Character."));
    }

    private static Stream<Arguments> provideReferenceEqualityTests() {
        return Stream.of(Arguments.of(Node.LITERAL, new int[] { 1, 2, 3 }, "When the Node holds an int array, getValue() must return the exact same array reference (identity)."), Arguments.of(Node.SIMPLE_KEYWORD, Arrays.asList("alpha", "beta"), "Node containing a List should return the identical List object, not a copy."), Arguments.of(Node.COMPOSITE_KEYWORD, Collections.singletonMap("key", 99), "Node holding a Map must return the exact same Map reference."));
    }

    private static Stream<Arguments> providePrimitiveWrapperTests() {
        return Stream.of(Arguments.of(Node.LITERAL, Byte.valueOf((byte) 5), "Node with a Byte wrapper should return the same Byte instance."), Arguments.of(Node.SIMPLE_KEYWORD, Short.valueOf((short) 10), "Node with a Short wrapper should return the identical Short object."), Arguments.of(Node.COMPOSITE_KEYWORD, Long.valueOf(123456789L), "Node with a Long wrapper should return the same Long instance."));
    }

    @Test
    void getValue_returnsProvidedObject() {
        // GIVEN
        String expected = "sampleKeyword";
        Node node = new Node(Node.SIMPLE_KEYWORD, expected);
        // WHEN
        Object actual = node.getValue();
        // THEN
        assertSame(expected, actual, "Node#getValue() should return the exact object supplied to the constructor");
    }

    @Test
    void getValue_returnsNullWhenNoValueSupplied() {
        // GIVEN
        // uses the (int type) constructor which delegates to (int, null)
        Node node = new Node(Node.LITERAL);
        // WHEN
        Object actual = node.getValue();
        // THEN
        assertNull(actual, "Node#getValue() should return null when the node was constructed without a value");
    }

    @Test
    void getValue_returnsObjectForDifferentTypes() {
        // GIVEN
        Integer intValue = 42;
        Node literalNode = new Node(Node.LITERAL, intValue);
        Node compositeNode = new Node(Node.COMPOSITE_KEYWORD, intValue);
        Node simpleNode = new Node(Node.SIMPLE_KEYWORD, intValue);
        // WHEN / THEN
        assertEquals(intValue, literalNode.getValue(), "Literal node should return the integer value");
        assertEquals(intValue, compositeNode.getValue(), "Composite node should return the integer value");
        assertEquals(intValue, simpleNode.getValue(), "Simple keyword node should return the integer value");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideReturnValueTests")
    void getValue_returnValueTests(Object value, Object expected, String description) {
        // GIVEN
        Node node = new Node(Node.LITERAL, value);
        // WHEN
        Object actual = node.getValue();
        // THEN
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideTypeVariationTests")
    void getValue_typeVariationTests(int type, Object value, Object expected, String description) {
        // GIVEN
        Node node = new Node(type, value);
        // WHEN
        Object actual = node.getValue();
        // THEN
        assertSame(expected, actual, description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideReferenceEqualityTests")
    void getValue_referenceEqualityTests(int type, Object value, String description) {
        // GIVEN
        Node node = new Node(type, value);
        // WHEN
        Object actual = node.getValue();
        // THEN
        assertSame(value, actual, description);
    }

    @Test
    void getValue_nestedNode_returnsInnerNode() {
        // GIVEN
        Node inner = new Node(Node.SIMPLE_KEYWORD, "inner");
        Node outer = new Node(Node.LITERAL, inner);
        // WHEN
        Object actual = outer.getValue();
        // THEN
        assertSame(inner, actual, "When the Node's value is another Node, getValue() should return that inner Node object unchanged.");
        assertEquals("inner", ((Node) actual).getValue(), "The inner Node should still contain its original value.");
    }

    @Test
    void getValue_nestedNodeWithNullValue_returnsInnerNode() {
        // GIVEN
        Node inner = new Node(Node.COMPOSITE_KEYWORD, null);
        Node outer = new Node(Node.SIMPLE_KEYWORD, inner);
        // WHEN
        Object actual = outer.getValue();
        // THEN
        assertSame(inner, actual, "A Node containing a Node whose value is null should still return the inner Node object, not null.");
        assertNull(((Node) actual).getValue(), "The inner Node's value should be null as constructed.");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("providePrimitiveWrapperTests")
    void getValue_primitiveWrapperEdgeCases(int type, Object value, String description) {
        // GIVEN
        Node node = new Node(type, value);
        // WHEN
        Object actual = node.getValue();
        // THEN
        assertSame(value, actual, description);
    }

    @Test
    void getValue_nullNode_throwsNullPointerException() {
        // GIVEN
        Node node = null;
        // WHEN
        Executable call = () -> node.getValue();
        // THEN
        assertThrows(NullPointerException.class, call, "Calling getValue() on a null Node reference should throw NullPointerException.");
    }
}
