package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class Node_getType_Test {

    // -------------------------------------------------------------------------
    private Node literalNode;

    private Node simpleKeywordNode;

    private Node compositeKeywordNode;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Node instance for each possible type.
        literalNode = new Node(Node.LITERAL);
        simpleKeywordNode = new Node(Node.SIMPLE_KEYWORD);
        compositeKeywordNode = new Node(Node.COMPOSITE_KEYWORD);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release references (helpful for large test suites).
        literalNode = null;
        simpleKeywordNode = null;
        compositeKeywordNode = null;
    }

    private static Stream<Arguments> validTypeProvider() {
        return Stream.of(// LITERAL
        Arguments.of(0, "literal", 0), // SIMPLE_KEYWORD
        Arguments.of(1, "simple", 1), // COMPOSITE_KEYWORD
        Arguments.of(2, "composite", 2), // custom value with a defined type
        Arguments.of(1, "custom", 1));
    }

    private static Stream<Arguments> boundaryTypeProvider() {
        return Stream.of(Arguments.of(-1, "negative", -1), Arguments.of(3, "unknown", 3), Arguments.of(Integer.MAX_VALUE, null, Integer.MAX_VALUE), Arguments.of(Integer.MIN_VALUE, null, Integer.MIN_VALUE));
    }

    private static Stream<Arguments> idempotentProvider() {
        return Stream.of(Arguments.of(0, "literal"), Arguments.of(1, "simple"), Arguments.of(2, "composite"));
    }

    @Test
    @DisplayName("getType() should return LITERAL (0) for a node created with LITERAL")
    void getTypeReturnsLiteral() {
        assertEquals(Node.LITERAL, literalNode.getType(), "Node created with LITERAL should report type LITERAL");
    }

    @Test
    @DisplayName("getType() should return SIMPLE_KEYWORD (1) for a node created with SIMPLE_KEYWORD")
    void getTypeReturnsSimpleKeyword() {
        assertEquals(Node.SIMPLE_KEYWORD, simpleKeywordNode.getType(), "Node created with SIMPLE_KEYWORD should report type SIMPLE_KEYWORD");
    }

    @Test
    @DisplayName("getType() should return COMPOSITE_KEYWORD (2) for a node created with COMPOSITE_KEYWORD")
    void getTypeReturnsCompositeKeyword() {
        assertEquals(Node.COMPOSITE_KEYWORD, compositeKeywordNode.getType(), "Node created with COMPOSITE_KEYWORD should report type COMPOSITE_KEYWORD");
    }

    @Test
    @DisplayName("getType() should return the same value passed to the constructor when a custom value is supplied")
    void getTypeWithCustomValue() {
        // Arrange: create a node with a custom value and a specific type.
        Object customValue = "custom";
        Node customNode = new Node(Node.SIMPLE_KEYWORD, customValue);
        // Act & Assert
        assertEquals(Node.SIMPLE_KEYWORD, customNode.getType(), "Node should retain the type supplied to the constructor even when a value is provided");
    }

    /**
     * Valid type values (including the three constants) and a custom value.
     */
    @ParameterizedTest(name = "{index} => type={0}, value={1}, expected={2}")
    @MethodSource("validTypeProvider")
    @DisplayName("Valid type values should be returned unchanged by getType()")
    void getTypeValidValues(int type, Object value, int expected) {
        Node node = new Node(type, value);
        assertEquals(expected, node.getType(), "Node created with type " + type + " should return the same type");
    }

    /**
     * Boundary and out‑of‑range type values.
     */
    @ParameterizedTest(name = "{index} => type={0}, value={1}, expected={2}")
    @MethodSource("boundaryTypeProvider")
    @DisplayName("Boundary and out‑of‑range type values should be returned unchanged")
    void getTypeBoundaryValues(int type, Object value, int expected) {
        Node node = new Node(type, value);
        assertEquals(expected, node.getType(), "Node created with out‑of‑range type " + type + " should return that exact value");
    }

    /**
     * After linking a second node via {@code setNext}, the original node's
     * {@code getType()} must still return its own type.
     */
    @Test
    @DisplayName("Original node's type remains unchanged after linking a next node")
    void getTypeAfterLinkingNextNode() {
        // Arrange: create the original node (type 1) and its next node (type 2)
        Node original = new Node(1, "simple");
        Node next = new Node(2, "composite");
        original.setNext(next);
        // Act & Assert: original node's type stays 1
        assertEquals(1, original.getType(), "Linking a next node must not affect the original node's type");
    }

    /**
     * Repeated calls to {@code getType()} must be idempotent.
     */
    @ParameterizedTest(name = "{index} => type={0}, value={1}")
    @MethodSource("idempotentProvider")
    @DisplayName("Multiple calls to getType() return the same value")
    void getTypeIdempotent(int type, Object value) {
        Node node = new Node(type, value);
        int first = node.getType();
        int second = node.getType();
        int third = node.getType();
        assertAll(() -> assertEquals(first, second, "Second call should match first call"), () -> assertEquals(first, third, "Third call should match first call"));
    }

    /**
     * Node created with a {@code null} value should still report its type.
     */
    @Test
    @DisplayName("Node with null value still returns its type")
    void getTypeWithNullValue() {
        Node node = new Node(0, null);
        assertEquals(0, node.getType(), "Even when the stored value is null, getType() must return the node's type");
    }

    /**
     * Calling {@code getType()} on a {@code null} reference must throw
     * {@link NullPointerException}.
     */
    @Test
    @DisplayName("Calling getType() on a null reference throws NullPointerException")
    void getTypeOnNullReference() {
        Node nullNode = null;
        assertThrows(NullPointerException.class, () -> {
            // The following line is expected to throw NPE.
            nullNode.getType();
        }, "Invoking getType() on a null Node reference should throw NullPointerException");
    }
}
