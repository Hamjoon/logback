package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Node_getValue_Test {

    // Nodes used in the tests
    private Node literalNode;

    private Node simpleKeywordNode;

    private Node compositeKeywordNode;

    private Node nullValueNode;

    /**
     * Simple mutable data holder used in a test.
     */
    private static final class CustomData {

        private final String id;

        CustomData(String id) {
            this.id = id;
        }

        @Override
        public String toString() {
            return "CustomData{id='" + id + "'}";
        }
    }

    /**
     * Immutable data holder used in a test.
     */
    private static final class ImmutableData {

        private final String id;

        ImmutableData(String id) {
            this.id = id;
        }

        @Override
        public String toString() {
            return "ImmutableData{id='" + id + "'}";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Node with a literal string value
        literalNode = new Node(Node.LITERAL, "literal-value");
        // Node representing a simple keyword with a string value
        simpleKeywordNode = new Node(Node.SIMPLE_KEYWORD, "simple-keyword");
        // Node representing a composite keyword with a string value
        compositeKeywordNode = new Node(Node.COMPOSITE_KEYWORD, "composite-keyword");
        // Node created with the constructor that does not set a value (value will be null)
        nullValueNode = new Node(Node.LITERAL);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC (not strictly necessary)
        literalNode = null;
        simpleKeywordNode = null;
        compositeKeywordNode = null;
        nullValueNode = null;
    }

    @Test
    void getValue_returnsLiteralValue() {
        assertEquals("literal-value", literalNode.getValue(), "getValue should return the value supplied to the constructor for a LITERAL node");
    }

    @Test
    void getValue_returnsSimpleKeywordValue() {
        assertEquals("simple-keyword", simpleKeywordNode.getValue(), "getValue should return the value supplied to the constructor for a SIMPLE_KEYWORD node");
    }

    @Test
    void getValue_returnsCompositeKeywordValue() {
        assertEquals("composite-keyword", compositeKeywordNode.getValue(), "getValue should return the value supplied to the constructor for a COMPOSITE_KEYWORD node");
    }

    @Test
    void getValue_returnsNullWhenNoValueProvided() {
        assertNull(nullValueNode.getValue(), "getValue should return null when the node is constructed without an explicit value");
    }

    @Test
    void getValue_isConsistentAcrossMultipleCalls() {
        Object firstCall = simpleKeywordNode.getValue();
        Object secondCall = simpleKeywordNode.getValue();
        assertSame(firstCall, secondCall, "Repeated calls to getValue should return the same object instance");
    }

    @Test
    void getValue_returnsNullValueNode() {
        Node node = new Node(Node.LITERAL, null);
        assertNull(node.getValue(), "Node constructed with explicit null should return null");
    }

    @Test
    void getValue_returnsIntegerObject() {
        Integer intValue = 42;
        Node node = new Node(Node.SIMPLE_KEYWORD, intValue);
        assertSame(intValue, node.getValue(), "Node should return the same Integer instance that was supplied");
    }

    @Test
    void getValue_returnsStringObject() {
        String str = "testString";
        Node node = new Node(Node.COMPOSITE_KEYWORD, str);
        assertSame(str, node.getValue(), "Node should return the exact String instance that was supplied");
    }

    @Test
    void getValue_returnsCustomObjectReference() {
        CustomData custom = new CustomData("id-123");
        Node node = new Node(Node.LITERAL, custom);
        assertSame(custom, node.getValue(), "Node should return the same custom object reference");
    }

    @Test
    void getValue_reflectsLaterModificationOfMutableObject() {
        StringBuilder mutable = new StringBuilder("original");
        Node node = new Node(Node.LITERAL, mutable);
        // mutate after construction
        mutable.append(" modified");
        assertEquals("original modified", node.getValue().toString(), "Node#getValue should reflect mutations because it stores the reference");
    }

    @Test
    void getValue_returnsBooleanTrue() {
        Boolean bool = Boolean.TRUE;
        Node node = new Node(Node.SIMPLE_KEYWORD, bool);
        assertSame(bool, node.getValue(), "Node should return the same Boolean.TRUE instance");
    }

    @Test
    void getValue_returnsDoubleNaN() {
        Double nan = Double.NaN;
        Node node = new Node(Node.COMPOSITE_KEYWORD, nan);
        assertTrue(((Double) node.getValue()).isNaN(), "Node should return Double.NaN unchanged");
    }

    @Test
    void getValue_returnsPrimitiveIntArray() {
        int[] array = new int[] { 1, 2, 3 };
        Node node = new Node(Node.LITERAL, array);
        assertSame(array, node.getValue(), "Node should return the same int[] reference");
        assertArrayEquals(new int[] { 1, 2, 3 }, (int[]) node.getValue(), "Returned array contents must match the original");
    }

    @Test
    void getValue_returnsObjectArray() {
        String[] array = new String[] { "a", "b" };
        Node node = new Node(Node.SIMPLE_KEYWORD, array);
        assertSame(array, node.getValue(), "Node should return the same String[] reference");
        assertArrayEquals(new String[] { "a", "b" }, (String[]) node.getValue(), "Returned array contents must match the original");
    }

    @Test
    void getValue_returnsArrayListReference() {
        List<String> list = new ArrayList<>(Arrays.asList("x", "y"));
        Node node = new Node(Node.COMPOSITE_KEYWORD, list);
        assertSame(list, node.getValue(), "Node should return the same List instance");
    }

    @Test
    void getValue_returnsHashMapReference() {
        Map<String, Integer> map = new HashMap<>();
        map.put("k1", 1);
        map.put("k2", 2);
        Node node = new Node(Node.LITERAL, map);
        assertSame(map, node.getValue(), "Node should return the same Map instance");
    }

//     @Test
//     void getValue_returnsEnumConstant() {
//         Node node = new Node(Node.SIMPLE_KEYWORD, SampleEnum.ONE);
//         assertSame(SampleEnum.ONE, node.getValue(), "Node should return the exact enum constant stored");
//     }

    @Test
    void getValue_returnsLargeString() {
        StringBuilder sb = new StringBuilder(256);
        for (int i = 0; i < 256; i++) {
            sb.append('a');
        }
        String largeString = sb.toString();
        Node node = new Node(Node.COMPOSITE_KEYWORD, largeString);
        assertSame(largeString, node.getValue(), "Node should return the same large String instance");
        assertEquals(256, ((String) node.getValue()).length(), "Returned string length must be 256");
    }

    @Test
    void getValue_typeDoesNotAffectReturnedValue() {
        String common = "literalValue";
        Node literal = new Node(Node.LITERAL, common);
        Node simple = new Node(Node.SIMPLE_KEYWORD, common);
        assertEquals(common, literal.getValue(), "LITERAL node should return its stored value");
        assertEquals(common, simple.getValue(), "SIMPLE_KEYWORD node should return its stored value");
        assertSame(literal.getValue(), simple.getValue(), "Both nodes must return the same String reference");
    }

    @Test
    void getValue_returnsCustomImmutableObjectReference() {
        ImmutableData immutable = new ImmutableData("immutable-id");
        Node node = new Node(Node.LITERAL, immutable);
        assertSame(immutable, node.getValue(), "Node should return the same immutable object reference");
    }

    @Test
    void getValue_onNullNodeThrowsNPE() {
        Node node = null;
        assertThrows(NullPointerException.class, () -> node.getValue(), "Calling getValue() on a null reference must throw NullPointerException");
    }
}