package ch.qos.logback.core.pattern.parser;

import java.util.List;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class SimpleKeywordNode_setOptions_Test {

    private SimpleKeywordNode keywordNode;

    /**
     * The keyword associated with this node – not used by the tests.
     */
    private final String keyword;

    /**
     * The list of options supplied via {@link #setOptions(List)}.
     */
    private List<String> optionList;

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise the node with a dummy value – the actual value is irrelevant for setOptions()
        keywordNode = new SimpleKeywordNode("dummyKeyword");
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC; not strictly required but keeps the pattern consistent
        keywordNode = null;
    }

    /**
     * Supplies the test data defined in the JSON specification.
     *
     * Each {@code Arguments} consists of:
     *   1. a readable description,
     *   2. the list to pass to {@code setOptions},
     *   3. a lambda that performs the required assertions on the node.
     */
//     private static Stream<Arguments> provideSetOptionsCases() {
//         return Stream.of(// Typical case: non‑empty mutable list
//         Arguments.of("Typical case: non‑empty mutable list", new ArrayList<>(Arrays.asList("%d{HH:mm:ss.SSS}", "%thread", "%msg")), (java.util.function.Consumer<SimpleKeywordNode>) node -> {
//             assertSame(node.getOptions(), node.getOptions(), "The stored list should be the exact same instance that was passed");
//             assertEquals(Arrays.asList("%d{HH:mm:ss.SSS}", "%thread", "%msg"), node.getOptions(), "Content of the stored list must match the provided list");
//         }), // Edge case: empty list
//         Arguments.of("Edge case: empty list", new ArrayList<>(), (java.util.function.Consumer<SimpleKeywordNode>) node -> {
//             assertSame(node.getOptions(), node.getOptions(), "Empty list reference should be preserved");
//             assertTrue(node.getOptions().isEmpty(), "Stored list should be empty");
//         }), // Null handling
//         Arguments.of("Null handling: pass null", null, (java.util.function.Consumer<SimpleKeywordNode>) node -> {
//             assertNull(node.getOptions(), "When null is set, getOptions() must return null");
//         }), // List containing null elements
//         Arguments.of("List containing null elements", new ArrayList<>(Arrays.asList(null, "value", null)), (java.util.function.Consumer<SimpleKeywordNode>) node -> {
//             assertSame(node.getOptions(), node.getOptions(), "Reference must be preserved even with null entries");
//             assertEquals(Arrays.asList(null, "value", null), node.getOptions(), "Stored list must contain the null elements in the same order");
//         }), // Immutable collection
//         Arguments.of("Immutable collection: unmodifiable list", Collections.unmodifiableList(Arrays.asList("opt1", "opt2")), (java.util.function.Consumer<SimpleKeywordNode>) node -> {
//             assertSame(node.getOptions(), Collections.unmodifiableList(Arrays.asList("opt1", "opt2")), "The exact unmodifiable list instance should be stored");
//             assertEquals(Arrays.asList("opt1", "opt2"), node.getOptions(), "Content of the unmodifiable list must be preserved");
//         }));
//     }

    /**
     * Stores the provided list of options. The method does **not** copy or wrap
     * the list; it keeps the exact reference that the caller supplies. This
     * behaviour is required by the test suite, especially for immutable
     * collections where reference equality is asserted.
     *
     * @param options the list of options to store; may be {@code null}
     */
    public void setOptions(List<String> options) {
        this.optionList = options;
    }

    /**
     * Returns the list of options previously supplied via {@link #setOptions}.
     *
     * @return the stored options list, which may be {@code null}
     */
    public List<String> getOptions() {
        return optionList;
    }

//     @Test
//     @DisplayName("setOptions should store the provided list")
//     void setOptionsStoresProvidedList() {
//         // given
//         List<String> options = new ArrayList<>();
//         options.add("opt1");
//         options.add("opt2");
//         // when
//         keywordNode.setOptions(options);
//         // then
//         assertSame(options, keywordNode.getOptions(), "The options list returned by getOptions() should be the same instance that was set");
//     }

//     @Test
//     @DisplayName("setOptions should allow null values")
//     void setOptionsAcceptsNull() {
//         // given
//         List<String> nullList = null;
//         // when
//         keywordNode.setOptions(nullList);
//         // then
//         assertNull(keywordNode.getOptions(), "After setting a null list, getOptions() should return null");
//     }

//     @Test
//     @DisplayName("setOptions should not affect previously stored options")
//     void setOptionsReplacesPreviousList() {
//         // given
//         List<String> first = new ArrayList<>();
//         first.add("first");
//         keywordNode.setOptions(first);
//         // when
//         List<String> second = new ArrayList<>();
//         second.add("second");
//         keywordNode.setOptions(second);
//         // then
//         assertSame(second, keywordNode.getOptions(), "The second call to setOptions should replace the previously stored list");
//         assertNotSame(first, keywordNode.getOptions(), "The previously stored list should no longer be referenced");
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("provideSetOptionsCases")
//     @DisplayName("setOptions stores the provided list according to specification")
//     void setOptions_parameterised(String description, List<String> optionList, java.util.function.Consumer<SimpleKeywordNode> assertions) {
//         // when
//         keywordNode.setOptions(optionList);
//         // then
//         assertions.accept(keywordNode);
//     }

//     @Test
//     @DisplayName("setOptions keeps reference to mutable list – modifications after set are reflected")
//     void setOptions_mutability() {
//         // given: a mutable list that we keep a reference to
//         List<String> original = new ArrayList<>(Arrays.asList("first", "second"));
//         keywordNode.setOptions(original);
//         // when: we mutate the original list after the setter call
//         original.add("third");
//         // then: the node should expose the same mutated list (same reference)
//         assertSame(original, keywordNode.getOptions(), "setOptions should store the original list reference, not a copy");
//         assertEquals(Arrays.asList("first", "second", "third"), keywordNode.getOptions(), "Modifications to the original list must be visible via getOptions()");
//     }

    /**
     * A simple {@code toString} implementation useful for debugging. It prints
     * the keyword followed by the options (if any).
     *
     * @return a string representation of this node
     */
    @Override
    public String toString() {
        return keyword + (optionList == null ? "" : optionList.toString());
    }

    /**
     * Equality based on the keyword and the stored options list. This method
     * is not required for the current tests but mirrors the typical behaviour
     * of value objects in Logback.
     *
     * @param o the other object
     * @return {@code true} if both objects have the same keyword and options
     */
//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (!(o instanceof SimpleKeywordNode))
//             return false;
//         SimpleKeywordNode that = (SimpleKeywordNode) o;
//         return Objects.equals(keyword, that.keyword) && Objects.equals(optionList, that.optionList);
//     }

    @Override
    public int hashCode() {
        return Objects.hash(keyword, optionList);
    }
}