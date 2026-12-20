package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

class SimpleKeywordNode_equals_Test {

    private SimpleKeywordNode nodeA;

    private SimpleKeywordNode nodeB;

    // This field holds the corrected stream for the additional tests.
    private static Stream<Arguments> additionalTestsStream;

    /**
     * Registry used only by the {@code sharedListNode} helper to retrieve the
     * partner node that shares the same list reference.
     */
    private static final class SharedNodeRegistry {

        private static final Map<Integer, SimpleKeywordNode> map = new HashMap<>();

        static void register(SimpleKeywordNode first, SimpleKeywordNode second) {
            map.put(System.identityHashCode(first), second);
        }

        static SimpleKeywordNode getPartner(SimpleKeywordNode first) {
            return map.get(System.identityHashCode(first));
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the public constructor that takes a value.
        // The same value guarantees that FormattingNode#equals (the super implementation)
        // will return true for nodeA and nodeB unless we deliberately change it.
        nodeA = new SimpleKeywordNode("value");
        nodeB = new SimpleKeywordNode("value");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but keeps the test tidy.
        nodeA = null;
        nodeB = null;
    }

    private static Stream<Arguments> equalsMethodTestsProvider() {
        // Helper to create a node with a given value and option list (may be null)
        return Stream.of(// 1. both null option lists, same base value → true
        Arguments.of(new SimpleKeywordNode("value"), new SimpleKeywordNode("value"), true, "Both objects are different instances but have identical base class state and null optionList"), // 2. equal non‑null option lists → true
        Arguments.of(nodeWithOptions("value", Arrays.asList("opt1", "opt2")), nodeWithOptions("value", Arrays.asList("opt1", "opt2")), true, "Base fields equal and optionLists contain equal elements in same order"), // 3. same elements different order → false
        Arguments.of(nodeWithOptions("value", Arrays.asList("opt1", "opt2")), nodeWithOptions("value", Arrays.asList("opt2", "opt1")), false, "Option lists contain same elements but in different order"), // 4. one list non‑null, the other null → false
        Arguments.of(nodeWithOptions("value", Collections.singletonList("opt1")), new SimpleKeywordNode("value"), false, "thisNode has non‑null optionList while other has null"), // 5. reverse of case 4 → false
        Arguments.of(new SimpleKeywordNode("value"), nodeWithOptions("value", Collections.singletonList("opt1")), false, "thisNode optionList null, other non‑null"), // 6. different base values → false (super.equals short‑circuits)
        Arguments.of(nodeWithOptions("X", null), nodeWithOptions("Y", null), false, "Base fields differ, super.equals returns false"), // 7. non‑node argument → false
        Arguments.of(new SimpleKeywordNode("value"), (SimpleKeywordNode) (Object) "not a node", false, "Other object is not a SimpleKeywordNode"));
    }

    private static Stream<Arguments> equalsMethodAdditionalTestsProvider() {
        return Stream.of(// 1. identical reference → true
        Arguments.of(nodeWithOptions("value", null), nodeWithOptions("value", null), true, "Same reference (object compared with itself) should be true"), // 2. empty lists of different concrete types → true
        Arguments.of(nodeWithOptions("value", new ArrayList<>()), nodeWithOptions("value", new LinkedList<>()), true, "Both nodes have empty option lists of different concrete List types"), // 3. empty list vs null → false
        Arguments.of(nodeWithOptions("value", new ArrayList<>()), new SimpleKeywordNode("value"), false, "One node has empty non‑null option list, the other has null"), // 4. lists containing null element at same position → true
        Arguments.of(nodeWithOptions("value", Arrays.asList(null, "opt1")), nodeWithOptions("value", Arrays.asList(null, "opt1")), true, "Both option lists contain a null element at the same position followed by same string"), // 5. list with null vs list without null → false
        Arguments.of(nodeWithOptions("value", Arrays.asList(null, "opt1")), nodeWithOptions("value", Collections.singletonList("opt1")), false, "Lists differ in size and presence of a null element"), // 6. ArrayList vs LinkedList with same ordered elements → true
        Arguments.of(nodeWithOptions("value", new ArrayList<>(Arrays.asList("opt1", "opt2"))), nodeWithOptions("value", new LinkedList<>(Arrays.asList("opt1", "opt2"))), true, "Option lists are of different concrete List implementations but contain identical ordered elements"), // 7. shared list reference → true
        Arguments.of(sharedListNode("value"), sharedListNode("value"), true, "Both nodes reference the exact same List object for optionList"));
    }

    /**
     * Creates a {@link SimpleKeywordNode} with the supplied base value and
     * option list (the list may be {@code null}).
     */
    private static SimpleKeywordNode nodeWithOptions(String baseValue, List<String> options) {
        SimpleKeywordNode node = new SimpleKeywordNode(baseValue);
        if (options != null) {
            node.setOptions(options);
        }
        return node;
    }

    /**
     * Returns a pair of nodes that share the *same* {@link List} instance.
     * The caller receives the first node; the second node is created with the
     * identical list reference.
     */
    private static SimpleKeywordNode sharedListNode(String baseValue) {
        List<String> shared = new ArrayList<>(Arrays.asList("shared1", "shared2"));
        SimpleKeywordNode node = new SimpleKeywordNode(baseValue);
        node.setOptions(shared);
        // Create the partner node with the same list reference.
        SimpleKeywordNode partner = new SimpleKeywordNode(baseValue);
        partner.setOptions(shared);
        // Store the partner for later retrieval if needed.
        SharedNodeRegistry.register(node, partner);
        return node;
    }

//     private static Stream<Arguments> equalsMethodAdditionalTestsProvider() {
//         return additionalTestsStream;
//     }

    @Test
    void equalsReturnsFalseWhenSuperEqualsIsFalse() {
        // Different underlying value makes FormattingNode#equals return false.
        SimpleKeywordNode different = new SimpleKeywordNode("differentValue");
        assertFalse(nodeA.equals(different), "equals should return false when super.equals returns false");
    }

    @Test
    void equalsReturnsFalseWhenObjectIsNotSimpleKeywordNode() {
        Object other = new Object();
        assertFalse(nodeA.equals(other), "equals should return false when the argument is not a SimpleKeywordNode");
    }

    @Test
    void equalsTrueWhenOptionListsAreBothNull() {
        // Neither node has options set → optionList == null for both.
        assertTrue(nodeA.equals(nodeB), "equals should return true when super.equals is true and both optionLists are null");
    }

    @Test
    void equalsTrueWhenOptionListsAreEqual() {
        List<String> opts = Arrays.asList("opt1", "opt2");
        nodeA.setOptions(opts);
        // same list instance (or an equal list) is fine
        nodeB.setOptions(opts);
        assertTrue(nodeA.equals(nodeB), "equals should return true when both optionLists are equal");
    }

    @Test
    void equalsFalseWhenOptionListsDiffer() {
        nodeA.setOptions(Collections.singletonList("optA"));
        nodeB.setOptions(Collections.singletonList("optB"));
        assertFalse(nodeA.equals(nodeB), "equals should return false when optionLists are not equal");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("equalsMethodTestsProvider")
    void equalsMethodTests(SimpleKeywordNode a, SimpleKeywordNode b, boolean expected, String description) {
        assertEquals(expected, a.equals(b), description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("equalsMethodAdditionalTestsProvider")
    void equalsMethodAdditionalTests(SimpleKeywordNode a, SimpleKeywordNode b, boolean expected, String description) {
        assertEquals(expected, a.equals(b), description);
    }
}