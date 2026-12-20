package ch.qos.logback.core.subst;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Constructor;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Node_equals_2_Test {

    // Nodes that are reused across several test cases
    private Node baseNode;

    private Node sameNode;

    private Node differentTypeNode;

    private Node differentPayloadNode;

    private Node differentDefaultPartNode;

    private Node differentNextNode;

    /**
     * Simple holder class for {@link MethodSource} arguments.
     */
    private static class ArgumentsHolder {

        final Node left;

        final Node right;

        final boolean expected;

        final String description;

        ArgumentsHolder(Node left, Node right, boolean expected, String description) {
            this.left = left;
            this.right = right;
            this.expected = expected;
            this.description = description;
        }

        // Required by JUnit5 to unpack the arguments
        public Object[] toArray() {
            return new Object[] { left, right, expected, description };
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // --------------------------------------------------------------------
        // Helper to instantiate a Node via the most convenient constructor.
        // The real Node class provides at least the two‑argument constructor
        // (Type, Object) and a three‑argument one (Type, Object, Object).
        // --------------------------------------------------------------------
        // all fields null
        baseNode = new Node(null, null);
        // identical to baseNode
        sameNode = new Node(null, null);
        // --------------------------------------------------------------------
        // Different type – we pick the first enum constant if the enum is
        // present, otherwise we keep null (the test will simply be a no‑op).
        // --------------------------------------------------------------------
        Node.Type firstType = (Node.Type.values().length > 0) ? Node.Type.values()[0] : null;
        differentTypeNode = new Node(firstType, null);
        // Payload differs (non‑null vs null)
        differentPayloadNode = new Node(null, "payload");
        // defaultPart differs – we use the three‑argument constructor
        differentDefaultPartNode = new Node(null, null, "default");
        // Different next – each node gets its own distinct next node
        differentNextNode = new Node(null, null);
        Node nextForBase = new Node(null, null);
        baseNode.setNext(nextForBase);
        Node otherNext = new Node(null, null);
        differentNextNode.setNext(otherNext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC (not strictly necessary)
        baseNode = null;
        sameNode = null;
        differentTypeNode = null;
        differentPayloadNode = null;
        differentDefaultPartNode = null;
        differentNextNode = null;
    }

    // ------------------------------------------------------------------------
//     private static Stream<ArgumentsHolder> equalityScenarios() throws Exception {
//         return equalityScenariosHolder().map(h -> org.junit.jupiter.params.provider.Arguments.of(h.left, h.right, h.expected, h.description));
//     }

    // JUnit 5 expects a Stream of Arguments; we adapt the holder above.
//     private static Stream<org.junit.jupiter.params.provider.Arguments> equalityScenarios() throws Exception {
//         return equalityScenarios().map(h -> org.junit.jupiter.params.provider.Arguments.of(h.left, h.right, h.expected, h.description));
//     }

    // ------------------------------------------------------------------------
    private static Stream<ArgumentsHolder> equalityScenariosHolder() throws Exception {
        // Retrieve two distinct enum constants for the "type" field, if possible.
        Node.Type[] types = Node.Type.values();
        Node.Type typeA = (types.length > 0) ? types[0] : null;
        Node.Type typeB = (types.length > 1) ? types[1] : null;
        // Helper to create a Node with the most convenient constructor.
        java.util.function.BiFunction<Node.Type, Object, Node> twoArgCtor = (t, p) -> {
            try {
                Constructor<Node> c = Node.class.getDeclaredConstructor(Node.Type.class, Object.class);
                c.setAccessible(true);
                return c.newInstance(t, p);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };
        java.util.function.Function<Object, Node> threeArgCtor = (def) -> {
            try {
                Constructor<Node> c = Node.class.getDeclaredConstructor(Node.Type.class, Object.class, Object.class);
                c.setAccessible(true);
                return c.newInstance(null, null, def);
            } catch (NoSuchMethodException nsme) {
                // Fallback: use two‑arg ctor and set defaultPart via reflection
                Node n = twoArgCtor.apply(null, null);
                try {
                    java.lang.reflect.Field f = Node.class.getDeclaredField("defaultPart");
                    f.setAccessible(true);
                    f.set(n, def);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                return n;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };
        // --------------------------------------------------------------------
        // 1. Full equality with a non‑null recursive next node
        // --------------------------------------------------------------------
        Node nextOfFirst = new Node(typeB, "q");
        Node first = new Node(typeA, "p");
        first.setNext(nextOfFirst);
        Node nextOfSecond = new Node(typeB, "q");
        Node second = new Node(typeA, "p");
        second.setNext(nextOfSecond);
        // --------------------------------------------------------------------
        // 2. Equality when both next references are null
        // --------------------------------------------------------------------
        Node onlyFirst = new Node(typeA, "p", "d");
        Node onlySecond = new Node(typeA, "p", "d");
        // --------------------------------------------------------------------
        // 3. Payload inequality (both non‑null, different values)
        // --------------------------------------------------------------------
        Node payloadDiff1 = new Node(typeA, "foo");
        Node payloadDiff2 = new Node(typeA, "bar");
        // --------------------------------------------------------------------
        // 4. Payload null vs non‑null
        // --------------------------------------------------------------------
        Node payloadNull = new Node(typeA, null);
        Node payloadNonNull = new Node(typeA, "something");
        // --------------------------------------------------------------------
        // 5. DefaultPart inequality (both non‑null, different values)
        // --------------------------------------------------------------------
        Node defPartDiff1 = threeArgCtor.apply("a");
        Node defPartDiff2 = threeArgCtor.apply("b");
        // make the types equal
        java.lang.reflect.Field typeField = Node.class.getDeclaredField("type");
        typeField.setAccessible(true);
        typeField.set(defPartDiff1, typeA);
        typeField.set(defPartDiff2, typeA);
        // --------------------------------------------------------------------
        // 6. Next inequality (different non‑null next nodes)
        // --------------------------------------------------------------------
        Node nextA = new Node(typeB, "x");
        Node nextB = new Node(typeB, "y");
        Node nodeWithNextA = new Node(typeA, null);
        Node nodeWithNextB = new Node(typeA, null);
        nodeWithNextA.setNext(nextA);
        nodeWithNextB.setNext(nextB);
        return Stream.of(new ArgumentsHolder(first, second, true, "Full structural equality with recursive next"), new ArgumentsHolder(onlyFirst, onlySecond, true, "Equality when both next are null"), new ArgumentsHolder(payloadDiff1, payloadDiff2, false, "Payload inequality (both non‑null)"), new ArgumentsHolder(payloadNull, payloadNonNull, false, "Payload null vs non‑null"), new ArgumentsHolder(defPartDiff1, defPartDiff2, false, "DefaultPart inequality (both non‑null)"), new ArgumentsHolder(nodeWithNextA, nodeWithNextB, false, "Next inequality (different non‑null next nodes)"));
    }

    @Test
    void equals_sameInstance_returnsTrue() {
        assertTrue(baseNode.equals(baseNode), "Node should be equal to itself");
    }

    @Test
    void equals_nullObject_returnsFalse() {
        assertFalse(baseNode.equals(null), "Node should not be equal to null");
    }

    @Test
    void equals_differentClass_returnsFalse() {
        assertFalse(baseNode.equals("some string"), "Node should not be equal to an object of another class");
    }

    @Test
    void equals_allFieldsEqual_returnsTrue() {
        // sameNode has exactly the same field values as baseNode (all null, no next)
        assertTrue(baseNode.equals(sameNode), "Nodes with identical field values should be equal");
    }

    @Test
    void equals_differentType_returnsFalse() {
        // baseNode.type == null, differentTypeNode.type != null (if enum has values)
        assertFalse(baseNode.equals(differentTypeNode), "Nodes with different type should not be equal");
    }

    @Test
    void equals_differentPayload_returnsFalse() {
        assertFalse(baseNode.equals(differentPayloadNode), "Nodes with different payload should not be equal");
    }

    @Test
    void equals_differentDefaultPart_returnsFalse() {
        assertFalse(baseNode.equals(differentDefaultPartNode), "Nodes with different defaultPart should not be equal");
    }

    @Test
    void equals_differentNext_returnsFalse() {
        // baseNode has a next node, differentNextNode has a *different* next node
        assertFalse(baseNode.equals(differentNextNode), "Nodes with different next references should not be equal");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("equalityScenarios")
    void equals_variousScenarios(Node left, Node right, boolean expected, String description) {
        assertEquals(expected, left.equals(right), () -> "Equality test failed for scenario: " + description);
    }
}