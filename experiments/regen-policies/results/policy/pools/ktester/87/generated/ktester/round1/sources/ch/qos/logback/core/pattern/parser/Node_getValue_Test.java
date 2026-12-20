package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

class Node_getValue_Test {

    // Simple POJO used only for this test suite
    static class Person {

        final String name;

        final int age;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Person))
                return false;
            Person p = (Person) o;
            return age == p.age && Objects.equals(name, p.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, age);
        }

        @Override
        public String toString() {
            return "Person{name='" + name + "', age=" + age + '}';
        }
    }

    private static Stream<Arguments> basicReturnBehaviorProvider() {
        Map<String, String> map = new HashMap<>();
        map.put("key", "value");
        Date date = new Date(0L);
        return Stream.of(Arguments.of(Node.LITERAL, "literalString"), Arguments.of(Node.SIMPLE_KEYWORD, Integer.valueOf(12345)), Arguments.of(Node.COMPOSITE_KEYWORD, map), Arguments.of(Node.LITERAL, null), Arguments.of(Node.SIMPLE_KEYWORD, date));
    }

    private static Stream<Arguments> primitiveWrapperProvider() {
        return Stream.of(Arguments.of(Boolean.TRUE), Arguments.of(Double.valueOf(3.14)), Arguments.of(Character.valueOf('c')));
    }

    private static Stream<Arguments> arrayProvider() {
        return Stream.of(Arguments.of(new int[] { 1, 2, 3 }), Arguments.of(new String[] { "a", "b" }));
    }

    private static Stream<Arguments> typeIndependenceProvider() {
        return Stream.of(Arguments.of(Node.LITERAL, Integer.valueOf(999)), Arguments.of(Node.COMPOSITE_KEYWORD, "keywordString"));
    }

    @Test
    void getValue_returnsValueProvidedInTwoArgConstructor() {
        // GIVEN
        String expected = "literal text";
        Node node = new Node(Node.LITERAL, expected);
        // WHEN
        Object actual = node.getValue();
        // THEN
        assertSame(expected, actual, "getValue() should return the exact object supplied to the constructor");
    }

    @Test
    void getValue_returnsValueProvidedInOneArgConstructorAsNull() {
        // GIVEN
        // value defaults to null
        Node node = new Node(Node.SIMPLE_KEYWORD);
        // WHEN
        Object actual = node.getValue();
        // THEN
        assertNull(actual, "When the one‑argument constructor is used, value should be null");
    }

    @Test
    void getValue_returnsIntegerWhenValueIsInteger() {
        // GIVEN
        Integer expected = 42;
        Node node = new Node(Node.SIMPLE_KEYWORD, expected);
        // WHEN
        Object actual = node.getValue();
        // THEN
        assertTrue(actual instanceof Integer, "Returned object should be an Integer");
        assertEquals(expected, actual);
    }

    @Test
    void getValue_canBeCalledMultipleTimesConsistently() {
        // GIVEN
        String expected = "repeatable";
        Node node = new Node(Node.COMPOSITE_KEYWORD, expected);
        // WHEN / THEN
        for (int i = 0; i < 3; i++) {
            assertSame(expected, node.getValue(), "Subsequent calls to getValue() must return the same instance");
        }
    }

    // ---------- Group: basic return behavior ----------
    @ParameterizedTest(name = "{index} => type={0}, value={1}")
    @MethodSource("basicReturnBehaviorProvider")
    void getValue_basicReturnBehavior(int type, Object value) {
        // GIVEN
        Node node = new Node(type, value);
        // WHEN
        Object actual = node.getValue();
        // THEN
        if (value == null) {
            assertNull(actual, "Expected null value to be returned");
        } else {
            assertSame(value, actual, "Returned reference must be identical to the supplied value");
        }
    }

    // ---------- Group: primitive wrapper types ----------
    @ParameterizedTest(name = "{index} => wrapper={0}")
    @MethodSource("primitiveWrapperProvider")
    void getValue_primitiveWrapperTypes(Object wrapper) {
        // GIVEN
        Node node = new Node(Node.LITERAL, wrapper);
        // WHEN
        Object actual = node.getValue();
        // THEN
        assertSame(wrapper, actual, "Wrapper instance should be returned unchanged");
    }

    // ---------- Group: array handling ----------
    @ParameterizedTest(name = "{index} => array={0}")
    @MethodSource("arrayProvider")
    void getValue_arrayHandling(Object array) {
        // GIVEN
        Node node = new Node(Node.COMPOSITE_KEYWORD, array);
        // WHEN
        Object actual = node.getValue();
        // THEN
        assertSame(array, actual, "Array reference must be returned unchanged");
        // Additional sanity check: mutating the returned array affects the stored value.
        if (array instanceof int[]) {
            int[] intArr = (int[]) actual;
            intArr[0] = 99;
            assertEquals(99, ((int[]) node.getValue())[0], "Mutation should be visible through the node");
        } else if (array instanceof String[]) {
            String[] strArr = (String[]) actual;
            strArr[0] = "z";
            assertEquals("z", ((String[]) node.getValue())[0], "Mutation should be visible through the node");
        }
    }

    // ---------- Group: custom POJO ----------
    @Test
    void getValue_customPojo() {
        // GIVEN
        Person person = new Person("John", 30);
        Node node = new Node(Node.SIMPLE_KEYWORD, person);
        // WHEN
        Object actual = node.getValue();
        // THEN
        assertSame(person, actual, "Custom POJO instance should be returned unchanged");
        assertEquals(person, actual, "Equals contract should hold for the returned object");
    }

    // ---------- Group: mutable non‑Date object ----------
    @Test
    void getValue_mutableStringBuilder() {
        // GIVEN
        StringBuilder sb = new StringBuilder("mutable");
        Node node = new Node(Node.LITERAL, sb);
        // WHEN
        StringBuilder returned = (StringBuilder) node.getValue();
        // THEN
        assertSame(sb, returned, "Returned StringBuilder must be the same instance");
        // Mutate and verify the node sees the change
        returned.append("-changed");
        assertEquals("mutable-changed", node.getValue().toString(), "Mutation of the returned mutable object should affect the node's stored value");
    }

    // ---------- Group: type field independence ----------
    @ParameterizedTest(name = "{index} => type={0}, value={1}")
    @MethodSource("typeIndependenceProvider")
    void getValue_typeFieldIndependence(int type, Object value) {
        // GIVEN
        Node node = new Node(type, value);
        // WHEN
        Object actual = node.getValue();
        // THEN
        assertSame(value, actual, "Returned value must be independent of the node's type field");
    }

    // ---------- Group: null instance exception ----------
    @Test
    void getValue_nullInstanceThrowsNPE() {
        // GIVEN
        Node node = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> {
            // Directly invoke the method on a null reference
            node.getValue();
        }, "Calling getValue() on a null reference should throw NullPointerException");
    }
}
