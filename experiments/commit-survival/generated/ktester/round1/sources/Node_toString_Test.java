package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Arrays;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Node_toString_Test {

    /**
     * Simple custom class used for the “custom object value” test case.
     */
    static class Foo {

        @Override
        public String toString() {
            return "FooObj";
        }
    }

    /**
     * Supplies the arguments for {@link #toString_LiteralBranch}.
     */
    private static Stream<Arguments> literalCases() {
        return Stream.of(// plain string
        Arguments.of("hello", "", "LITERAL(hello)", "Node type is LITERAL and value is a non‑null String \"hello\"; printNext() empty."), // null value
        Arguments.of(null, "", "LITERAL(null)", "Node type is LITERAL and the stored value is null; printNext() empty."), // integer value
        Arguments.of(42, "", "LITERAL(42)", "Node type is LITERAL and the value is an Integer 42; printNext() empty."), // custom printNext
        Arguments.of("test", "NEXT", "LITERAL(test)NEXT", "Node type is LITERAL, value \"test\" and printNext() returns \"NEXT\"."));
    }

    /**
     * Verify that a {@code LITERAL} node without a next node produces the expected string.
     */
    @Test
    void toString_ShouldReturnLiteralRepresentation_WhenTypeIsLiteralAndNoNext() {
        // given
        Node node = new Node(Node.LITERAL, "abc");
        // when
        String result = node.toString();
        // then
        assertEquals("LITERAL(abc)", result, "toString() should render a LITERAL node as LITERAL(value) when there is no next node");
    }

    /**
     * Verify that a {@code LITERAL} node with a stubbed {@code printNext()} appends the stubbed value.
     */
    @Test
    void toString_ShouldAppendPrintNext_WhenNextIsPresent() {
        // given
        Node realNode = new Node(Node.LITERAL, "xyz");
        Node node = Mockito.spy(realNode);
        doReturn("[next]").when(node).printNext();
        // when
        String result = node.toString();
        // then
        assertEquals("LITERAL(xyz)[next]", result, "toString() should append the result of printNext() after the LITERAL representation");
    }

    /**
     * Verify that a non‑LITERAL node falls back to {@code Object#toString()} and appends {@code printNext()}.
     */
    @Test
    void toString_ShouldUseObjectToStringAndAppendPrintNext_WhenTypeIsNotLiteral() {
        // given
        Node realNode = new Node(Node.SIMPLE_KEYWORD);
        Node node = Mockito.spy(realNode);
        doReturn("<next>").when(node).printNext();
        // when
        String result = node.toString();
        // then
        String expectedPrefix = node.getClass().getName() + "@" + Integer.toHexString(node.hashCode());
        String expected = expectedPrefix + "<next>";
        assertEquals(expected, result, "toString() should start with Object.toString() representation followed by printNext()");
    }

    /**
     * Parameterised test that covers the four basic {@code LITERAL} cases:
     * <ul>
     *   <li>plain string value</li>
     *   <li>null value</li>
     *   <li>numeric value</li>
     *   <li>custom {@code printNext()} value</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("literalCases")
    void toString_LiteralBranch(Object value, String printNextStub, String expected, String description) {
        // given – a real LITERAL node
        Node realNode = new Node(Node.LITERAL, value);
        Node node = Mockito.spy(realNode);
        // stub printNext() according to the test data (empty string if null)
        if (printNextStub != null) {
            doReturn(printNextStub).when(node).printNext();
        } else {
            // simulate a null return – the real method will throw NPE
            doReturn(null).when(node).printNext();
        }
        // when / then
        if ("NullPointerException".equals(expected)) {
            assertThrows(NullPointerException.class, node::toString, "When printNext() returns null a NPE must be propagated");
        } else {
            String result = node.toString();
            assertEquals(expected, result, description);
        }
    }

    @Test
    void toString_LiteralWithBoolean() {
        Node node = Mockito.spy(new Node(Node.LITERAL, true));
        doReturn("").when(node).printNext();
        assertEquals("LITERAL(true)", node.toString(), "Boolean true should be rendered inside the literal wrapper.");
    }

    @Test
    void toString_LiteralWithDouble() {
        Node node = Mockito.spy(new Node(Node.LITERAL, 3.14));
        doReturn("").when(node).printNext();
        assertEquals("LITERAL(3.14)", node.toString(), "Double value should be rendered inside the literal wrapper.");
    }

    @Test
    void toString_LiteralWithCustomObject() {
        Node node = Mockito.spy(new Node(Node.LITERAL, new Foo()));
        doReturn("").when(node).printNext();
        assertEquals("LITERAL(FooObj)", node.toString(), "Custom object's toString() result must appear inside the literal wrapper.");
    }

    @Test
    void toString_LiteralWithArray() {
        int[] array = new int[] { 1, 2, 3 };
        // The expected representation uses Arrays.toString as described in the spec.
        String expectedValue = Arrays.toString(array);
        Node node = Mockito.spy(new Node(Node.LITERAL, array));
        doReturn("").when(node).printNext();
        assertEquals("LITERAL(" + expectedValue + ")", node.toString(), "Array value should be rendered via Arrays.toString inside the literal wrapper.");
    }

    @Test
    void toString_DefaultBranch_SimpleKeyword_NoNext() {
        Node realNode = new Node(Node.SIMPLE_KEYWORD);
        Node node = Mockito.spy(realNode);
        doReturn("").when(node).printNext();
        String result = node.toString();
        String expectedPrefix = node.getClass().getName() + "@" + Integer.toHexString(node.hashCode());
        assertEquals(expectedPrefix, result, "Non‑LITERAL node should return Object.toString() representation when printNext() is empty.");
    }

    @Test
    void toString_DefaultBranch_CompositeKeyword_WithCustomNext() {
        Node realNode = new Node(Node.COMPOSITE_KEYWORD);
        Node node = Mockito.spy(realNode);
        doReturn("TAIL").when(node).printNext();
        String result = node.toString();
        String expectedPrefix = node.getClass().getName() + "@" + Integer.toHexString(node.hashCode());
        assertEquals(expectedPrefix + "TAIL", result, "Non‑LITERAL node should append custom printNext() value after Object.toString().");
    }

    @Test
    void toString_DefaultBranch_UnknownType_NoNext() {
        Node realNode = new Node(99, "ignored");
        Node node = Mockito.spy(realNode);
        doReturn("").when(node).printNext();
        String result = node.toString();
        String expectedPrefix = node.getClass().getName() + "@" + Integer.toHexString(node.hashCode());
        assertEquals(expectedPrefix, result, "Unknown type should fall back to Object.toString() when printNext() is empty.");
    }

    @Test
    void toString_DefaultBranch_UnknownType_WithCustomNext() {
        Node realNode = new Node(99, "ignored");
        Node node = Mockito.spy(realNode);
        doReturn("XYZ").when(node).printNext();
        String result = node.toString();
        String expectedPrefix = node.getClass().getName() + "@" + Integer.toHexString(node.hashCode());
        assertEquals(expectedPrefix + "XYZ", result, "Unknown type should concatenate custom printNext() after Object.toString().");
    }

    @Test
    void toString_DefaultBranch_ChainingWithNextNode() {
        // next node – a literal node that will be rendered by its own toString()
        Node nextNode = new Node(Node.LITERAL, "next");
        // first node – non‑LITERAL; its printNext() is stubbed to delegate to nextNode.toString()
        Node first = Mockito.spy(new Node(Node.SIMPLE_KEYWORD));
        doAnswer(invocation -> nextNode.toString()).when(first).printNext();
        String result = first.toString();
        String expectedPrefix = first.getClass().getName() + "@" + Integer.toHexString(first.hashCode());
        String expected = expectedPrefix + "LITERAL(next)";
        assertEquals(expected, result, "First node should concatenate the toString() of its next node after its own Object.toString().");
    }

    @Test
    void toString_NullPrintNext_PropagatesNPE() {
        Node node = Mockito.spy(new Node(Node.LITERAL, "any"));
        // force null return
        doReturn(null).when(node).printNext();
        assertThrows(NullPointerException.class, node::toString, "When printNext() returns null, StringBuilder.append should throw NPE which must propagate.");
    }
}
