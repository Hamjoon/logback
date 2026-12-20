import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.util.regex.Pattern;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Node_toString_Test {

    class BadToString {

        @Override
        public String toString() {
            throw new IllegalStateException("bad value");
        }
    }

    class ThrowingObject {

        @Override
        public String toString() {
            throw new RuntimeException(new Exception("wrapped"));
        }
    }

//     class BadToString {

        @Override
        public String toString() {
            throw new IllegalStateException("bad value");
        }
    }

//     class ThrowingObject {

        @Override
        public String toString() {
            throw new RuntimeException(new Exception("wrapped"));
        }
    }

//     class BadToString {

        @Override
        public String toString() {
            throw new IllegalStateException("bad value");
        }
    }

//     class ThrowingObject {

        @Override
        public String toString() {
            throw new RuntimeException(new Exception("wrapped"));
        }
    }

    /**
     * Verify that {@code Node.toString()} correctly formats a LITERAL node
     * when there is no following node.
     */
//     @Test
//     void toString_returnsLiteralRepresentationWhenNoNext() {
//         // given
//         String literalValue = "myLiteral";
//         Node literalNode = new Node(Node.LITERAL, literalValue);
//         // when
//         String result = literalNode.toString();
//         // then
//         // Expected format: LITERAL(<value>)  (printNext() returns an empty string for a null next)
//         assertEquals(("LITERAL(" + literalValue) + ")", result, "toString() should return only the literal representation when next is null");
//     }

    /**
     * Verify that {@code Node.toString()} includes the string representation of the
     * next node when it is present.
     */
//     @Test
//     void toString_includesNextNodeRepresentation() {
//         // given
//         Node next = new Node(Node.LITERAL, "nextValue");
//         Node head = new Node(Node.LITERAL, "headValue");
//         head.setNext(next);
//         // when
//         String result = head.toString();
//         // then
//         // The result must contain the head literal part and the string produced by the next node.
//         assertTrue(result.startsWith("LITERAL(headValue)"), "Result should start with the head literal representation");
//         assertTrue(result.contains("LITERAL(nextValue)"), "Result should contain the string representation of the next node");
//     }

    /**
     * Verify that for non‑LITERAL node types the implementation falls back to
     * {@code super.toString()} and still appends the output of {@code printNext()}.
     */
//     @Test
//     void toString_usesSuperToStringForNonLiteralTypes() {
//         // given
//         // type other than LITERAL
//         Node nonLiteral = new Node(Node.SIMPLE_KEYWORD);
//         // when
//         String result = nonLiteral.toString();
//         // then
//         // super.toString() yields something like
//         // ch.qos.logback.core.pattern.parser.Node@<hashcode>
//         // We assert that the result starts with the fully‑qualified class name,
//         // contains an '@' character, and does not contain the literal marker.
//         String expectedPrefix = Node.class.getName() + "@";
//         assertTrue(result.startsWith(expectedPrefix), "Result should start with the default Object.toString() representation");
//         assertFalse(result.contains("LITERAL"), "Result should not contain the literal marker for non‑literal node types");
//     }

    /**
     * LITERAL branch – no next node.
     * Two cases: a normal string value and a {@code null} value.
     */
//     @ParameterizedTest(name = "[{index}] value=''{0}'' → expected=''{1}''")
//     @CsvSource({ // empty string used to represent a null value
//     "'hello',   LITERAL(hello)", "'',        LITERAL(null)" })
//     void toString_literalNoNext(String input, String expected) {
//         Object value = (input.isEmpty()) ? null : input;
//         Node node = new Node(Node.LITERAL, value);
//         String result = node.toString();
//         assertEquals(expected, result);
//     }

    /**
     * LITERAL branch – with a next LITERAL node.
     */
//     @Test
//     void toString_literalWithNextLiteral() {
//         Node second = new Node(Node.LITERAL, "second");
//         Node first = new Node(Node.LITERAL, "first");
//         first.setNext(second);
//         String result = first.toString();
//         assertEquals("LITERAL(first)LITERAL(second)", result);
//     }

    /**
     * LITERAL chain – three nodes.
     */
//     @Test
//     void toString_literalChainMultiple() {
//         Node third = new Node(Node.LITERAL, "c");
//         Node second = new Node(Node.LITERAL, "b");
//         Node first = new Node(Node.LITERAL, "a");
//         first.setNext(second);
//         second.setNext(third);
//         String result = first.toString();
//         assertEquals("LITERAL(a)LITERAL(b)LITERAL(c)", result);
//     }

    /**
     * LITERAL branch – with next non‑LITERAL node.
     */
//     @Test
//     void toString_literalWithNextNonLiteral() {
//         Node nonLiteral = new Node(Node.SIMPLE_KEYWORD, "kw");
//         Node literal = new Node(Node.LITERAL, "first");
//         literal.setNext(nonLiteral);
//         String result = literal.toString();
//         // Expected pattern: LITERAL(first) + default Object.toString of the next node
//         String regex = ("^LITERAL\\(first\\)" + Pattern.quote(Node.class.getName())) + "@[0-9a-fA-F]+$";
//         assertTrue(Pattern.matches(regex, result), () -> ("Result should match pattern: " + regex) + " but was: " + result);
//     }

    /**
     * Default branch – non‑LITERAL node with no next node.
     */
//     @Test
//     void toString_defaultNoNext() {
//         Node node = new Node(Node.SIMPLE_KEYWORD, "any");
//         String result = node.toString();
//         String regex = ("^" + Pattern.quote(Node.class.getName())) + "@[0-9a-fA-F]+$";
//         assertTrue(Pattern.matches(regex, result));
//     }

    /**
     * Default branch – non‑LITERAL node with a next LITERAL node.
     */
//     @Test
//     void toString_defaultWithNextLiteral() {
//         Node next = new Node(Node.LITERAL, "nextValue");
//         Node head = new Node(Node.SIMPLE_KEYWORD, "head");
//         head.setNext(next);
//         String result = head.toString();
//         String regex = ("^" + Pattern.quote(Node.class.getName())) + "@[0-9a-fA-F]+LITERAL\\(nextValue\\)$";
//         assertTrue(Pattern.matches(regex, result));
//     }

    /**
     * Default branch – with next non‑LITERAL node.
     */
//     @Test
//     void toString_defaultWithNextNonLiteral() {
//         Node second = new Node(Node.COMPOSITE_KEYWORD, "second");
//         Node first = new Node(Node.SIMPLE_KEYWORD, "first");
//         first.setNext(second);
//         String result = first.toString();
//         String regex = ((("^" + Pattern.quote(Node.class.getName())) + "@[0-9a-fA-F]+") + Pattern.quote(Node.class.getName())) + "@[0-9a-fA-F]+$";
//         assertTrue(Pattern.matches(regex, result));
//     }

    /**
     * Non‑LITERAL chain – three nodes.
     */
//     @Test
//     void toString_nonLiteralChainMultiple() {
//         Node third = new Node(Node.SIMPLE_KEYWORD, "third");
//         Node second = new Node(Node.COMPOSITE_KEYWORD, "second");
//         Node first = new Node(Node.SIMPLE_KEYWORD, "first");
//         first.setNext(second);
//         second.setNext(third);
//         String result = first.toString();
//         String regex = ((((("^" + Pattern.quote(Node.class.getName())) + "@[0-9a-fA-F]+") + Pattern.quote(Node.class.getName())) + "@[0-9a-fA-F]+") + Pattern.quote(Node.class.getName())) + "@[0-9a-fA-F]+$";
//         assertTrue(Pattern.matches(regex, result));
//     }

    /**
     * LITERAL node with a non‑String value (Integer).
     */
//     @Test
//     void toString_literalWithNonStringValue() {
//         Node node = new Node(Node.LITERAL, 123);
//         assertEquals("LITERAL(123)", node.toString());
//     }

    /**
     * Non‑LITERAL node with a {@code null} value.
     */
//     @Test
//     void toString_nonLiteralNullValue() {
//         Node node = new Node(Node.SIMPLE_KEYWORD, null);
//         String result = node.toString();
//         String regex = ("^" + Pattern.quote(Node.class.getName())) + "@[0-9a-fA-F]+$";
//         assertTrue(Pattern.matches(regex, result));
//     }

    /**
     * Unknown type handling – falls back to default branch.
     */
//     @Test
//     void toString_unknownTypeFallsBackToDefault() {
//         Node node = new Node(99, "whatever");
//         String result = node.toString();
//         String regex = ("^" + Pattern.quote(Node.class.getName())) + "@[0-9a-fA-F]+$";
//         assertTrue(Pattern.matches(regex, result));
//     }

    /**
     * LITERAL branch – value.toString throws {@link IllegalStateException}.
     * The exception must propagate unchanged.
     */
//     @Test
//     void toString_literalValueToStringThrowsIllegalStateException() {
//         class BadToString {
// 
//             @Override
//             public String toString() {
//                 throw new IllegalStateException("bad value");
//             }
//         }
//         Node node = new Node(Node.LITERAL, new BadToString());
//         assertThrows(IllegalStateException.class, node::toString);
//     }

    /**
     * Default branch – {@code printNext()} overridden to throw {@link NullPointerException}.
     */
//     @Test
//     void toString_defaultPrintNextThrowsNullPointerException() {
//         Node node = new Node(Node.SIMPLE_KEYWORD) {
// 
//             @Override
//             String printNext() {
//                 throw new NullPointerException("printNext NPE");
//             }
//         };
//         assertThrows(NullPointerException.class, node::toString);
//     }

    /**
     * Default branch – {@code printNext()} overridden to throw a generic {@link RuntimeException}.
     */
//     @Test
//     void toString_defaultPrintNextThrowsRuntimeException() {
//         Node node = new Node(Node.SIMPLE_KEYWORD) {
// 
//             @Override
//             String printNext() {
//                 throw new RuntimeException("custom runtime");
//             }
//         };
//         RuntimeException ex = assertThrows(RuntimeException.class, node::toString);
//         assertEquals("custom runtime", ex.getMessage());
//     }

    /**
     * LITERAL branch – {@code printNext()} overridden to throw {@link NullPointerException}.
     */
//     @Test
//     void toString_literalPrintNextThrowsNullPointerException() {
//         Node node = new Node(Node.LITERAL, "value") {
// 
//             @Override
//             String printNext() {
//                 throw new NullPointerException("next NPE");
//             }
//         };
//         assertThrows(NullPointerException.class, node::toString);
//     }

    /**
     * LITERAL branch – value is a proxy/mock whose {@code toString()} throws a generic {@link Exception}.
     * The JVM wraps checked exceptions thrown from {@code toString()} into an unchecked
     * {@link RuntimeException}, which we verify.
     */
//     @Test
//     void toString_literalValueProxyThrowsException() {
//         class ThrowingObject {
// 
//             @Override
//             public String toString() {
//                 throw new RuntimeException(new Exception("wrapped"));
//             }
//         }
//         Node node = new Node(Node.LITERAL, new ThrowingObject());
//         RuntimeException ex = assertThrows(RuntimeException.class, node::toString);
//         // The cause should be the original Exception
//         assertNotNull(ex.getCause());
//         assertEquals("wrapped", ex.getCause().getMessage());
//     }
}