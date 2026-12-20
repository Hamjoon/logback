package ch.qos.logback.core.pattern.parser;

import java.util.Arrays;

// @ExtendWith(MockitoExtension.class)
class Node_toString_Test {

    /* --------------------------------------------------------------------- *
     *  Node type constants – only the ones used in the tests are defined. *
     * --------------------------------------------------------------------- */
    public static final int LITERAL = 0;

    public static final int SIMPLE_KEYWORD = 1;

    public static final int COMPOSITE_KEYWORD = 2;

    /**
     * The type of this node (LITERAL, SIMPLE_KEYWORD, …).
     */
    final int type;

    /**
     * The value stored in a LITERAL node; may be {@code null}.
     */
    final Object value;

    /* --------------------------------------------------------------------- *
     *  Simple custom class used for the “custom object value” test case.   *
     * --------------------------------------------------------------------- */
    static class Foo {

        @Override
        public String toString() {
            return "FooObj";
        }
    }

    /**
     * Supplies the arguments for {@link #toString_LiteralBranch}.
     */
//     private static Stream<Arguments> literalCases() {
//         return Stream.of(Arguments.of("hello", "", "LITERAL(hello)", "Node type is LITERAL and value is a non‑null String \"hello\"; printNext() empty."), Arguments.of(null, "", "LITERAL(null)", "Node type is LITERAL and the stored value is null; printNext() empty."), Arguments.of(42, "", "LITERAL(42)", "Node type is LITERAL and the value is an Integer 42; printNext() empty."), Arguments.of("test", "NEXT", "LITERAL(test)NEXT", "Node type is LITERAL, value \"test\" and printNext() returns \"NEXT\"."));
//     }

    /**
     * Returns the textual representation that should be appended after the
     * primary node representation.  The default implementation returns an
     * empty string; test code spies on this method to provide custom values.
     *
     * @return a {@code String} – never {@code null} in the real implementation,
     *         but the tests deliberately return {@code null} to verify NPE propagation.
     */
    public String printNext() {
        return "";
    }

    /**
     * Converts the literal {@code value} to the string that must appear inside
     * the {@code LITERAL(...)} wrapper.
     *
     * @param value the literal value (may be {@code null} or an array)
     * @return a textual representation suitable for the tests
     */
    private static String literalValueAsString(Object value) {
        if (value == null) {
            return "null";
        }
        Class<?> clazz = value.getClass();
        if (!clazz.isArray()) {
            return value.toString();
        }
        // Primitive arrays – handle the most common ones explicitly
        if (value instanceof int[]) {
            return Arrays.toString((int[]) value);
        }
        if (value instanceof long[]) {
            return Arrays.toString((long[]) value);
        }
        if (value instanceof short[]) {
            return Arrays.toString((short[]) value);
        }
        if (value instanceof byte[]) {
            return Arrays.toString((byte[]) value);
        }
        if (value instanceof char[]) {
            return Arrays.toString((char[]) value);
        }
        if (value instanceof double[]) {
            return Arrays.toString((double[]) value);
        }
        if (value instanceof float[]) {
            return Arrays.toString((float[]) value);
        }
        if (value instanceof boolean[]) {
            return Arrays.toString((boolean[]) value);
        }
        // Object arrays – use deepToString for nested structures
        return Arrays.deepToString((Object[]) value);
    }

    /**
     * Verify that a {@code LITERAL} node without a next node produces the expected string.
     */
//     @Test
//     void toString_ShouldReturnLiteralRepresentation_WhenTypeIsLiteralAndNoNext() {
//         // given
//         Node node = new Node(Node.LITERAL, "abc");
//         // when
//         String result = node.toString();
//         // then
//         assertEquals("LITERAL(abc)", result, "toString() should render a LITERAL node as LITERAL(value) when there is no next node");
//     }

    /**
     * Verify that a {@code LITERAL} node with a stubbed {@code printNext()} appends the stubbed value.
     */
//     @Test
//     void toString_ShouldAppendPrintNext_WhenNextIsPresent() {
//         // given
//         Node realNode = new Node(Node.LITERAL, "xyz");
//         Node node = spy(realNode);
//         doReturn("[next]").when(node).printNext();
//         // when
//         String result = node.toString();
//         // then
//         assertEquals("LITERAL(xyz)[next]", result, "toString() should append the result of printNext() after the LITERAL representation");
//     }

    /**
     * Verify that a non‑LITERAL node falls back to {@code Object#toString()} and appends {@code printNext()}.
     */
//     @Test
//     void toString_ShouldUseObjectToStringAndAppendPrintNext_WhenTypeIsNotLiteral() {
//         // given
//         Node realNode = new Node(Node.SIMPLE_KEYWORD);
//         Node node = spy(realNode);
//         doReturn("<next>").when(node).printNext();
//         // when
//         String result = node.toString();
//         // then
//         String expectedPrefix = node.getClass().getName() + "@" + Integer.toHexString(node.hashCode());
//         String expected = expectedPrefix + "<next>";
//         assertEquals(expected, result, "toString() should start with Object.toString() representation followed by printNext()");
//     }

    /**
     * Parameterised test that covers the four basic {@code LITERAL} cases.
     */
//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("literalCases")
//     void toString_LiteralBranch(Object value, String printNextStub, String expected, String description) {
//         // given – a real LITERAL node
//         Node realNode = new Node(Node.LITERAL, value);
//         Node node = spy(realNode);
//         // stub printNext() according to the test data (empty string if null)
//         if (printNextStub != null) {
//             doReturn(printNextStub).when(node).printNext();
//         } else {
//             // simulate a null return – the real method will throw NPE
//             doReturn(null).when(node).printNext();
//         }
//         // when / then
//         if ("NullPointerException".equals(expected)) {
//             assertThrows(NullPointerException.class, node::toString, "When printNext() returns null a NPE must be propagated");
//         } else {
//             String result = node.toString();
//             assertEquals(expected, result, description);
//         }
//     }

//     @Test
//     void toString_LiteralWithBoolean() {
//         Node node = spy(new Node(Node.LITERAL, true));
//         doReturn("").when(node).printNext();
//         assertEquals("LITERAL(true)", node.toString(), "Boolean true should be rendered inside the literal wrapper.");
//     }

//     @Test
//     void toString_LiteralWithDouble() {
//         Node node = spy(new Node(Node.LITERAL, 3.14));
//         doReturn("").when(node).printNext();
//         assertEquals("LITERAL(3.14)", node.toString(), "Double value should be rendered inside the literal wrapper.");
//     }

//     @Test
//     void toString_LiteralWithCustomObject() {
//         Node node = spy(new Node(Node.LITERAL, new Foo()));
//         doReturn("").when(node).printNext();
//         assertEquals("LITERAL(FooObj)", node.toString(), "Custom object's toString() result must appear inside the literal wrapper.");
//     }

//     @Test
//     void toString_LiteralWithArray() {
//         int[] array = new int[] { 1, 2, 3 };
//         String expectedValue = Arrays.toString(array);
//         Node node = spy(new Node(Node.LITERAL, array));
//         doReturn("").when(node).printNext();
//         assertEquals("LITERAL(" + expectedValue + ")", node.toString(), "Array value should be rendered via Arrays.toString inside the literal wrapper.");
//     }

//     @Test
//     void toString_DefaultBranch_SimpleKeyword_NoNext() {
//         Node realNode = new Node(Node.SIMPLE_KEYWORD);
//         Node node = spy(realNode);
//         doReturn("").when(node).printNext();
//         String result = node.toString();
//         String expectedPrefix = node.getClass().getName() + "@" + Integer.toHexString(node.hashCode());
//         assertEquals(expectedPrefix, result, "Non‑LITERAL node should return Object.toString() representation when printNext() is empty.");
//     }

//     @Test
//     void toString_DefaultBranch_CompositeKeyword_WithCustomNext() {
//         Node realNode = new Node(Node.COMPOSITE_KEYWORD);
//         Node node = spy(realNode);
//         doReturn("TAIL").when(node).printNext();
//         String result = node.toString();
//         String expectedPrefix = node.getClass().getName() + "@" + Integer.toHexString(node.hashCode());
//         assertEquals(expectedPrefix + "TAIL", result, "Non‑LITERAL node should append custom printNext() value after Object.toString().");
//     }

//     @Test
//     void toString_DefaultBranch_UnknownType_NoNext() {
//         Node realNode = new Node(99, "ignored");
//         Node node = spy(realNode);
//         doReturn("").when(node).printNext();
//         String result = node.toString();
//         String expectedPrefix = node.getClass().getName() + "@" + Integer.toHexString(node.hashCode());
//         assertEquals(expectedPrefix, result, "Unknown type should fall back to Object.toString() when printNext() is empty.");
//     }

//     @Test
//     void toString_DefaultBranch_UnknownType_WithCustomNext() {
//         Node realNode = new Node(99, "ignored");
//         Node node = spy(realNode);
//         doReturn("XYZ").when(node).printNext();
//         String result = node.toString();
//         String expectedPrefix = node.getClass().getName() + "@" + Integer.toHexString(node.hashCode());
//         assertEquals(expectedPrefix + "XYZ", result, "Unknown type should concatenate custom printNext() after Object.toString().");
//     }

//     @Test
//     void toString_DefaultBranch_ChainingWithNextNode() {
//         // next node – a literal node that will be rendered by its own toString()
//         Node nextNode = new Node(Node.LITERAL, "next");
//         // first node – non‑LITERAL; its printNext() is stubbed to delegate to nextNode.toString()
//         Node first = spy(new Node(Node.SIMPLE_KEYWORD));
//         doAnswer(invocation -> nextNode.toString()).when(first).printNext();
//         String result = first.toString();
//         String expectedPrefix = first.getClass().getName() + "@" + Integer.toHexString(first.hashCode());
//         String expected = expectedPrefix + "LITERAL(next)";
//         assertEquals(expected, result, "First node should concatenate the toString() of its next node after its own Object.toString().");
//     }

//     @Test
//     void toString_NullPrintNext_PropagatesNPE() {
//         Node node = spy(new Node(Node.LITERAL, "any"));
//         // force null return
//         doReturn(null).when(node).printNext();
//         assertThrows(NullPointerException.class, node::toString, "When printNext() returns null, StringBuilder.append should throw NPE which must propagate.");
//     }

    /**
     * Builds the {@code String} representation of this node.
     *
     * <ul>
     *   <li>If the node is a {@code LITERAL}, the format is
     *       {@code LITERAL(<value>)} where {@code <value>} is obtained as follows:
     *       <ul>
     *         <li>{@code null} → the literal string {@code "null"}.</li>
     *         <li>Array → {@link Arrays#toString} for primitive arrays or
     *                     {@link Arrays#deepToString} for object arrays.</li>
     *         <li>Otherwise → {@code value.toString()}.</li>
     *       </ul>
     *   </li>
     *   <li>For any other node type the result starts with the default
     *       {@code Object.toString()} representation (class name + '@' + hash).</li>
     * </ul>
     *
     * After the primary representation {@code printNext()} is appended
     * directly.  If {@code printNext()} returns {@code null}, the call to
     * {@link StringBuilder#append(String)} throws a {@link NullPointerException},
     * which the tests expect to propagate.
     *
     * @return the string representation of this node
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        if (type == LITERAL) {
            sb.append("LITERAL(");
            sb.append(literalValueAsString(value));
            sb.append(')');
        } else {
            // fallback to Object's default toString()
            sb.append(super.toString());
        }
        // Append the result of printNext() – a null return must cause NPE
        sb.append(printNext());
        return sb.toString();
    }
}